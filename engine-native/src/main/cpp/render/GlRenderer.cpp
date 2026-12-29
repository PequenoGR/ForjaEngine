#include "render/GlRenderer.h"

#include <GLES3/gl3.h>
#include <android/log.h>

#include <cstdint>
#include <vector>

#include "math/Mat4.h"
#include "render/Camera2D.h"

namespace forja {

namespace {

constexpr const char* kLogTag = "ForjaEngine";

const char* kVertexShaderSource = R"(#version 300 es
layout(location = 0) in vec2 a_position;
layout(location = 1) in vec2 a_uv;
layout(location = 2) in vec4 a_color;
uniform mat4 u_mvp;
out vec2 v_uv;
out vec4 v_color;
void main() {
    v_uv = a_uv;
    v_color = a_color;
    gl_Position = u_mvp * vec4(a_position, 0.0, 1.0);
}
)";

const char* kFragmentShaderSource = R"(#version 300 es
precision mediump float;
in vec2 v_uv;
in vec4 v_color;
uniform sampler2D u_texture;
out vec4 out_color;
void main() {
    out_color = texture(u_texture, v_uv) * v_color;
}
)";

GLuint compileShader(GLenum type, const char* source) {
    GLuint shader = glCreateShader(type);
    if (shader == 0) {
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "glCreateShader falhou");
        return 0;
    }
    glShaderSource(shader, 1, &source, nullptr);
    glCompileShader(shader);
    GLint compiled = GL_FALSE;
    glGetShaderiv(shader, GL_COMPILE_STATUS, &compiled);
    if (compiled != GL_TRUE) {
        GLint logLength = 0;
        glGetShaderiv(shader, GL_INFO_LOG_LENGTH, &logLength);
        std::vector<char> log(static_cast<std::size_t>(logLength > 1 ? logLength : 1), '\0');
        if (logLength > 1) {
            glGetShaderInfoLog(shader, logLength, nullptr, log.data());
        }
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "Erro ao compilar shader: %s", log.data());
        glDeleteShader(shader);
        return 0;
    }
    return shader;
}

std::string readProgramLog(GLuint program) {
    GLint logLength = 0;
    glGetProgramiv(program, GL_INFO_LOG_LENGTH, &logLength);
    std::vector<char> log(static_cast<std::size_t>(logLength > 1 ? logLength : 1), '\0');
    if (logLength > 1) {
        glGetProgramInfoLog(program, logLength, nullptr, log.data());
    }
    return std::string(log.data());
}

} // namespace

GlRenderer::GlRenderer() = default;

GlRenderer::~GlRenderer() {
    shutdown();
}

bool GlRenderer::initialize() {
    if (ready_) {
        return true;
    }

    GLuint vertexShader = compileShader(GL_VERTEX_SHADER, kVertexShaderSource);
    if (vertexShader == 0) {
        return false;
    }
    GLuint fragmentShader = compileShader(GL_FRAGMENT_SHADER, kFragmentShaderSource);
    if (fragmentShader == 0) {
        glDeleteShader(vertexShader);
        return false;
    }

    GLuint program = glCreateProgram();
    if (program == 0) {
        glDeleteShader(vertexShader);
        glDeleteShader(fragmentShader);
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "glCreateProgram falhou");
        return false;
    }
    glAttachShader(program, vertexShader);
    glAttachShader(program, fragmentShader);
    glLinkProgram(program);
    glDeleteShader(vertexShader);
    glDeleteShader(fragmentShader);

    GLint linked = GL_FALSE;
    glGetProgramiv(program, GL_LINK_STATUS, &linked);
    if (linked != GL_TRUE) {
        const std::string log = readProgramLog(program);
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "Erro ao linkar programa: %s", log.c_str());
        glDeleteProgram(program);
        return false;
    }

    program_ = program;
    mvpLocation_ = glGetUniformLocation(program_, "u_mvp");
    textureLocation_ = glGetUniformLocation(program_, "u_texture");

    glGenVertexArrays(1, &vao_);
    glGenBuffers(1, &vbo_);
    glBindVertexArray(vao_);
    glBindBuffer(GL_ARRAY_BUFFER, vbo_);

    const GLsizei stride = static_cast<GLsizei>(SpriteBatch::kFloatsPerVertex * sizeof(float));
    glEnableVertexAttribArray(0);
    glVertexAttribPointer(0, 2, GL_FLOAT, GL_FALSE, stride,
                          reinterpret_cast<const void*>(static_cast<std::uintptr_t>(0)));
    glEnableVertexAttribArray(1);
    glVertexAttribPointer(1, 2, GL_FLOAT, GL_FALSE, stride,
                          reinterpret_cast<const void*>(static_cast<std::uintptr_t>(2 * sizeof(float))));
    glEnableVertexAttribArray(2);
    glVertexAttribPointer(2, 4, GL_FLOAT, GL_FALSE, stride,
                          reinterpret_cast<const void*>(static_cast<std::uintptr_t>(4 * sizeof(float))));

    glBindVertexArray(0);
    glBindBuffer(GL_ARRAY_BUFFER, 0);

    glGenTextures(1, &texture_);
    glBindTexture(GL_TEXTURE_2D, texture_);
    const unsigned char whitePixel[4] = {255, 255, 255, 255};
    glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, 1, 1, 0, GL_RGBA, GL_UNSIGNED_BYTE, whitePixel);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    glBindTexture(GL_TEXTURE_2D, 0);

    const GLubyte* version = glGetString(GL_VERSION);
    const GLubyte* rendererName = glGetString(GL_RENDERER);
    info_ = "OpenGL ES";
    if (version != nullptr) {
        info_ += " ";
        info_ += reinterpret_cast<const char*>(version);
    }
    if (rendererName != nullptr) {
        info_ += " - ";
        info_ += reinterpret_cast<const char*>(rendererName);
    }

    __android_log_print(ANDROID_LOG_INFO, kLogTag, "Renderizador pronto: %s", info_.c_str());
    ready_ = true;
    return true;
}

