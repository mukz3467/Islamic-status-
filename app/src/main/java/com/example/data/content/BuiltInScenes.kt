package com.example.data.content

import com.example.R
import com.example.data.model.AmbientSound
import com.example.data.model.BackgroundCategory
import com.example.data.model.BackgroundScene
import com.example.data.model.ProceduralSceneType
import com.example.data.model.SceneMood

/**
 * Built-in royalty-free background media library featuring:
 *  - 4 REAL playable 9:16 H.264 MP4 looping video clips bundled in res/raw/
 *  - 5 generated real-time motion atmospheres clearly marked as Generated Motion
 */
object BuiltInScenes {

    val allScenes: List<BackgroundScene> = listOf(
        // === REAL BUNDLED H.264 MP4 VIDEOS ===
        BackgroundScene(
            id = "bg_makkah_twilight",
            title = "Grand Masjid Twilight",
            category = BackgroundCategory.MAKKAH,
            drawableRes = R.drawable.img_scene_makkah_1798256726583,
            rawVideoRes = R.raw.vid_makkah_twilight,
            isRealVideo = true,
            durationMs = 6_000L,
            width = 540,
            height = 960,
            defaultMood = SceneMood.SPIRITUAL,
            suggestedSound = AmbientSound.NONE,
            licenseNote = "Bundled royalty-free H.264 MP4 loop"
        ),
        BackgroundScene(
            id = "bg_madinah_dome",
            title = "Emerald Dome Courtyard",
            category = BackgroundCategory.MADINAH,
            drawableRes = R.drawable.img_scene_madinah_1798256728689,
            rawVideoRes = R.raw.vid_madinah_courtyard,
            isRealVideo = true,
            durationMs = 6_000L,
            width = 540,
            height = 960,
            defaultMood = SceneMood.MERCY,
            suggestedSound = AmbientSound.NONE,
            licenseNote = "Bundled royalty-free H.264 MP4 loop"
        ),
        BackgroundScene(
            id = "bg_waterfall_mist",
            title = "Forest Waterfall",
            category = BackgroundCategory.WATERFALLS,
            drawableRes = R.drawable.img_scene_waterfall_1798256726557,
            rawVideoRes = R.raw.vid_forest_waterfall,
            isRealVideo = true,
            durationMs = 6_000L,
            width = 540,
            height = 960,
            defaultMood = SceneMood.NATURE,
            suggestedSound = AmbientSound.RAIN,
            licenseNote = "Bundled royalty-free H.264 MP4 loop"
        ),
        BackgroundScene(
            id = "bg_ocean_sunset",
            title = "Ocean Sunset Horizon",
            category = BackgroundCategory.SUNSET,
            drawableRes = R.drawable.img_scene_sunset_1798256727753,
            rawVideoRes = R.raw.vid_ocean_sunset,
            isRealVideo = true,
            durationMs = 6_000L,
            width = 540,
            height = 960,
            defaultMood = SceneMood.HOPE,
            suggestedSound = AmbientSound.OCEAN,
            licenseNote = "Bundled royalty-free H.264 MP4 loop"
        ),

        // === GENERATED MOTION SCENES (REAL-TIME ANIMATED) ===
        BackgroundScene(
            id = "bg_rain_clouds",
            title = "Midnight Rain & Clouds",
            category = BackgroundCategory.RAIN,
            proceduralType = ProceduralSceneType.RAIN_CLOUDS,
            isRealVideo = false,
            durationMs = 60_000L,
            width = 720,
            height = 1280,
            defaultMood = SceneMood.PATIENCE,
            suggestedSound = AmbientSound.RAIN,
            licenseNote = "Generated real-time motion backdrop"
        ),
        BackgroundScene(
            id = "bg_mountains_dawn",
            title = "Mountains Dawn Glow",
            category = BackgroundCategory.MOUNTAINS,
            proceduralType = ProceduralSceneType.MOUNTAINS_DAWN,
            isRealVideo = false,
            durationMs = 60_000L,
            width = 720,
            height = 1280,
            defaultMood = SceneMood.HOPE,
            suggestedSound = AmbientSound.WIND,
            licenseNote = "Generated real-time motion backdrop"
        ),
        BackgroundScene(
            id = "bg_birds_dusk",
            title = "Dusk Horizon Birds",
            category = BackgroundCategory.NATURE,
            proceduralType = ProceduralSceneType.BIRDS_DUSK,
            isRealVideo = false,
            durationMs = 60_000L,
            width = 720,
            height = 1280,
            defaultMood = SceneMood.GRATITUDE,
            suggestedSound = AmbientSound.BIRDS,
            licenseNote = "Generated real-time motion backdrop"
        ),
        BackgroundScene(
            id = "bg_night_lanterns",
            title = "Night Sky & Lanterns",
            category = BackgroundCategory.NIGHT_SKY,
            proceduralType = ProceduralSceneType.NIGHT_LANTERNS,
            isRealVideo = false,
            durationMs = 60_000L,
            width = 720,
            height = 1280,
            defaultMood = SceneMood.NIGHT,
            suggestedSound = AmbientSound.NONE,
            licenseNote = "Generated real-time motion backdrop"
        ),
        BackgroundScene(
            id = "bg_emerald_stream",
            title = "Emerald River Flow",
            category = BackgroundCategory.OCEAN,
            proceduralType = ProceduralSceneType.EMERALD_STREAM,
            isRealVideo = false,
            durationMs = 60_000L,
            width = 720,
            height = 1280,
            defaultMood = SceneMood.SPIRITUAL,
            suggestedSound = AmbientSound.OCEAN,
            licenseNote = "Generated real-time motion backdrop"
        )
    )

    fun findById(id: String, imported: List<BackgroundScene> = emptyList()): BackgroundScene? =
        imported.find { it.id == id } ?: allScenes.find { it.id == id } ?: allScenes.firstOrNull()

    fun matchForMood(mood: SceneMood, category: BackgroundCategory? = null): BackgroundScene {
        val pool = if (category != null && category != BackgroundCategory.ALL) {
            allScenes.filter { it.category == category }.ifEmpty { allScenes }
        } else {
            allScenes
        }
        val realVideos = pool.filter { it.isRealVideo && it.defaultMood == mood }
        if (realVideos.isNotEmpty()) return realVideos.random()
        val exact = pool.filter { it.defaultMood == mood }
        return if (exact.isNotEmpty()) exact.random() else pool.first()
    }
}
