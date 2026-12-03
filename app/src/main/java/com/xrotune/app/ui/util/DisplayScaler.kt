package com.xrotune.app.ui.util

import kotlin.math.roundToInt

/**
 * Keeps the layout canvas identical on every phone.
 *
 * A 1080p phone at 420 dpi is 411 dp wide, and that is the width the screens here were
 * designed against. Deriving the density from the screen width gives every phone the same
 * 411 dp canvas, so cards and text keep their proportions instead of being squeezed on a
 * 360 dp device or stretched on a 480 dp one.
 *
 * Tablets keep their own density: stretching 411 dp across a 10" panel would just make
 * everything enormous.
 */
object DisplayScaler {

    /** 1080 px / (420 / 160). */
    const val REFERENCE_WIDTH_DP = 411f

    private const val MIN_DPI = 200
    private const val MAX_DPI = 640

    /** Returns null when the device should keep its own density. */
    fun targetDensityDpi(widthPx: Int, smallestWidthDp: Int): Int? {
        if (widthPx <= 0) return null
        if (smallestWidthDp >= 600) return null
        return (widthPx / REFERENCE_WIDTH_DP).roundToInt().coerceIn(MIN_DPI, MAX_DPI)
    }
}