void GlRenderer::shutdown() {
    if (texture_ != 0) {
        glDeleteTextures(1, &texture_);
        texture_ = 0;
    }
    if (vbo_ != 0) {
        glDeleteBuffers(1, &vbo_);
        vbo_ = 0;
    }
    if (vao_ != 0) {
        glDeleteVertexArrays(1, &vao_);
        vao_ = 0;
    }
    if (program_ != 0) {
        glDeleteProgram(program_);
        program_ = 0;
    }
    mvpLocation_ = -1;
    textureLocation_ = -1;
    ready_ = false;
    info_.clear();
    batch_.clear();
    stats_ = RenderStats{};
}

void GlRenderer::resize(int width, int height) {
    if (width <= 0 || height <= 0) {
        return;
    }
    width_ = width;
    height_ = height;
    if (ready_) {
        glViewport(0, 0, width, height);
    }
}

void GlRenderer::beginFrame() {
    if (!ready_) {
        return;
    }
    glDisable(GL_DEPTH_TEST);
    glDisable(GL_CULL_FACE);
    glEnable(GL_BLEND);
    glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
    glClearColor(0.075f, 0.067f, 0.059f, 1.0f);
    glClear(GL_COLOR_BUFFER_BIT);
}

void GlRenderer::renderScene(const Scene& scene, const Camera2D& camera) {
    batch_.build(scene);
    stats_.sprites = batch_.spriteCount();
    stats_.vertices = static_cast<int>(batch_.vertexCount());
    stats_.drawCalls = 0;

    if (!ready_ || batch_.vertexCount() == 0) {
        return;
    }

    const Mat4 mvp = camera.projectionMatrix();
    glUseProgram(program_);
    glUniformMatrix4fv(mvpLocation_, 1, GL_FALSE, mvp.m);
    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_2D, texture_);
    glUniform1i(textureLocation_, 0);

    glBindVertexArray(vao_);
    glBindBuffer(GL_ARRAY_BUFFER, vbo_);
    const GLsizeiptr byteCount = static_cast<GLsizeiptr>(batch_.vertexCount() * sizeof(SpriteVertex));
    glBufferData(GL_ARRAY_BUFFER, byteCount, batch_.data(), GL_DYNAMIC_DRAW);
    glDrawArrays(GL_TRIANGLES, 0, static_cast<GLsizei>(batch_.vertexCount()));

    stats_.drawCalls = 1;
}

void GlRenderer::endFrame() {
    if (!ready_) {
        return;
    }
    glBindVertexArray(0);
    glUseProgram(0);
    glBindTexture(GL_TEXTURE_2D, 0);
}

RenderStats GlRenderer::lastFrameStats() const {
    return stats_;
}

std::string GlRenderer::info() const {
    return info_;
}

} // namespace forja
