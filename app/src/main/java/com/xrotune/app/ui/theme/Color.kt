package com.xrotune.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Encore-style palette: one near-black stack, one green accent, flat fills.
 * Both palettes are read through [Encore.colors] so the UI follows the system
 * light/dark setting instead of being pinned to the dark values.
 */
@Immutable
data class EncoreColors(
    val base: Color,
    val tinted: Color,
    val elevated: Color,
    val contrasting: Color,
    val card: Color,
    val placeholder: Color,
    val green: Color,
    val greenPressed: Color,
    val greenBright: Color,
    val greenDeep: Color,
    val onGreen: Color,
    val textPrimary: Color,
    val textSubdued: Color,
    val divider: Color,
    val scrim: Color,
    val error: Color,
    val warning: Color,
    val isDark: Boolean
)

val EncoreDark = EncoreColors(
    base = Color(0xFF121212),
    tinted = Color(0xFF1F1F1F),
    elevated = Color(0xFF242424),
    contrasting = Color(0xFF2A2A2A),
    card = Color(0xFF2F2F2F),
    placeholder = Color(0xFF444444),
    green = Color(0xFF00FA7D),
    greenPressed = Color(0xFF00D96C),
    greenBright = Color(0xFF3BE477),
    greenDeep = Color(0xFF159542),
    onGreen = Color(0xFF000000),
    textPrimary = Color(0xFFFFFFFF),
    textSubdued = Color(0xFFA7A7A7),
    divider = Color(0xFF2A2A2A),
    scrim = Color(0xCC000000),
    error = Color(0xFFE91429),
    warning = Color(0xFFFFA42B),
    isDark = true
)

val EncoreAmoled = EncoreDark.copy(
    base = Color(0xFF000000),
    tinted = Color(0xFF070707),
    elevated = Color(0xFF0E0E0E),
    contrasting = Color(0xFF151515),
    card = Color(0xFF1B1B1B),
    placeholder = Color(0xFF2E2E2E),
    divider = Color(0xFF171717),
    scrim = Color(0xE6000000)
)

val EncoreLight = EncoreColors(
    base = Color(0xFFFFFFFF),
    tinted = Color(0xFFF5F5F5),
    elevated = Color(0xFFEBEBEB),
    contrasting = Color(0xFFE0E0E0),
    card = Color(0xFFEFEFEF),
    placeholder = Color(0xFFC7C7C7),
    green = Color(0xFF00C766),
    greenPressed = Color(0xFF00A957),
    greenBright = Color(0xFF00E070),
    greenDeep = Color(0xFF0A7F45),
    onGreen = Color(0xFF000000),
    textPrimary = Color(0xFF121212),
    textSubdued = Color(0xFF5E5E5E),
    divider = Color(0xFFE0E0E0),
    scrim = Color(0x66000000),
    error = Color(0xFFD3121F),
    warning = Color(0xFFC77700),
    isDark = false
)

val LocalEncore = staticCompositionLocalOf { EncoreDark }

object Encore {
    val colors: EncoreColors
        @Composable
        @ReadOnlyComposable
        get() = LocalEncore.current
}
