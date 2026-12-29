package com.forjaengine.engine

data class EngineStats(
    val fps: Float,
    val frameMs: Float,
    val sprites: Int,
    val vertices: Int,
    val drawCalls: Int,
    val width: Int,
    val height: Int,
)

class NativeEngine {
    @Volatile
    private var handle: Long = 0L

    val isCreated: Boolean
        get() = handle != 0L

    fun create(): Boolean {
        if (handle != 0L) {
            return true
        }
        val created = nativeCreate()
        if (created == 0L) {
            return false
        }
        handle = created
        return true
    }

    fun destroy() {
        val current = handle
        if (current != 0L) {
            handle = 0L
            nativeDestroy(current)
        }
    }

    fun resize(width: Int, height: Int) {
        val current = handle
        if (current != 0L) {
            nativeResize(current, width, height)
        }
    }

    fun setPaused(paused: Boolean) {
        val current = handle
        if (current != 0L) {
            nativeSetPaused(current, paused)
        }
    }

    fun setSpriteCount(count: Int) {
        val current = handle
        if (current != 0L) {
            nativeSetSpriteCount(current, count)
        }
    }

    fun renderFrame() {
        val current = handle
        if (current != 0L) {
            nativeRenderFrame(current)
        }
    }

    fun readStats(): EngineStats? {
        val current = handle
        if (current == 0L) {
            return null
        }
        val values = nativeGetStats(current)
        if (values.size < 7) {
            return null
        }
        return EngineStats(
            fps = values[0],
            frameMs = values[1],
            sprites = values[2].toInt(),
            vertices = values[4].toInt(),
            drawCalls = values[3].toInt(),
            width = values[5].toInt(),
            height = values[6].toInt(),
        )
    }

    fun rendererInfo(): String {
        val current = handle
        if (current == 0L) {
            return ""
        }
        return nativeRendererInfo(current)
    }

    private external fun nativeCreate(): Long

    private external fun nativeDestroy(handle: Long)

    private external fun nativeResize(handle: Long, width: Int, height: Int)

    private external fun nativeSetPaused(handle: Long, paused: Boolean)

    private external fun nativeSetSpriteCount(handle: Long, count: Int)

    private external fun nativeRenderFrame(handle: Long)

    private external fun nativeGetStats(handle: Long): FloatArray

    private external fun nativeRendererInfo(handle: Long): String

    companion object {
        init {
            System.loadLibrary("forja_engine")
        }
    }
}
