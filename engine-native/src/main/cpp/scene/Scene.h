#pragma once

#include <cstddef>
#include <vector>

namespace forja {

struct Color {
    float r = 1.0f;
    float g = 1.0f;
    float b = 1.0f;
    float a = 1.0f;
};

struct Sprite {
    float x = 0.0f;
    float y = 0.0f;
    float width = 1.0f;
    float height = 1.0f;
    float rotation = 0.0f;
    float scaleX = 1.0f;
    float scaleY = 1.0f;
    Color color{};
};

class Scene {
public:
    void clear();
    void reserve(std::size_t count);
    void addSprite(const Sprite& sprite);
    void setSprite(std::size_t index, const Sprite& sprite);

    std::size_t spriteCount() const { return sprites_.size(); }
    const std::vector<Sprite>& sprites() const { return sprites_; }
    std::vector<Sprite>& spritesMutable() { return sprites_; }

private:
    std::vector<Sprite> sprites_;
};

} // namespace forja
