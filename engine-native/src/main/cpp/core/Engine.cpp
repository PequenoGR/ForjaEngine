#include "core/Engine.h"

#include <algorithm>
#include <cmath>
#include <cstddef>
#include <utility>
#include <vector>

namespace forja {

namespace {

constexpr float kViewHeight = 12.0f;
constexpr int kMinSprites = 1;
constexpr int kMaxSprites = 20000;
constexpr float kGoldenRatioFraction = 0.61803398875f;

Color hsvToColor(float hue, float saturation, float value) {
    const float normalizedHue = hue - std::floor(hue);
    const float sector = normalizedHue * 6.0f;
    const int index = static_cast<int>(std::floor(sector)) % 6;
    const float fraction = sector - std::floor(sector);
    const float p = value * (1.0f - saturation);
    const float q = value * (1.0f - saturation * fraction);
    const float t = value * (1.0f - saturation * (1.0f - fraction));
    switch (index) {
        case 0:
            return Color{value, t, p, 1.0f};
        case 1:
            return Color{q, value, p, 1.0f};
        case 2:
            return Color{p, value, t, 1.0f};
        case 3:
            return Color{p, q, value, 1.0f};
        case 4:
            return Color{t, p, value, 1.0f};
        default:
            return Color{value, p, q, 1.0f};
    }
}

} // namespace

Engine::Engine(std::unique_ptr<Renderer> renderer)
    : renderer_(std::move(renderer)) {
    camera_.setViewHeight(kViewHeight);
    camera_.setZoom(1.0f);
    camera_.setPosition(0.0f, 0.0f);
    camera_.setViewport(width_, height_);
    rebuildScene();
}

Engine::~Engine() {
    shutdown();
}

bool Engine::initialize() {
    if (initialized_) {
        return true;
    }
    if (!renderer_) {
        return false;
    }
    if (!renderer_->initialize()) {
        return false;
    }
    initialized_ = true;
    rendererReady_ = true;
    rebuildScene();
    return true;
}

void Engine::shutdown() {
    if (rendererReady_ && renderer_) {
        renderer_->shutdown();
    }
    rendererReady_ = false;
    initialized_ = false;
}

void Engine::resize(int width, int height) {
    if (width <= 0 || height <= 0) {
        return;
    }
    width_ = width;
    height_ = height;
    camera_.setViewport(width_, height_);
    stats_.width = width_;
    stats_.height = height_;
    rebuildScene();
    if (rendererReady_ && renderer_) {
        renderer_->resize(width_, height_);
    }
}

void Engine::setPaused(bool paused) {
    paused_.store(paused, std::memory_order_release);
    clockReset_.store(true, std::memory_order_release);
}

bool Engine::isPaused() const {
    return paused_.load(std::memory_order_acquire);
}

void Engine::frame() {
    const auto now = std::chrono::steady_clock::now();
    float deltaSeconds = 0.0f;
    const bool resetClock = clockReset_.exchange(false, std::memory_order_acq_rel);
    if (hasFrameTime_ && !resetClock) {
        const std::chrono::duration<float> elapsed = now - lastFrameTime_;
        deltaSeconds = elapsed.count();
    }
    lastFrameTime_ = now;
    hasFrameTime_ = true;

    if (isPaused() || !rendererReady_) {
        return;
    }
    advance(deltaSeconds);
    render();
}

void Engine::advance(float deltaSeconds) {
    if (!(deltaSeconds > 0.0f)) {
        return;
    }
    const float dt = std::min(deltaSeconds, 0.1f);
    timeSeconds_ += dt;

    std::vector<Sprite>& sprites = scene_.spritesMutable();
    for (std::size_t i = 0; i < sprites.size(); ++i) {
        const float speed = 0.35f + static_cast<float>(i % 9) * 0.08f;
        sprites[i].rotation = timeSeconds_ * speed + static_cast<float>(i) * 0.37f;
    }

    fpsAccum_ += dt;
    ++fpsFrames_;
    if (fpsAccum_ >= 0.5f) {
        stats_.fps = static_cast<float>(fpsFrames_) / fpsAccum_;
        stats_.frameMs = (fpsAccum_ * 1000.0f) / static_cast<float>(fpsFrames_);
        fpsAccum_ = 0.0f;
        fpsFrames_ = 0;
    }
}

void Engine::render() {
    if (!rendererReady_ || !renderer_) {
        return;
    }
    renderer_->beginFrame();
    renderer_->renderScene(scene_, camera_);
    renderer_->endFrame();

    const RenderStats renderStats = renderer_->lastFrameStats();
    stats_.sprites = renderStats.sprites;
    stats_.vertices = renderStats.vertices;
    stats_.drawCalls = renderStats.drawCalls;
}

void Engine::setSpriteCount(int count) {
    const int clamped = std::max(kMinSprites, std::min(kMaxSprites, count));
    if (clamped == spriteCount_) {
        return;
    }
    spriteCount_ = clamped;
    rebuildScene();
}

std::string Engine::rendererInfo() const {
    if (!renderer_) {
        return std::string();
    }
    return renderer_->info();
}

void Engine::rebuildScene() {
    scene_.clear();
    const int count = spriteCount_;
    if (count <= 0) {
        return;
    }

    const float aspect = static_cast<float>(width_) / static_cast<float>(height_);
    const float worldWidth = kViewHeight * aspect;
    int columns = static_cast<int>(std::ceil(std::sqrt(static_cast<float>(count) * aspect)));
    columns = std::max(1, std::min(count, columns));
    const int rows = (count + columns - 1) / columns;

    const float gridWidth = worldWidth * 0.9f;
    const float gridHeight = kViewHeight * 0.9f;
    const float cellWidth = gridWidth / static_cast<float>(columns);
    const float cellHeight = gridHeight / static_cast<float>(rows);
    const float spriteSize = std::min(cellWidth, cellHeight) * 0.72f;

    scene_.reserve(static_cast<std::size_t>(count));
    for (int i = 0; i < count; ++i) {
        const int row = i / columns;
        const int column = i % columns;
        const int itemsInRow = std::min(columns, count - row * columns);
        const float rowStartX = -static_cast<float>(itemsInRow - 1) * cellWidth * 0.5f;

        Sprite sprite;
        sprite.x = rowStartX + static_cast<float>(column) * cellWidth;
        sprite.y = -gridHeight * 0.5f + cellHeight * 0.5f + static_cast<float>(row) * cellHeight;
        sprite.width = spriteSize;
        sprite.height = spriteSize;
        sprite.rotation = static_cast<float>(i) * 0.37f;
        sprite.scaleX = 1.0f;
        sprite.scaleY = 1.0f;
        sprite.color = hsvToColor(static_cast<float>(i) * kGoldenRatioFraction, 0.72f, 0.96f);
        scene_.addSprite(sprite);
    }
    stats_.sprites = count;
}

} // namespace forja
