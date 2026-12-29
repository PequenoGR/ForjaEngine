package com.forjaengine.editor.nativecore

import android.content.Context
import android.opengl.GLSurfaceView
import android.util.AttributeSet
import com.forjaengine.engine.EngineStats
import com.forjaengine.engine.NativeEngine
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class NativeEngineView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : GLSurfaceView(context, attrs) {

    private val renderer = NativeRenderer()

    @Volatile
    private var requestedSpriteCount: Int = 4

    @Volatile
    private var paused: Boolean = false

    @Volatile
    var latestStats: EngineStats? = null
        private set

    @Volatile
    var rendererInfo: String = ""
        private set

    @Volatile
    var initFailed: Boolean = false
        private set

    init {
        setEGLContextClientVersion(3)
        setEGLConfigChooser(8, 8, 8, 8, 16, 0)
        preserveEGLContextOnPause = true
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    fun setSpriteCount(count: Int) {
        if (count == requestedSpriteCount) {
            return
        }
        requestedSpriteCount = count
        queueEvent {
            if (renderer.engine.isCreated) {
                renderer.engine.setSpriteCount(count)
            }
        }
    }

    override fun onPause() {
        paused = true
        renderer.engine.setPaused(true)
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        paused = false
        renderer.engine.setPaused(false)
    }

    override fun onDetachedFromWindow() {
        if (!renderer.surfaceCreated) {
            super.onDetachedFromWindow()
            return
        }
        val latch = CountDownLatch(1)
        onResume()
        queueEvent {
            renderer.release()
            latch.countDown()
        }
        try {
            latch.await(1, TimeUnit.SECONDS)
        } catch (interrupted: InterruptedException) {
            Thread.currentThread().interrupt()
        }
        super.onDetachedFromWindow()
    }

    private inner class NativeRenderer : GLSurfaceView.Renderer {
        val engine = NativeEngine()

        @Volatile
        var surfaceCreated: Boolean = false
            private set

        override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
            surfaceCreated = true
            if (engine.isCreated) {
                engine.destroy()
            }
            val created = engine.create()
            initFailed = !created
            if (created) {
                engine.setPaused(paused)
                engine.setSpriteCount(requestedSpriteCount)
                rendererInfo = engine.rendererInfo()
            } else {
                rendererInfo = ""
                latestStats = null
            }
        }

        override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
            if (engine.isCreated) {
                engine.resize(width, height)
            }
        }

        override fun onDrawFrame(gl: GL10?) {
            if (!engine.isCreated) {
                return
            }
            engine.renderFrame()
            latestStats = engine.readStats()
        }

        fun release() {
            if (engine.isCreated) {
                engine.destroy()
            }
            latestStats = null
        }
    }
}
