#pragma once

#include <string>

#include "render/Renderer.h"
#include "render/SpriteBatch.h"

namespace forja {

class GlRenderer final : public Renderer {
public:
    GlRenderer();
    ~GlRenderer() override;

    bool initialize() override;
    void shutdown() override;
    void resize(int width, int height) override;
    void beginFrame() override;
    void renderScene(const Scene& scene, const Camera2D& camera) override;
    void endFrame() override;
    RenderStats lastFrameStats() const override;
    std::string info() const override;

private:
    unsigned int program_ = 0;
    unsigned int vao_ = 0;
    unsigned int vbo_ = 0;
    unsigned int texture_ = 0;
    int mvpLocation_ = -1;
    int textureLocation_ = -1;
    int width_ = 0;
    int height_ = 0;
    bool ready_ = false;
    SpriteBatch batch_;
    RenderStats stats_{};
    std::string info_;
};

} // namespace forja
