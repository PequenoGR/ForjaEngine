#include "scene/Scene.h"

namespace forja {

void Scene::clear() {
    sprites_.clear();
}

void Scene::reserve(std::size_t count) {
    sprites_.reserve(count);
}

void Scene::addSprite(const Sprite& sprite) {
    sprites_.push_back(sprite);
}

void Scene::setSprite(std::size_t index, const Sprite& sprite) {
    if (index < sprites_.size()) {
        sprites_[index] = sprite;
    }
}

} // namespace forja
