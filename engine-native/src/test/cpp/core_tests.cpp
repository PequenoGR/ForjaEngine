#include <cmath>
#include <cstdio>
#include <memory>
#include <string>
#include <utility>

#include "core/Engine.h"
#include "render/Camera2D.h"
#include "render/Renderer.h"
#include "render/SpriteBatch.h"
#include "scene/Scene.h"

namespace {

int gFailures = 0;

void expectTrue(bool condition, const char* label) {
    if (!condition) {
        std::printf("FALHA: %s\n", label);
        ++gFailures;
    }
}

void expectNear(float actual, float expected, const char* label) {
    if (std::fabs(actual - expected) > 0.001f) {
        std::printf("FALHA: %s (obtido %.5f, esperado %.5f)\n", label, actual, expected);
        ++gFailures;
    }
}

class MockRenderer final : public forja::Renderer {
public:
    bool initialize() override {
        initialized = true;
        return true;
    }

    void shutdown() override {
        initialized = false;
        shutdownCalls += 1;
    }

    void resize(int width, int height) override {
        resizedWidth = width;
        resizedHeight = height;
        resizeCalls += 1;
    }

    void beginFrame() override {
        beginCalls += 1;
    }

    void renderScene(const forja::Scene& scene, const forja::Camera2D& camera) override {
        renderCalls += 1;
        lastCameraWidth = camera.viewportWidth();
        lastCameraHeight = camera.viewportHeight();
        lastStats.sprites = static_cast<int>(scene.spriteCount());
        lastStats.vertices = static_cast<int>(scene.spriteCount()) * forja::SpriteBatch::kVerticesPerSprite;
        lastStats.drawCalls = scene.spriteCount() > 0 ? 1 : 0;
    }

    void endFrame() override {
        endCalls += 1;
    }

    forja::RenderStats lastFrameStats() const override {
        return lastStats;
    }

    std::string info() const override {
        return "MockRenderer";
    }

