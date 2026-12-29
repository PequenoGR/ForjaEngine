#include "render/Camera2D.h"

#include <algorithm>
#include <cmath>

namespace forja {

void Camera2D::setViewport(int width, int height) {
    width_ = std::max(1, width);
    height_ = std::max(1, height);
}

void Camera2D::setPosition(float x, float y) {
    if (std::isfinite(x) && std::isfinite(y)) {
        positionX_ = x;
        positionY_ = y;
    }
}

void Camera2D::setZoom(float zoom) {
    if (std::isfinite(zoom) && zoom > 0.01f) {
        zoom_ = zoom;
    }
}

void Camera2D::setViewHeight(float viewHeight) {
    if (std::isfinite(viewHeight) && viewHeight > 0.01f) {
        viewHeight_ = viewHeight;
    }
}

Mat4 Camera2D::projectionMatrix() const {
    const float aspect = static_cast<float>(width_) / static_cast<float>(height_);
    const float halfHeight = viewHeight_ / (2.0f * zoom_);
    const float halfWidth = halfHeight * aspect;
    return orthographic(
        positionX_ - halfWidth,
        positionX_ + halfWidth,
        positionY_ - halfHeight,
        positionY_ + halfHeight,
        -1.0f,
        1.0f
    );
}

} // namespace forja
