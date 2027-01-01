package com.pixelgram.android.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Seven built-in palettes. The seed feeds both design systems:
 *  - MD3E: chatScheme(seed, dark) -> Material 3 Expressive tonal palette
 *  - Miuix: keyColor seed -> Monet-based HyperOS scheme
 */
data class StylePreset(val name: String, val accent: Color)

object StylePalettes {
    val presets = listOf(
        StylePreset("奶油蓝", Color(0xFF6E93B8)),
        StylePreset("樱花粉", Color(0xFFE0899E)),
        StylePreset("抹茶绿", Color(0xFF7D9A6B)),
        StylePreset("海盐蓝", Color(0xFF4E8FA8)),
        StylePreset("橘子汽水", Color(0xFFE8823C)),
        StylePreset("薰衣草", Color(0xFF9A87C4)),
        StylePreset("燕麦极简", Color(0xFF9C8A6F)),
    )

    fun byName(name: String): StylePreset? = presets.firstOrNull { it.name == name }
}