    bool initialized = false;
    int shutdownCalls = 0;
    int resizeCalls = 0;
    int beginCalls = 0;
    int renderCalls = 0;
    int endCalls = 0;
    int resizedWidth = 0;
    int resizedHeight = 0;
    int lastCameraWidth = 0;
    int lastCameraHeight = 0;
    forja::RenderStats lastStats{};
};

void testCamera() {
    forja::Camera2D camera;
    camera.setViewport(2000, 1000);
    camera.setViewHeight(12.0f);
    const forja::Mat4 projection = camera.projectionMatrix();
    // aspect = 2, altura visivel = 12, largura visivel = 24 (x de -12 a 12)
    expectNear(projection.m[0], 1.0f / 12.0f, "Camera2D projecao x");
    expectNear(projection.m[5], 1.0f / 6.0f, "Camera2D projecao y");
    expectNear(projection.m[12], 0.0f, "Camera2D projecao deslocamento x");
    expectNear(projection.m[13], 0.0f, "Camera2D projecao deslocamento y");
    expectNear(projection.m[15], 1.0f, "Camera2D projecao w");

    camera.setPosition(2.0f, -3.0f);
    camera.setZoom(2.0f);
    const forja::Mat4 moved = camera.projectionMatrix();
    // meia largura = (12 / (2*2)) * 2 = 6; meia altura = 12 / (2*2) = 3
    expectNear(moved.m[0], 1.0f / 6.0f, "Camera2D zoom projecao x");
    expectNear(moved.m[5], 1.0f / 3.0f, "Camera2D zoom projecao y");
    expectNear(moved.m[12], -2.0f / 6.0f, "Camera2D posicao projecao x");
    expectNear(moved.m[13], 3.0f / 3.0f, "Camera2D posicao projecao y");
}

void testSpriteBatch() {
    forja::Scene scene;
    forja::Sprite sprite;
    sprite.x = 2.0f;
    sprite.y = 3.0f;
    sprite.width = 2.0f;
    sprite.height = 4.0f;
    sprite.rotation = 0.0f;
    sprite.color = forja::Color{1.0f, 0.5f, 0.25f, 1.0f};
    scene.addSprite(sprite);

    forja::SpriteBatch batch;
    batch.build(scene);
    expectTrue(batch.spriteCount() == 1, "SpriteBatch contagem de sprites");
    expectTrue(batch.vertexCount() == 6, "SpriteBatch contagem de vertices");
    const forja::SpriteVertex* vertices = batch.data();
    expectNear(vertices[0].x, 1.0f, "SpriteBatch canto inferior esquerdo x");
    expectNear(vertices[0].y, 1.0f, "SpriteBatch canto inferior esquerdo y");
    expectNear(vertices[2].x, 3.0f, "SpriteBatch canto superior direito x");
    expectNear(vertices[2].y, 5.0f, "SpriteBatch canto superior direito y");
    expectNear(vertices[0].u, 0.0f, "SpriteBatch uv u");
    expectNear(vertices[0].v, 0.0f, "SpriteBatch uv v");
    expectNear(vertices[2].u, 1.0f, "SpriteBatch uv u maximo");
    expectNear(vertices[2].v, 1.0f, "SpriteBatch uv v maximo");
    expectNear(vertices[0].r, 1.0f, "SpriteBatch cor r");
    expectNear(vertices[0].g, 0.5f, "SpriteBatch cor g");
    expectNear(vertices[0].b, 0.25f, "SpriteBatch cor b");
    expectNear(vertices[0].a, 1.0f, "SpriteBatch cor a");

    forja::Sprite rotated = sprite;
    rotated.x = 0.0f;
    rotated.y = 0.0f;
    rotated.width = 2.0f;
    rotated.height = 2.0f;
    rotated.rotation = 1.57079632679f;
    forja::Scene rotatedScene;
    rotatedScene.addSprite(rotated);
    batch.build(rotatedScene);
    vertices = batch.data();
    // (-1,-1) rotacionado 90 graus vira (1,-1)
    expectNear(vertices[0].x, 1.0f, "SpriteBatch rotacao x");
    expectNear(vertices[0].y, -1.0f, "SpriteBatch rotacao y");

    forja::Scene thousand;
    for (int i = 0; i < 1000; ++i) {
        forja::Sprite item;
        item.x = static_cast<float>(i % 40) * 0.25f;
        item.y = static_cast<float>(i / 40) * 0.25f;
        item.width = 0.2f;
        item.height = 0.2f;
        item.color = forja::Color{0.2f, 0.4f, 0.8f, 1.0f};
        thousand.addSprite(item);
    }
    batch.build(thousand);
    expectTrue(batch.spriteCount() == 1000, "SpriteBatch 1000 sprites");
    expectTrue(batch.vertexCount() == 6000, "SpriteBatch 1000 sprites geram 6000 vertices");
}

void testEngine() {
    auto mockOwner = std::make_unique<MockRenderer>();
    MockRenderer* mock = mockOwner.get();
    forja::Engine engine(std::move(mockOwner));

    expectTrue(!engine.initialized(), "Engine comeca sem inicializar");
    expectTrue(engine.initialize(), "Engine inicializa com renderizador valido");
    expectTrue(engine.initialized(), "Engine marcado como inicializado");
    expectTrue(mock->initialized, "Renderer initialize chamado");
    expectTrue(engine.scene().spriteCount() == 4, "Engine comeca com 4 sprites");

    engine.resize(1080, 2400);
    expectTrue(mock->resizeCalls == 1, "Renderer resize chamado");
    expectTrue(mock->resizedWidth == 1080 && mock->resizedHeight == 2400, "Renderer recebeu o tamanho");
    expectTrue(engine.stats().width == 1080 && engine.stats().height == 2400, "Stats guardam o tamanho");

    engine.setSpriteCount(1000);
    expectTrue(engine.spriteCount() == 1000, "Engine aceita 1000 sprites");
    expectTrue(engine.scene().spriteCount() == 1000, "Cena tem 1000 sprites");
    expectTrue(engine.camera().viewportWidth() == 1080 && engine.camera().viewportHeight() == 2400,
               "Camera usa o viewport atual");

    for (int i = 0; i < 60; ++i) {
        engine.advance(0.016f);
    }
    engine.render();
    expectTrue(mock->beginCalls == 1 && mock->endCalls == 1 && mock->renderCalls == 1,
               "Renderer recebeu um quadro completo");
    expectTrue(mock->lastCameraWidth == 1080 && mock->lastCameraHeight == 2400,
               "Renderer recebeu a camera com o viewport atual");
    expectTrue(engine.stats().sprites == 1000, "Stats do quadro: 1000 sprites");
    expectTrue(engine.stats().vertices == 6000, "Stats do quadro: 6000 vertices");
    expectTrue(engine.stats().drawCalls == 1, "Um lote gera uma chamada de desenho");
    expectTrue(engine.stats().fps > 0.0f, "FPS calculado depois de varios quadros");
    expectNear(engine.stats().fps, 62.5f, "FPS aproximado com dt de 16 ms");

    engine.setPaused(true);
    expectTrue(engine.isPaused(), "Engine pausado");
    engine.setPaused(false);
    expectTrue(!engine.isPaused(), "Engine retomado");

    engine.setSpriteCount(100000);
    expectTrue(engine.spriteCount() == 20000, "Limite maximo de sprites aplicado");
    engine.setSpriteCount(0);
    expectTrue(engine.spriteCount() == 1, "Limite minimo de sprites aplicado");
    expectTrue(engine.rendererInfo() == "MockRenderer", "Info do renderizador exposta");

    engine.shutdown();
    expectTrue(!engine.initialized(), "Engine desligado");
    expectTrue(mock->shutdownCalls == 1, "Renderer shutdown chamado uma vez");
    expectTrue(engine.initialize(), "Engine pode ser reinicializado");
    engine.shutdown();
    expectTrue(mock->shutdownCalls == 2, "Renderer shutdown chamado no segundo desligamento");
}

} // namespace

int main() {
    testCamera();
    testSpriteBatch();
    testEngine();
    if (gFailures == 0) {
        std::printf("Testes nativos do nucleo: todos passaram\n");
        return 0;
    }
    std::printf("Testes nativos do nucleo: %d falha(s)\n", gFailures);
    return 1;
}
