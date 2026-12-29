#pragma once

#include <string>

namespace forja {

class Scene;
class Camera2D;

struct RenderStats {
    int sprites = 0;
    int vertices = 0;
    int drawCalls = 0;
};

class Renderer {
public:
    virtual ~Renderer() = default;

    virtual bool initialize() = 0;
    virtual void shutdown() = 0;
    virtual void resize(int width, int height) = 0;
    virtual void beginFrame() = 0;
    virtual void renderScene(const Scene& scene, const Camera2D& camera) = 0;
    virtual void endFrame() = 0;
    virtual RenderStats lastFrameStats() const = 0;
    virtual std::string info() const = 0;
};

} // namespace forja
