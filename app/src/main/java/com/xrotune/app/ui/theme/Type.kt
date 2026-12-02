package com.xrotune.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.xrotune.app.R

// One family for the whole UI, weight does the work. Outfit stays available for
// the wordmark only.
val OutfitFontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.Medium),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold)
)

val PlusJakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium)
)

private fun style(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = PlusJakartaFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp
)

/** Encore scale: 11 / 13 / 16 / 20 / 24 / 32 / 40 / 48. */
val XroTuneTypography = Typography(
    displayLarge = style(48, 54, FontWeight.Bold, (-1.0)),
    displayMedium = style(40, 46, FontWeight.Bold, (-0.8)),
    displaySmall = style(32, 38, FontWeight.Bold, (-0.6)),
    headlineLarge = style(28, 34, FontWeight.Bold, (-0.4)),
    headlineMedium = style(24, 30, FontWeight.Bold, (-0.3)),
    headlineSmall = style(20, 26, FontWeight.Bold, (-0.2)),
    titleLarge = style(20, 26, FontWeight.Bold),
    titleMedium = style(16, 22, FontWeight.SemiBold),
    titleSmall = style(14, 20, FontWeight.SemiBold),
    bodyLarge = style(16, 24, FontWeight.Normal),
    bodyMedium = style(14, 20, FontWeight.Normal),
    bodySmall = style(13, 18, FontWeight.Normal),
    labelLarge = style(14, 18, FontWeight.SemiBold),
    labelMedium = style(13, 16, FontWeight.SemiBold),
    labelSmall = style(11, 14, FontWeight.Medium, 0.3)
)
