#pragma once

#include <atomic>
#include <chrono>
#include <memory>
#include <string>

#include "render/Camera2D.h"
#include "render/Renderer.h"
#include "scene/Scene.h"

namespace forja {

struct EngineStats {
    float fps = 0.0f;
    float frameMs = 0.0f;
    int sprites = 0;
    int vertices = 0;
    int drawCalls = 0;
    int width = 0;
    int height = 0;
};

class Engine {
public:
    explicit Engine(std::unique_ptr<Renderer> renderer);
    ~Engine();

    Engine(const Engine&) = delete;
    Engine& operator=(const Engine&) = delete;

    bool initialize();
    void shutdown();

    void resize(int width, int height);
    void setPaused(bool paused);
    bool isPaused() const;

    void frame();
    void advance(float deltaSeconds);
    void render();

    void setSpriteCount(int count);
    int spriteCount() const { return spriteCount_; }

    const EngineStats& stats() const { return stats_; }
    const Scene& scene() const { return scene_; }
    const Camera2D& camera() const { return camera_; }
    std::string rendererInfo() const;
    bool initialized() const { return initialized_; }

private:
    void rebuildScene();

    std::unique_ptr<Renderer> renderer_;
    Scene scene_;
    Camera2D camera_;
    EngineStats stats_{};
    bool initialized_ = false;
    bool rendererReady_ = false;
    std::atomic<bool> paused_{false};
    std::atomic<bool> clockReset_{false};
    bool hasFrameTime_ = false;
    std::chrono::steady_clock::time_point lastFrameTime_{};
    int spriteCount_ = 4;
    int width_ = 1;
    int height_ = 1;
    float timeSeconds_ = 0.0f;
    float fpsAccum_ = 0.0f;
    int fpsFrames_ = 0;
};

} // namespace forja
