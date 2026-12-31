package com.moonbench.bifrost.animations

import kotlin.math.abs
import kotlin.math.roundToInt

internal const val FADE_FRAME_MS = 30L
private const val SLOW_HALF_CYCLE_MS = 12_000L

internal fun fadeStep(speed: Float, throughBlack: Boolean): Float =
    if (throughBlack && speed == 0f) FADE_FRAME_MS.toFloat() / SLOW_HALF_CYCLE_MS
    else 0.01f + 0.04f * speed

/** Dim one endpoint at a time. The frame nearest the midpoint must be black
 * even when the selected speed skips directly across 0.5. */
internal fun fadeThroughBlack(start: Int, end: Int, progress: Float, step: Float): Int {
    val scale = abs(2f * progress - 1f)
    if (scale <= step + 1e-6f) return 0xFF000000.toInt()

    val color = if (progress < 0.5f) start else end
    val r = ((color ushr 16 and 255) * scale).roundToInt()
    val g = ((color ushr 8 and 255) * scale).roundToInt()
    val b = ((color and 255) * scale).roundToInt()
    return 0xFF000000.toInt() or (r shl 16) or (g shl 8) or b
}
