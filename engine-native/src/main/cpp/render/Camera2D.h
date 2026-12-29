#pragma once

#include "math/Mat4.h"

namespace forja {

class Camera2D {
public:
    void setViewport(int width, int height);
    void setPosition(float x, float y);
    void setZoom(float zoom);
    void setViewHeight(float viewHeight);

    int viewportWidth() const { return width_; }
    int viewportHeight() const { return height_; }
    float positionX() const { return positionX_; }
    float positionY() const { return positionY_; }
    float zoom() const { return zoom_; }
    float viewHeight() const { return viewHeight_; }

    Mat4 projectionMatrix() const;

private:
    int width_ = 1;
    int height_ = 1;
    float positionX_ = 0.0f;
    float positionY_ = 0.0f;
    float zoom_ = 1.0f;
    float viewHeight_ = 12.0f;
};

} // namespace forja
