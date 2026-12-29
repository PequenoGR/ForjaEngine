#pragma once

#include <cstddef>
#include <vector>

#include "scene/Scene.h"

namespace forja {

struct SpriteVertex {
    float x;
    float y;
    float u;
    float v;
    float r;
    float g;
    float b;
    float a;
};

class SpriteBatch {
public:
    static constexpr int kVerticesPerSprite = 6;
    static constexpr int kFloatsPerVertex = 8;

    void build(const Scene& scene);
    void clear();

    const SpriteVertex* data() const { return vertices_.data(); }
    std::size_t vertexCount() const { return vertices_.size(); }
    int spriteCount() const { return spriteCount_; }

private:
    std::vector<SpriteVertex> vertices_;
    int spriteCount_ = 0;
};

} // namespace forja
