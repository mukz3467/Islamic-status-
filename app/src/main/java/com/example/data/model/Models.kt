package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes

/**
 * Strictly ONLY the three approved Urdu-only Islamic content categories.
 */
enum class ContentCategory(val displayName: String, val shortLabel: String) {
    QURAN("قرآن کی آیات", "قرآن کی آیات"),
    SAHIH_BUKHARI("صحیح بخاری", "صحیح بخاری"),
    SAHIH_MUSLIM("صحیح مسلم", "صحیح مسلم")
}

enum class BackgroundCategory(val displayName: String) {
    ALL("All"),
    MAKKAH("Makkah"),
    MADINAH("Madinah"),
    MASJID("Masjid"),
    NATURE("Nature"),
    WATERFALLS("Waterfalls"),
    RAIN("Rain"),
    SUNSET("Sunrise & Sunset"),
    OCEAN("Ocean"),
    MOUNTAINS("Mountains"),
    NIGHT_SKY("Night Sky"),
    IMPORTED("Imported")
}

enum class MediaTab(val displayName: String) {
    ALL("All Media"),
    VIDEOS("Videos"),
    AUDIO("Audio"),
    FAVORITES("Favorites"),
    IMPORTED("Imported")
}

enum class TypographyPreset(val displayName: String, val description: String) {
    MINIMAL_CINEMATIC("Minimal Cinematic", "Right-aligned clean Nastaliq cinema style"),
    ELEGANT_QURAN("Elegant Urdu", "Centered Noto Nastaliq with subtle gold reference"),
    MODERN_ISLAMIC("Modern Studio", "Crisp Nastaliq with emerald reference pill"),
    CLASSIC_CALLIGRAPHY("Classic Manuscript", "Upper-third balanced Nastaliq composition"),
    EDITORIAL("Editorial", "Top reference label with spacious Urdu body"),
    NATURE_DOCUMENTARY("Nature Documentary", "Lower-third leaving footage unobstructed"),
    SUBTLE_GOLD("Subtle Gold", "Warm champagne-gold Nastaliq hierarchy"),
    CLEAN_WHITE("Clean White", "High-contrast crisp minimalist white Urdu"),
    DARK_GLASS("Dark Glass", "Soft charcoal glass card for busy scenes"),
    CENTERED_REMINDER("Centered Reminder", "Bold high-impact Reels/Shorts Urdu layout")
}

enum class FontChoice(val displayName: String, val isUrduFriendly: Boolean) {
    NASTALIQ("Noto Nastaliq Urdu", true),
    JAKARTA("Plus Jakarta Sans", false),
    PLAYFAIR("Playfair Serif", false)
}

enum class LayerTextAlign(val displayName: String) {
    START("Right (RTL)"),
    CENTER("Center"),
    END("Left (RTL)")
}

enum class TextLayerKind(val label: String) {
    URDU("اردو متن"),
    REFERENCE("حوالہ"),
    CUSTOM("اضافی متن")
}

enum class AnimationStyle(val displayName: String) {
    FADE_IN("Fade"),
    SLIDE_UP("Slide Up"),
    ZOOM_REVEAL("Smooth Zoom"),
    TYPEWRITER("Text Reveal"),
    PULSE_GLOW("Subtle Scale"),
    NONE("Static")
}

enum class ClipTransition(val displayName: String) {
    NONE("Cut"),
    CROSSFADE("Crossfade"),
    FADE_BLACK("Fade Dark")
}

enum class VideoScaleMode(val displayName: String) {
    FILL("Fill 9:16"),
    FIT("Fit Frame")
}

enum class AmbientSound(val displayName: String, val subtitle: String) {
    NONE("None", "Silent track"),
    RAIN("Soft Rain", "Gentle rainfall ambience"),
    OCEAN("Ocean Waves", "Calm coastal surf"),
    WIND("Mountain Breeze", "Peaceful night wind"),
    BIRDS("Dawn Birds", "Morning nature ambience"),
    CUSTOM("Custom Audio", "Imported audio file")
}

