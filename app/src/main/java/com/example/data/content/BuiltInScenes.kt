package com.example.data.content

import com.example.R
import com.example.data.model.AmbientSound
import com.example.data.model.BackgroundCategory
import com.example.data.model.BackgroundScene
import com.example.data.model.ProceduralSceneType
import com.example.data.model.SceneMood

object BuiltInScenes {

    val allScenes: List<BackgroundScene> = listOf(
        BackgroundScene(
            id = "bg_makkah_twilight",
            title = "Grand Masjid Twilight",
            category = BackgroundCategory.MAKKAH_MADINAH,
            drawableRes = R.drawable.img_scene_makkah_1798256726583,
            defaultMood = SceneMood.SPIRITUAL,
            accentColorHex = 0xFF102A3BL,
            suggestedSound = AmbientSound.WIND,
            licenseNote = "Original generated Islamic sanctuary artwork"
        ),
        BackgroundScene(
            id = "bg_madinah_dome",
            title = "Emerald Dome Courtyard",
            category = BackgroundCategory.MAKKAH_MADINAH,
            drawableRes = R.drawable.img_scene_madinah_1798256728689,
            defaultMood = SceneMood.MERCY,
            accentColorHex = 0xFF0A3226L,
            suggestedSound = AmbientSound.BIRDS,
            licenseNote = "Original generated Islamic courtyard artwork"
        ),
        BackgroundScene(
            id = "bg_waterfall_mist",
            title = "Misty Forest Waterfall",
            category = BackgroundCategory.WATERFALL,
            drawableRes = R.drawable.img_scene_waterfall_1798256726557,
            defaultMood = SceneMood.NATURE,
            accentColorHex = 0xFF0D2F23L,
            suggestedSound = AmbientSound.RAIN,
            licenseNote = "Original generated cinematic nature scene"
        ),
        BackgroundScene(
            id = "bg_ocean_sunset",
            title = "Golden Ocean Sunset",
            category = BackgroundCategory.OCEAN_SUNSET,
            drawableRes = R.drawable.img_scene_sunset_1798256727753,
            defaultMood = SceneMood.HOPE,
            accentColorHex = 0xFF2E2216L,
            suggestedSound = AmbientSound.OCEAN,
            licenseNote = "Original generated seascape sunset scene"
        ),
        BackgroundScene(
            id = "bg_rain_clouds",
            title = "Midnight Rain & Clouds",
            category = BackgroundCategory.RAIN_CLOUDS,
            proceduralType = ProceduralSceneType.RAIN_CLOUDS,
            defaultMood = SceneMood.PATIENCE,
            accentColorHex = 0xFF0D2224L,
            suggestedSound = AmbientSound.RAIN,
            licenseNote = "Procedural animated cinematic scene"
        ),
        BackgroundScene(
            id = "bg_mountains_dawn",
            title = "Emerald Mountains Dawn",
            category = BackgroundCategory.MOUNTAINS_FOREST,
            proceduralType = ProceduralSceneType.MOUNTAINS_DAWN,
            defaultMood = SceneMood.HOPE,
            accentColorHex = 0xFF103025L,
            suggestedSound = AmbientSound.WIND,
            licenseNote = "Procedural animated cinematic scene"
        ),
        BackgroundScene(
            id = "bg_birds_dusk",
            title = "Birds Over Horizon",
            category = BackgroundCategory.BIRDS_NATURE,
            proceduralType = ProceduralSceneType.BIRDS_DUSK,
            defaultMood = SceneMood.GRATITUDE,
            accentColorHex = 0xFF2A2618L,
            suggestedSound = AmbientSound.BIRDS,
            licenseNote = "Procedural animated cinematic scene"
        ),
        BackgroundScene(
            id = "bg_night_lanterns",
            title = "Lanterns & Starry Sky",
            category = BackgroundCategory.MASJID,
            proceduralType = ProceduralSceneType.NIGHT_LANTERNS,
            defaultMood = SceneMood.NIGHT,
            accentColorHex = 0xFF071D17L,
            suggestedSound = AmbientSound.WIND,
            licenseNote = "Procedural animated Islamic night scene"
        ),
        BackgroundScene(
            id = "bg_emerald_stream",
            title = "Tranquil River Reflections",
            category = BackgroundCategory.WATERFALL,
            proceduralType = ProceduralSceneType.EMERALD_STREAM,
            defaultMood = SceneMood.SPIRITUAL,
            accentColorHex = 0xFF082B24L,
            suggestedSound = AmbientSound.OCEAN,
            licenseNote = "Procedural animated water scene"
        )
    )

    fun findById(id: String, imported: List<BackgroundScene> = emptyList()): BackgroundScene? =
        imported.find { it.id == id } ?: allScenes.find { it.id == id } ?: allScenes.firstOrNull()

    fun matchForMood(mood: SceneMood): BackgroundScene {
        val candidates = allScenes.filter { it.defaultMood == mood }
        return if (candidates.isNotEmpty()) candidates.random() else allScenes.random()
    }
}
