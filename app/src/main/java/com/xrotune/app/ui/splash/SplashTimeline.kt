package com.xrotune.app.ui.splash

/**
 * Single source of truth for the 6s intro. Every scene reads these fractions, so the beats
 * can never drift apart. Absolute milliseconds are in the comments only.
 */
object SplashTimeline {
    const val DURATION_MS = 6000L

    const val AWAKEN_END = 0.1667f      // 1000ms particles wake, camera pushes in
    const val STREAK_START = 0.1667f    // 1000ms two emerald streaks leave the edges
    const val IMPACT = 0.3333f          // 2000ms collision flash + glow ring
    const val LOGO_END = 0.5833f        // 3500ms the X is fully formed
    const val RINGS_START = 0.5833f     // 3500ms sound-wave rings pulse
    const val BRAND_START = 0.6500f     // 3900ms wordmark + tagline fade in
    const val RINGS_END = 0.8333f       // 5000ms
    const val HOLD_START = 0.8333f      // 5000ms brand hold with a gentle float
    const val FILL_START = 0.9000f      // 5400ms iris starts opening
    const val HOLE_START = 0.9500f      // 5700ms
    const val END = 1.0000f
}