enum class SceneMood(val displayName: String) {
    SPIRITUAL("Spiritual"),
    HOPE("Hope & Ease"),
    MERCY("Mercy"),
    PATIENCE("Patience"),
    GRATITUDE("Gratitude"),
    NIGHT("Night Reflection"),
    NATURE("Serene Nature")
}

enum class ProceduralSceneType {
    NONE, RAIN_CLOUDS, MOUNTAINS_DAWN, BIRDS_DUSK, NIGHT_LANTERNS, EMERALD_STREAM
}

enum class ExportResolution(val label: String, val shortLabel: String, val width: Int, val height: Int, val bitRate: Int) {
    HD_720P("720p HD (Fast / Low-RAM)", "720p", 720, 1280, 4_500_000),
    FHD_1080P("1080p Full HD", "1080p", 1080, 1920, 8_000_000)
}

enum class AppThemeMode(val displayName: String) {
    DARK_STUDIO("Dark Studio"),
    EMERALD_NIGHT("Emerald Night")
}

/**
 * Structured Urdu-only Islamic content record persisted in Room (`islamic_content`).
 * Contains NO Arabic Quran/Hadith text, NO Arabic headings, and NO English body text.
 */
data class IslamicContentItem(
    val id: String,
    val category: ContentCategory,
    val titleUrdu: String,
    val urduText: String,
    val surahOrCollectionUrdu: String,
    val itemNumber: String,
    val surahNumber: Int = 0,
    val bookNameUrdu: String = "",
    val translationSource: String,
    val sourceReference: String,
    val sourceEdition: String,
    val verificationStatus: String,
    val mood: SceneMood = SceneMood.SPIRITUAL
)

data class BackgroundScene(
    val id: String,
    val title: String,
    val category: BackgroundCategory,
    @DrawableRes val drawableRes: Int? = null,
    @RawRes val rawVideoRes: Int? = null,
    val proceduralType: ProceduralSceneType = ProceduralSceneType.NONE,
    val videoUri: String? = null,
    val thumbnailPath: String? = null,
    val isImported: Boolean = false,
    val isRealVideo: Boolean = false,
    val durationMs: Long = 6_000L,
    val width: Int = 540,
    val height: Int = 960,
    val defaultMood: SceneMood = SceneMood.SPIRITUAL,
    val suggestedSound: AmbientSound = AmbientSound.NONE,
    val licenseNote: String = "Original bundled royalty-free clip"
) {
    val orientationLabel: String
        get() = when {
            height > width -> "9:16 Vertical"
            width > height -> "Landscape"
            else -> "Square"
        }

    val resolutionLabel: String
        get() = if (width > 0 && height > 0) "${width}×${height}" else "HD"
}

data class ImportedAudioItem(
    val id: String,
    val title: String,
    val filePath: String,
    val durationMs: Long,
    val createdAt: Long = System.currentTimeMillis()
)

data class VideoTimelineClip(
    val id: String,
    val backgroundId: String,
    val title: String,
    val videoUri: String? = null,
    @RawRes val rawVideoRes: Int? = null,
    val startMs: Long = 0L,
    val durationMs: Long = 15_000L,
    val sourceTrimStartMs: Long = 0L,
    val sourceTrimEndMs: Long = 6_000L,
    val speed: Float = 1.0f,
    val muted: Boolean = true,
    val loop: Boolean = true,
    val scaleMode: VideoScaleMode = VideoScaleMode.FILL,
    val rotationDeg: Float = 0f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val transitionIn: ClipTransition = ClipTransition.CROSSFADE,
    val visible: Boolean = true
) {
    val endMs: Long get() = startMs + durationMs
}

