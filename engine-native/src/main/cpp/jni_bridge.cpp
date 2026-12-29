#include <jni.h>

#include <android/log.h>

#include <cstdint>
#include <exception>
#include <memory>
#include <string>

#include "core/Engine.h"
#include "render/GlRenderer.h"

namespace {

constexpr const char* kLogTag = "ForjaEngine";

forja::Engine* engineFromHandle(jlong handle) {
    return reinterpret_cast<forja::Engine*>(static_cast<std::intptr_t>(handle));
}

jlong engineToHandle(forja::Engine* engine) {
    return static_cast<jlong>(reinterpret_cast<std::intptr_t>(engine));
}

} // namespace

extern "C" JNIEXPORT jlong JNICALL
Java_com_forjaengine_engine_NativeEngine_nativeCreate(JNIEnv* /* env */, jobject /* thiz */) {
    try {
        std::unique_ptr<forja::Renderer> renderer = std::make_unique<forja::GlRenderer>();
        std::unique_ptr<forja::Engine> engine = std::make_unique<forja::Engine>(std::move(renderer));
        if (!engine->initialize()) {
            __android_log_print(ANDROID_LOG_ERROR, kLogTag, "Falha ao inicializar o motor nativo");
            return 0;
        }
        return engineToHandle(engine.release());
    } catch (const std::exception& error) {
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "Excecao ao criar o motor: %s", error.what());
        return 0;
    } catch (...) {
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "Excecao desconhecida ao criar o motor");
        return 0;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_forjaengine_engine_NativeEngine_nativeDestroy(
    JNIEnv* /* env */,
    jobject /* thiz */,
    jlong handle
) {
    forja::Engine* engine = engineFromHandle(handle);
    if (engine == nullptr) {
        return;
    }
    try {
        delete engine;
    } catch (const std::exception& error) {
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "Excecao ao destruir o motor: %s", error.what());
    } catch (...) {
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "Excecao desconhecida ao destruir o motor");
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_forjaengine_engine_NativeEngine_nativeResize(
    JNIEnv* /* env */,
    jobject /* thiz */,
    jlong handle,
    jint width,
    jint height
) {
    forja::Engine* engine = engineFromHandle(handle);
    if (engine == nullptr) {
        return;
    }
    engine->resize(static_cast<int>(width), static_cast<int>(height));
}

extern "C" JNIEXPORT void JNICALL
Java_com_forjaengine_engine_NativeEngine_nativeSetPaused(
    JNIEnv* /* env */,
    jobject /* thiz */,
    jlong handle,
    jboolean paused
) {
    forja::Engine* engine = engineFromHandle(handle);
    if (engine == nullptr) {
        return;
    }
    engine->setPaused(paused == JNI_TRUE);
}

extern "C" JNIEXPORT void JNICALL
Java_com_forjaengine_engine_NativeEngine_nativeSetSpriteCount(
    JNIEnv* /* env */,
    jobject /* thiz */,
    jlong handle,
    jint count
) {
    forja::Engine* engine = engineFromHandle(handle);
    if (engine == nullptr) {
        return;
    }
    engine->setSpriteCount(static_cast<int>(count));
}

extern "C" JNIEXPORT void JNICALL
Java_com_forjaengine_engine_NativeEngine_nativeRenderFrame(
    JNIEnv* /* env */,
    jobject /* thiz */,
    jlong handle
) {
    forja::Engine* engine = engineFromHandle(handle);
    if (engine == nullptr) {
        return;
    }
    engine->frame();
}

extern "C" JNIEXPORT jfloatArray JNICALL
Java_com_forjaengine_engine_NativeEngine_nativeGetStats(
    JNIEnv* env,
    jobject /* thiz */,
    jlong handle
) {
    jfloat values[7] = {0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f};
    forja::Engine* engine = engineFromHandle(handle);
    if (engine != nullptr) {
        const forja::EngineStats& stats = engine->stats();
        values[0] = static_cast<jfloat>(stats.fps);
        values[1] = static_cast<jfloat>(stats.frameMs);
        values[2] = static_cast<jfloat>(stats.sprites);
        values[3] = static_cast<jfloat>(stats.drawCalls);
        values[4] = static_cast<jfloat>(stats.vertices);
        values[5] = static_cast<jfloat>(stats.width);
        values[6] = static_cast<jfloat>(stats.height);
    }
    jfloatArray result = env->NewFloatArray(7);
    if (result == nullptr) {
        return nullptr;
    }
    env->SetFloatArrayRegion(result, 0, 7, values);
    return result;
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_forjaengine_engine_NativeEngine_nativeRendererInfo(
    JNIEnv* env,
    jobject /* thiz */,
    jlong handle
) {
    std::string info;
    forja::Engine* engine = engineFromHandle(handle);
    if (engine != nullptr) {
        info = engine->rendererInfo();
    }
    return env->NewStringUTF(info.c_str());
}
