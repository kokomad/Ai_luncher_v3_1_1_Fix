package com.ailuncher.app

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import kotlin.math.sin

/** Animated purple/cyan glow live wallpaper, paused whenever it is not visible. */
class AiLiveWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = GlowEngine()

    private inner class GlowEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var visibleNow = false
        private val started = System.currentTimeMillis()
        private val frame = object : Runnable {
            override fun run() {
                if (!visibleNow) return
                drawFrame()
                handler.postDelayed(this, 40L)
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            visibleNow = visible
            handler.removeCallbacks(frame)
            if (visible) handler.post(frame)
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            drawFrame()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visibleNow = false
            handler.removeCallbacks(frame)
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            visibleNow = false
            handler.removeCallbacks(frame)
            super.onDestroy()
        }

        private fun drawFrame() {
            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas() ?: return
                val w = canvas.width.toFloat()
                val h = canvas.height.toFloat()
                val t = (System.currentTimeMillis() - started) / 1000f
                canvas.drawColor(Color.rgb(7, 9, 22))
                paint.shader = android.graphics.LinearGradient(0f, 0f, w, h,
                    intArrayOf(Color.rgb(7, 9, 22), Color.rgb(22, 13, 52), Color.rgb(5, 18, 32)),
                    null, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, paint)

                val x1 = w * (0.25f + 0.13f * sin(t * 0.42f))
                val y1 = h * (0.34f + 0.10f * sin(t * 0.31f + 1f))
                val r1 = w * 0.52f
                paint.shader = RadialGradient(x1, y1, r1,
                    intArrayOf(0x885E42D6.toInt(), 0x335E42D6, Color.TRANSPARENT),
                    floatArrayOf(0f, .45f, 1f), Shader.TileMode.CLAMP)
                canvas.drawCircle(x1, y1, r1, paint)

                val x2 = w * (0.78f + 0.12f * sin(t * 0.27f + 2f))
                val y2 = h * (0.70f + 0.12f * sin(t * 0.36f))
                val r2 = w * .48f
                paint.shader = RadialGradient(x2, y2, r2,
                    intArrayOf(0x7740C7E8, 0x2240C7E8, Color.TRANSPARENT),
                    floatArrayOf(0f, .48f, 1f), Shader.TileMode.CLAMP)
                canvas.drawCircle(x2, y2, r2, paint)

                paint.shader = null
                paint.color = 0x22FFFFFF
                paint.strokeWidth = 1.2f
                val drift = (t * 18f) % (h + 120f)
                for (i in 0..5) {
                    val y = (drift + i * h / 6f) % h
                    canvas.drawLine(w * .08f, y, w * .92f, y - h * .035f, paint)
                }
            } catch (_: Exception) {
                // Android may destroy the surface while changing wallpapers.
            } finally {
                if (canvas != null) try { holder.unlockCanvasAndPost(canvas) } catch (_: Exception) { }
            }
        }
    }
}