data class TextLayer(
    val id: String,
    val kind: TextLayerKind = TextLayerKind.CUSTOM,
    val label: String = kind.label,
    val text: String,
    val startMs: Long = 0L,
    val endMs: Long = 15_000L,
    val posX: Float = 0.5f,
    val posY: Float = 0.46f,
    val fontSizeSp: Float = 18f,
    val fontChoice: FontChoice = FontChoice.NASTALIQ,
    val isBold: Boolean = false,
    val textColorArgb: Long = 0xFFF4F6F8L,
    val alignment: LayerTextAlign = LayerTextAlign.CENTER,
    val lineSpacingMult: Float = 1.95f,
    val letterSpacingEm: Float = 0.0f,
    val bgColorArgb: Long = 0xFF0E1114L,
    val bgOpacity: Float = 0.0f,
    val shadowEnabled: Boolean = true,
    val shadowRadius: Float = 10f,
    val opacity: Float = 1.0f,
    val animationIn: AnimationStyle = AnimationStyle.FADE_IN,
    val animationOut: AnimationStyle = AnimationStyle.FADE_IN,
    val animDurationMs: Long = 900L,
    val visible: Boolean = true,
    val layerOrder: Int = 0
) {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(500L)
}

data class AudioTrackConfig(
    val sound: AmbientSound = AmbientSound.NONE,
    val customAudioUri: String? = null,
    val customAudioName: String? = null,
    val startMs: Long = 0L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 15_000L,
    val volume: Float = 0.55f,
    val fadeInMs: Long = 800L,
    val fadeOutMs: Long = 1200L,
    val muted: Boolean = false,
    val loop: Boolean = true
)

data class VideoProject(
    val id: Long = 0,
    val title: String,
    val contentId: String,
    val backgroundId: String,
    val backgroundVideoUri: String? = null,
    val urduText: String,
    val referenceText: String,
    val durationSeconds: Int = 15,
    val typographyPreset: TypographyPreset = TypographyPreset.ELEGANT_QURAN,
    val overlayDarkness: Float = 0.40f,
    val videoClips: List<VideoTimelineClip> = emptyList(),
    val textLayers: List<TextLayer> = emptyList(),
    val audioConfig: AudioTrackConfig = AudioTrackConfig(),
    val showWatermark: Boolean = true,
    val watermarkText: String = "NoorVideo",
    val watermarkPositionY: Float = 0.90f,
    val resolution: ExportResolution = ExportResolution.HD_720P,
    val fps: Int = 30,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val totalDurationMs: Long
        get() = (durationSeconds.coerceIn(5, 120) * 1000L)
}

data class SavedVideo(
    val id: Long = 0,
    val projectId: Long,
    val title: String,
    val filePath: String,
    val galleryUri: String? = null,
    val durationSeconds: Int,
    val width: Int,
    val height: Int,
    val fps: Int = 30,
    val fileSizeBytes: Long,
    val backgroundId: String,
    val referenceText: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class UserSettings(
    val defaultDurationSeconds: Int = 15,
    val defaultResolution: ExportResolution = ExportResolution.HD_720P,
    val defaultFps: Int = 30,
    val defaultTypographyPreset: TypographyPreset = TypographyPreset.ELEGANT_QURAN,
    val defaultWatermarkEnabled: Boolean = true,
    val defaultWatermarkText: String = "NoorVideo",
    val lowRamMode: Boolean = false,
    val defaultAmbientSound: AmbientSound = AmbientSound.NONE,
    val themeMode: AppThemeMode = AppThemeMode.DARK_STUDIO
)

data class EncoderCapabilities(
    val supports720p: Boolean = true,
    val supports1080p: Boolean = false,
    val maxFps720p: Int = 30,
    val maxFps1080p: Int = 30
) {
    val supports60Fps: Boolean
        get() = maxFps720p >= 60 || maxFps1080p >= 60
}

sealed interface ExportState {
    data object Idle : ExportState
    data class Exporting(val progress: Float, val statusMessage: String) : ExportState
    data class Success(val savedVideo: SavedVideo) : ExportState
    data class Error(val message: String) : ExportState
}
