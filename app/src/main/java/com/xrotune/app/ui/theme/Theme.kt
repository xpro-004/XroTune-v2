package com.xrotune.app.ui.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.xrotune.app.ui.components.NoRippleIndication

private fun scheme(c: EncoreColors, dark: Boolean) =
    if (dark) {
        darkColorScheme(
            primary = c.green,
            onPrimary = c.onGreen,
            primaryContainer = c.greenDeep,
            onPrimaryContainer = c.greenBright,
            secondary = c.green,
            onSecondary = c.onGreen,
            secondaryContainer = c.contrasting,
            onSecondaryContainer = c.textPrimary,
            tertiary = c.greenBright,
            onTertiary = c.onGreen,
            background = c.base,
            onBackground = c.textPrimary,
            surface = c.base,
            onSurface = c.textPrimary,
            surfaceVariant = c.tinted,
            onSurfaceVariant = c.textSubdued,
            surfaceContainer = c.elevated,
            surfaceContainerHigh = c.contrasting,
            surfaceContainerHighest = c.card,
            outline = c.divider,
            outlineVariant = c.divider,
            scrim = c.scrim,
            error = c.error,
            onError = c.textPrimary
        )
    } else {
        lightColorScheme(
            primary = c.green,
            onPrimary = c.onGreen,
            primaryContainer = c.greenDeep,
            onPrimaryContainer = c.textPrimary,
            secondary = c.green,
            onSecondary = c.onGreen,
            secondaryContainer = c.contrasting,
            onSecondaryContainer = c.textPrimary,
            tertiary = c.greenBright,
            onTertiary = c.onGreen,
            background = c.base,
            onBackground = c.textPrimary,
            surface = c.base,
            onSurface = c.textPrimary,
            surfaceVariant = c.tinted,
            onSurfaceVariant = c.textSubdued,
            surfaceContainer = c.tinted,
            surfaceContainerHigh = c.elevated,
            surfaceContainerHighest = c.contrasting,
            outline = c.divider,
            outlineVariant = c.divider,
            scrim = c.scrim,
            error = c.error,
            onError = c.textPrimary
        )
    }

@Composable
fun XroTuneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    amoledBlack: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = when {
        darkTheme && amoledBlack -> EncoreAmoled
        darkTheme -> EncoreDark
        else -> EncoreLight
    }

    CompositionLocalProvider(
        LocalEncore provides palette,
        LocalIndication provides NoRippleIndication
    ) {
        MaterialTheme(
            colorScheme = scheme(palette, darkTheme),
            typography = XroTuneTypography,
            shapes = EncoreShapes,
            content = content
        )
    }
}
