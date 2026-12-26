package com.example.data.content

import com.example.data.model.AnimationStyle
import com.example.data.model.FontChoice
import com.example.data.model.LayerTextAlign
import com.example.data.model.TextLayer
import com.example.data.model.TextLayerKind
import com.example.data.model.TypographyPreset
import java.util.UUID

/**
 * Generates 10 genuinely distinct, Urdu-only vertical 9:16 compositions using
 * Noto Nastaliq Urdu (`FontChoice.NASTALIQ`) with generous line spacing and
 * social-media safe margins.
 *
 * Strictly NEVER adds Arabic text, Bismillah, Arabic calligraphy, or English layers.
 */
object TypographyPresets {

    fun buildLayers(
        preset: TypographyPreset,
        urduText: String,
        referenceText: String,
        durationMs: Long
    ): List<TextLayer> {
        val end = durationMs.coerceAtLeast(3_000L)
        val layers = mutableListOf<TextLayer>()
        var order = 0

        val isRightAligned = preset == TypographyPreset.MINIMAL_CINEMATIC ||
            preset == TypographyPreset.EDITORIAL ||
            preset == TypographyPreset.NATURE_DOCUMENTARY
        // In RTL layout, LayerTextAlign.START aligns text to the right edge
        val align = if (isRightAligned) LayerTextAlign.START else LayerTextAlign.CENTER
        val xPos = if (isRightAligned) 0.52f else 0.50f

        val bodyColor = when (preset) {
            TypographyPreset.SUBTLE_GOLD -> 0xFFECD28EL
            TypographyPreset.MODERN_ISLAMIC -> 0xFFEDF9F4L
            else -> 0xFFF7F8FAL
        }
        val refColor = when (preset) {
            TypographyPreset.MODERN_ISLAMIC -> 0xFF56D4A5L
            TypographyPreset.SUBTLE_GOLD,
            TypographyPreset.ELEGANT_QURAN,
            TypographyPreset.CLASSIC_CALLIGRAPHY -> 0xFFD4B268L
            else -> 0xFFCBD5E1L
        }

        val bgOpacity = when (preset) {
            TypographyPreset.DARK_GLASS -> 0.62f
            TypographyPreset.MODERN_ISLAMIC -> 0.36f
            else -> 0f
        }

        val bodyY = when (preset) {
            TypographyPreset.NATURE_DOCUMENTARY -> 0.66f
            TypographyPreset.CLASSIC_CALLIGRAPHY -> 0.34f
            TypographyPreset.EDITORIAL -> 0.48f
            TypographyPreset.CENTERED_REMINDER -> 0.45f
            else -> 0.46f
        }

        val refY = when (preset) {
            TypographyPreset.EDITORIAL -> 0.28f
            TypographyPreset.NATURE_DOCUMENTARY -> 0.80f
            TypographyPreset.CLASSIC_CALLIGRAPHY -> 0.54f
            TypographyPreset.CENTERED_REMINDER -> 0.66f
            else -> (bodyY + 0.19f).coerceAtMost(0.82f)
        }

        val anim = when (preset) {
            TypographyPreset.MINIMAL_CINEMATIC, TypographyPreset.CLEAN_WHITE -> AnimationStyle.FADE_IN
            TypographyPreset.MODERN_ISLAMIC, TypographyPreset.NATURE_DOCUMENTARY -> AnimationStyle.SLIDE_UP
            TypographyPreset.CENTERED_REMINDER -> AnimationStyle.ZOOM_REVEAL
            TypographyPreset.EDITORIAL -> AnimationStyle.TYPEWRITER
            else -> AnimationStyle.FADE_IN
        }

        val urduFontSize = when (preset) {
            TypographyPreset.CENTERED_REMINDER -> 18f
            TypographyPreset.NATURE_DOCUMENTARY -> 14.5f
            TypographyPreset.ELEGANT_QURAN -> 17f
            TypographyPreset.CLEAN_WHITE -> 16.5f
            else -> 15.5f
        }

        if (preset == TypographyPreset.EDITORIAL && referenceText.isNotBlank()) {
            layers += TextLayer(
                id = newId("ref"),
                kind = TextLayerKind.REFERENCE,
                label = "حوالہ",
                text = referenceText,
                startMs = 0L,
                endMs = end,
                posX = xPos,
                posY = refY,
                fontSizeSp = 11f,
                fontChoice = FontChoice.NASTALIQ,
                isBold = false,
                textColorArgb = refColor,
                alignment = align,
                lineSpacingMult = 1.9f,
                bgColorArgb = 0xFF0E1115L,
                bgOpacity = if (bgOpacity > 0f) bgOpacity * 0.85f else 0f,
                shadowEnabled = true,
                shadowRadius = 7f,
                animationIn = AnimationStyle.FADE_IN,
                layerOrder = order++
            )
        }

        if (urduText.isNotBlank()) {
            layers += TextLayer(
                id = newId("ur"),
                kind = TextLayerKind.URDU,
                label = "اردو متن",
                text = urduText,
                startMs = if (preset == TypographyPreset.NATURE_DOCUMENTARY) 250L else 0L,
                endMs = end,
                posX = xPos,
                posY = bodyY.coerceIn(0.24f, 0.72f),
                fontSizeSp = urduFontSize,
                fontChoice = FontChoice.NASTALIQ,
                isBold = false,
                textColorArgb = bodyColor,
                alignment = align,
                lineSpacingMult = when (preset) {
                    TypographyPreset.CENTERED_REMINDER -> 2.10f
                    TypographyPreset.NATURE_DOCUMENTARY -> 1.90f
                    else -> 2.00f
                },
                bgColorArgb = 0xFF0E1115L,
                bgOpacity = bgOpacity,
                shadowEnabled = true,
                shadowRadius = if (preset == TypographyPreset.CLEAN_WHITE) 12f else 9f,
                animationIn = anim,
                layerOrder = order++
            )
        }

        if (preset != TypographyPreset.EDITORIAL && referenceText.isNotBlank()) {
            layers += TextLayer(
                id = newId("ref"),
                kind = TextLayerKind.REFERENCE,
                label = "حوالہ",
                text = referenceText,
                startMs = 400L,
                endMs = end,
                posX = xPos,
                posY = refY.coerceIn(0.24f, 0.84f),
                fontSizeSp = 10.5f,
                fontChoice = FontChoice.NASTALIQ,
                isBold = false,
                textColorArgb = refColor,
                alignment = align,
                lineSpacingMult = 1.85f,
                bgColorArgb = if (preset == TypographyPreset.MODERN_ISLAMIC) 0xFF103528L else 0xFF0E1115L,
                bgOpacity = if (preset == TypographyPreset.MODERN_ISLAMIC) 0.76f else if (bgOpacity > 0f) bgOpacity * 0.85f else 0f,
                shadowEnabled = true,
                shadowRadius = 7f,
                animationIn = AnimationStyle.FADE_IN,
                layerOrder = order++
            )
        }

        return layers
    }

    private fun newId(prefix: String): String = "${prefix}_${UUID.randomUUID().toString().take(6)}"
}
