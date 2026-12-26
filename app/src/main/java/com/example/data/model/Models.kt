package com.example.data.model

import androidx.annotation.DrawableRes

enum class ContentCategory(val displayName: String, val shortLabel: String) {
    QURAN("Quranic Ayat", "Quran"),
    HADITH("Authentic Hadith", "Hadith"),
    REMINDERS("Daily Reminders", "Reminders"),
    DUAS("Duas", "Duas"),
    WISDOM("Islamic Wisdom", "Wisdom")
}

enum class BackgroundCategory(val displayName: String) {
    ALL("All"),
    MAKKAH_MADINAH("Makkah & Madinah"),
    WATERFALL("Waterfalls & Rivers"),
    MOUNTAINS_FOREST("Mountains & Forest"),
    RAIN_CLOUDS("Rain & Clouds"),
    OCEAN_SUNSET("Ocean & Sunset"),
    BIRDS_NATURE("Birds & Scenery"),
    MASJID("Masjid"),
    IMPORTED("My Imports")
}

enum class LanguageMode(val displayName: String) {
    ARABIC_ENGLISH("Arabic + English"),
    ARABIC_URDU("Arabic + Urdu"),
    TRILINGUAL("Arabic + Urdu + English"),
    ARABIC_ONLY("Arabic Only"),
    ENGLISH_ONLY("English Only"),
    URDU_ONLY("Urdu Only")
}

enum class TextStylePreset(val displayName: String) {
    CLASSIC_GOLD("Classic Gold"),
    PURE_MINIMAL("Pure Minimal"),
    GLASS_CARD("Soft Veil"),
    CINEMATIC_GLOW("Cinematic Glow"),
    EMERALD_BANNER("Emerald Accent")
}

enum class FontChoice(val displayName: String, val isArabicFriendly: Boolean) {
    AMIRI("Amiri Naskh", true),
    CAIRO("Cairo Modern", true),
    NASTALIQ("Noto Nastaliq", true),
    PLAYFAIR("Playfair Serif", false),
    JAKARTA("Plus Jakarta", false)
}

enum class AnimationStyle(val displayName: String) {
    FADE_IN("Gentle Fade"),
    SLIDE_UP("Soft Rise"),
    ZOOM_REVEAL("Cinematic Zoom"),
    TYPEWRITER("Line Reveal"),
    PULSE_GLOW("Serene Glow"),
    NONE("Static")
}

enum class AmbientSound(val displayName: String, val subtitle: String) {
    NONE("No Sound", "Silent video"),
    RAIN("Soft Rain", "Calming rainfall"),
    OCEAN("Ocean Waves", "Gentle sea surf"),
    WIND("Mountain Breeze", "Peaceful night wind"),
    BIRDS("Dawn Birds", "Morning forest ambience"),
    CUSTOM("Custom Audio", "Imported audio track")
}

enum class SceneMood {
    SPIRITUAL, HOPE, MERCY, PATIENCE, GRATITUDE, NIGHT, NATURE
}

enum class ProceduralSceneType {
    NONE, RAIN_CLOUDS, MOUNTAINS_DAWN, BIRDS_DUSK, NIGHT_LANTERNS, EMERALD_STREAM
}

enum class ExportResolution(val label: String, val width: Int, val height: Int, val bitRate: Int) {
    HD_720P("720p (Low-RAM)", 720, 1280, 4_500_000),
    FHD_1080P("1080p Full HD", 1080, 1920, 7_500_000)
}

data class IslamicContentItem(
    val id: String,
    val category: ContentCategory,
    val title: String,
    val arabicText: String,
    val urduTranslation: String,
    val englishTranslation: String,
    val reference: String,
    val surahName: String = "",
    val surahNumber: Int = 0,
    val ayahNumber: String = "",
    val authenticityGrade: String = "",
    val mood: SceneMood = SceneMood.SPIRITUAL
)

data class BackgroundScene(
    val id: String,
    val title: String,
    val category: BackgroundCategory,
    @DrawableRes val drawableRes: Int? = null,
    val proceduralType: ProceduralSceneType = ProceduralSceneType.NONE,
    val videoUri: String? = null,
    val isImported: Boolean = false,
    val durationMs: Long = 60_000L,
    val defaultMood: SceneMood = SceneMood.SPIRITUAL,
    val accentColorHex: Long = 0xFF0A2E22L,
    val suggestedSound: AmbientSound = AmbientSound.WIND,
    val licenseNote: String = "Original bundled artwork — Royalty-free"
)

data class VideoProject(
    val id: Long = 0,
    val title: String,
    val contentId: String,
    val backgroundId: String,
    val backgroundVideoUri: String? = null,
    val arabicText: String,
    val urduText: String,
    val englishText: String,
    val referenceText: String,
    val languageMode: LanguageMode = LanguageMode.ARABIC_ENGLISH,
    val durationSeconds: Int = 15,
    val textStylePreset: TextStylePreset = TextStylePreset.CLASSIC_GOLD,
    val arabicFont: FontChoice = FontChoice.AMIRI,
    val translationFont: FontChoice = FontChoice.JAKARTA,
    val animationStyle: AnimationStyle = AnimationStyle.FADE_IN,
    val textColorArgb: Long = 0xFFFDF6E3L,
    val accentColorArgb: Long = 0xFFE3BE6AL,
    val shadowEnabled: Boolean = true,
    val shadowRadius: Float = 10f,
    val textScale: Float = 1.0f,
    val textPositionX: Float = 0.5f,
    val textPositionY: Float = 0.48f,
    val overlayDarkness: Float = 0.42f,
    val videoSpeed: Float = 1.0f,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 15_000L,
    val ambientSound: AmbientSound = AmbientSound.RAIN,
    val audioVolume: Float = 0.55f,
    val customAudioUri: String? = null,
    val customAudioName: String? = null,
    val showWatermark: Boolean = true,
    val watermarkText: String = "NoorVideo",
    val watermarkPositionY: Float = 0.88f,
    val showBismillah: Boolean = false,
    val resolution: ExportResolution = ExportResolution.HD_720P,
    val fps: Int = 30,
    val updatedAt: Long = System.currentTimeMillis()
)

data class SavedVideo(
    val id: Long = 0,
    val projectId: Long,
    val title: String,
    val filePath: String,
    val galleryUri: String? = null,
    val durationSeconds: Int,
    val width: Int,
    val height: Int,
    val fileSizeBytes: Long,
    val backgroundId: String,
    val referenceText: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class UserSettings(
    val defaultLanguage: LanguageMode = LanguageMode.ARABIC_ENGLISH,
    val defaultDurationSeconds: Int = 15,
    val defaultResolution: ExportResolution = ExportResolution.HD_720P,
    val defaultFps: Int = 30,
    val defaultWatermarkEnabled: Boolean = true,
    val defaultWatermarkText: String = "NoorVideo",
    val lowRamMode: Boolean = false,
    val defaultAmbientSound: AmbientSound = AmbientSound.RAIN
)

sealed interface ExportState {
    data object Idle : ExportState
    data class Exporting(val progress: Float, val statusMessage: String) : ExportState
    data class Success(val savedVideo: SavedVideo) : ExportState
    data class Error(val message: String) : ExportState
}
