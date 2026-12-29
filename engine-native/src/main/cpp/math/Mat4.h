#pragma once

#include <cmath>

namespace forja {

struct Mat4 {
    float m[16] = {
        1.0f, 0.0f, 0.0f, 0.0f,
        0.0f, 1.0f, 0.0f, 0.0f,
        0.0f, 0.0f, 1.0f, 0.0f,
        0.0f, 0.0f, 0.0f, 1.0f,
    };
};

inline Mat4 orthographic(float left, float right, float bottom, float top, float nearZ, float farZ) {
    Mat4 result{};
    const float width = right - left;
    const float height = top - bottom;
    const float depth = farZ - nearZ;
    result.m[0] = 2.0f / width;
    result.m[5] = 2.0f / height;
    result.m[10] = -2.0f / depth;
    result.m[12] = -(right + left) / width;
    result.m[13] = -(top + bottom) / height;
    result.m[14] = -(farZ + nearZ) / depth;
    result.m[15] = 1.0f;
    return result;
}

} // namespace forja
