#include "render/SpriteBatch.h"

#include <cmath>

namespace forja {

namespace {

inline void setVertex(
    SpriteVertex& out,
    float localX,
    float localY,
    float u,
    float v,
    float originX,
    float originY,
    float cosRotation,
    float sinRotation,
    const Color& color
) {
    out.x = originX + localX * cosRotation - localY * sinRotation;
    out.y = originY + localX * sinRotation + localY * cosRotation;
    out.u = u;
    out.v = v;
    out.r = color.r;
    out.g = color.g;
    out.b = color.b;
    out.a = color.a;
}

} // namespace

void SpriteBatch::build(const Scene& scene) {
    const std::vector<Sprite>& sprites = scene.sprites();
    spriteCount_ = static_cast<int>(sprites.size());
    vertices_.resize(sprites.size() * static_cast<std::size_t>(kVerticesPerSprite));

    std::size_t outIndex = 0;
    for (const Sprite& sprite : sprites) {
        const float halfWidth = 0.5f * sprite.width * sprite.scaleX;
        const float halfHeight = 0.5f * sprite.height * sprite.scaleY;
        const float cosRotation = std::cos(sprite.rotation);
        const float sinRotation = std::sin(sprite.rotation);

        setVertex(vertices_[outIndex++], -halfWidth, -halfHeight, 0.0f, 0.0f,
                  sprite.x, sprite.y, cosRotation, sinRotation, sprite.color);
        setVertex(vertices_[outIndex++], halfWidth, -halfHeight, 1.0f, 0.0f,
                  sprite.x, sprite.y, cosRotation, sinRotation, sprite.color);
        setVertex(vertices_[outIndex++], halfWidth, halfHeight, 1.0f, 1.0f,
                  sprite.x, sprite.y, cosRotation, sinRotation, sprite.color);

        setVertex(vertices_[outIndex++], -halfWidth, -halfHeight, 0.0f, 0.0f,
                  sprite.x, sprite.y, cosRotation, sinRotation, sprite.color);
        setVertex(vertices_[outIndex++], halfWidth, halfHeight, 1.0f, 1.0f,
                  sprite.x, sprite.y, cosRotation, sinRotation, sprite.color);
        setVertex(vertices_[outIndex++], -halfWidth, halfHeight, 0.0f, 1.0f,
                  sprite.x, sprite.y, cosRotation, sinRotation, sprite.color);
    }
}

void SpriteBatch::clear() {
    vertices_.clear();
    spriteCount_ = 0;
}

} // namespace forja
