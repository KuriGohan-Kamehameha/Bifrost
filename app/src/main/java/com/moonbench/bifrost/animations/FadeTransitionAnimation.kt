package com.moonbench.bifrost.animations

import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.moonbench.bifrost.tools.LedController
import kotlin.math.roundToInt

class FadeTransitionAnimation(
    ledController: LedController,
    initialColor: Int,
    initialRightColor: Int = initialColor,
    initialEndColor: Int = DEFAULT_END_COLOR,
    initialEndRightColor: Int = initialEndColor,
    var throughBlack: Boolean = false
) : LedAnimation(ledController) {

    companion object {
        const val DEFAULT_END_COLOR: Int = 0xFF00FFFF.toInt()
    }

    override val type: LedAnimationType = LedAnimationType.FADE_TRANSITION
    override val needsColorSelection: Boolean = true

    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var targetColor: Int = initialColor
    private var targetRightColor: Int = initialRightColor
    private var endColor: Int = initialEndColor
    private var endRightColor: Int = initialEndRightColor
    private var targetBrightness: Int = 255
    private var speed: Float = 0.5f
    private var progress = 0f
    private var direction = 1
    private var nextFrameAt = 0L

    override fun setTargetColor(color: Int) {
        targetColor = color
    }

    override fun setTargetRightColor(color: Int) {
        targetRightColor = color
    }

    override fun setFadeEndColor(color: Int) {
        endColor = color
    }

    override fun setFadeEndRightColor(color: Int) {
        endRightColor = color
    }

    override fun setTargetBrightness(brightness: Int) {
        targetBrightness = brightness.coerceIn(0, 255)
    }

    override fun setSpeed(speed: Float) {
        this.speed = speed.coerceIn(0f, 1f)
    }

    private fun fadeColor(start: Int, end: Int, step: Float): Int =
        if (throughBlack) fadeThroughBlack(start, end, progress, step)
        else lerpColor(start, end, progress)

    private val runnable = object : Runnable {
        override fun run() {
            if (!running) return

            val speedFactor = fadeStep(speed, throughBlack)
            val currentLeftColor = fadeColor(targetColor, endColor, speedFactor)
            val currentRightColor = fadeColor(targetRightColor, endRightColor, speedFactor)

            val globalScale = targetBrightness / 255f

            val lr = (Color.red(currentLeftColor) * globalScale).roundToInt().coerceIn(0, 255)
            val lg = (Color.green(currentLeftColor) * globalScale).roundToInt().coerceIn(0, 255)
            val lb = (Color.blue(currentLeftColor) * globalScale).roundToInt().coerceIn(0, 255)

            val rr = (Color.red(currentRightColor) * globalScale).roundToInt().coerceIn(0, 255)
            val rg = (Color.green(currentRightColor) * globalScale).roundToInt().coerceIn(0, 255)
            val rb = (Color.blue(currentRightColor) * globalScale).roundToInt().coerceIn(0, 255)

            ledController.setLedColor(lr, lg, lb,
                leftTop = true, leftBottom = true,
                rightTop = false, rightBottom = false)
            ledController.setLedColor(rr, rg, rb,
                leftTop = false, leftBottom = false,
                rightTop = true, rightBottom = true)

            progress += speedFactor * direction

            // Avoid an extra frame from float accumulation over the 400 slow steps.
            val tolerance = if (throughBlack && speed == 0f) 0.00001f else 0f
            if (progress >= 1f - tolerance) {
                progress = 1f
                direction = -1
            } else if (progress <= tolerance) {
                progress = 0f
                direction = 1
            }

            val delay = adjustedAnimationDelay(FADE_FRAME_MS, targetBrightness)
            if (throughBlack && speed == 0f) {
                // Keep the cycle on time without replaying missed frames after a stall.
                val now = SystemClock.uptimeMillis()
                nextFrameAt += delay
                if (nextFrameAt <= now) nextFrameAt = now + delay
                handler.postAtTime(this, nextFrameAt)
            } else {
                nextFrameAt = 0L
                handler.postDelayed(this, delay)
            }
        }
    }

    override fun start() {
        if (running) return
        running = true
        nextFrameAt = 0L
        handler.post(runnable)
    }

    override fun stop() {
        running = false
        handler.removeCallbacksAndMessages(null)
        ledController.setLedColor(
            0,
            0,
            0,
            leftTop = true,
            leftBottom = true,
            rightTop = true,
            rightBottom = true
        )
    }

}