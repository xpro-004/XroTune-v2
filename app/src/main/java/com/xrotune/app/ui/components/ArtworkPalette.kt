package com.xrotune.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Dominant colour of the album art, used to tint the player background. Coil already
 * caches the bitmaps, so this only samples a 24x24 copy and keeps the result in memory.
 */
object ArtworkPalette {

    private val cache = LruCache<String, Color>(32)

    suspend fun dominant(context: Context, url: String?, fallback: Color): Color {
        val clean = url?.trim()?.takeIf { it.isNotBlank() } ?: return fallback
        cache.get(clean)?.let { return it }

        val sampled = withContext(Dispatchers.IO) {
            runCatching {
                val request = ImageRequest.Builder(context)
                    .data(clean)
                    .size(96)
                    .allowHardware(false)
                    .build()
                val result = context.imageLoader.execute(request)
                val bitmap = (result as? SuccessResult)?.drawable?.toBitmap() ?: return@runCatching null
                sample(bitmap)
            }.getOrNull()
        } ?: return fallback

        cache.put(clean, sampled)
        return sampled
    }

    private fun sample(source: Bitmap): Color? {
        val small = Bitmap.createScaledBitmap(source, 24, 24, true)
        val hsv = FloatArray(3)
        var weightSum = 0.0
        var r = 0.0
        var g = 0.0
        var b = 0.0

        for (y in 0 until small.height) {
            for (x in 0 until small.width) {
                val pixel = small.getPixel(x, y)
                val red = (pixel shr 16 and 0xFF) / 255f
                val green = (pixel shr 8 and 0xFF) / 255f
                val blue = (pixel and 0xFF) / 255f
                android.graphics.Color.RGBToHSV(
                    (red * 255).toInt(),
                    (green * 255).toInt(),
                    (blue * 255).toInt(),
                    hsv
                )
                // Skip clipped blacks/whites and washed-out greys: they tint nothing.
                if (hsv[2] < 0.16f || hsv[2] > 0.96f || hsv[1] < 0.18f) continue
                val weight = (0.35f + hsv[1]).toDouble()
                weightSum += weight
                r += red * weight
                g += green * weight
                b += blue * weight
            }
        }
        if (small !== source) small.recycle()
        if (weightSum == 0.0) return null

        val color = Color(
            red = (r / weightSum).toFloat().coerceIn(0f, 1f),
            green = (g / weightSum).toFloat().coerceIn(0f, 1f),
            blue = (b / weightSum).toFloat().coerceIn(0f, 1f)
        )
        // Keep the tint readable on a black UI.
        return lerpToward(color, 0.35f)
    }

    private fun lerpToward(color: Color, amount: Float): Color = Color(
        red = color.red + (1f - color.red) * amount * 0.35f,
        green = color.green + (1f - color.green) * amount * 0.35f,
        blue = color.blue + (1f - color.blue) * amount * 0.35f
    )
}
