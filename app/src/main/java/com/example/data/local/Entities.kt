package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.AmbientSound
import com.example.data.model.AnimationStyle
import com.example.data.model.BackgroundCategory
import com.example.data.model.BackgroundScene
import com.example.data.model.ExportResolution
import com.example.data.model.FontChoice
import com.example.data.model.LanguageMode
import com.example.data.model.SavedVideo
import com.example.data.model.TextStylePreset
import com.example.data.model.VideoProject

@Entity(tableName = "video_projects")
data class VideoProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val contentId: String,
    val backgroundId: String,
    val backgroundVideoUri: String?,
    val arabicText: String,
    val urduText: String,
    val englishText: String,
    val referenceText: String,
    val languageMode: String,
    val durationSeconds: Int,
    val textStylePreset: String,
    val arabicFont: String,
    val translationFont: String,
    val animationStyle: String,
    val textColorArgb: Long,
    val accentColorArgb: Long,
    val shadowEnabled: Boolean,
    val shadowRadius: Float,
    val textScale: Float,
    val textPositionX: Float,
    val textPositionY: Float,
    val overlayDarkness: Float,
    val videoSpeed: Float,
    val trimStartMs: Long,
    val trimEndMs: Long,
    val ambientSound: String,
    val audioVolume: Float,
    val customAudioUri: String?,
    val customAudioName: String?,
    val showWatermark: Boolean,
    val watermarkText: String,
    val watermarkPositionY: Float,
    val showBismillah: Boolean,
    val resolution: String,
    val fps: Int,
    val updatedAt: Long
) {
    fun toDomain(): VideoProject = VideoProject(
        id = id,
        title = title,
        contentId = contentId,
        backgroundId = backgroundId,
        backgroundVideoUri = backgroundVideoUri,
        arabicText = arabicText,
        urduText = urduText,
        englishText = englishText,
        referenceText = referenceText,
        languageMode = runCatching { LanguageMode.valueOf(languageMode) }.getOrDefault(LanguageMode.ARABIC_ENGLISH),
        durationSeconds = durationSeconds,
        textStylePreset = runCatching { TextStylePreset.valueOf(textStylePreset) }.getOrDefault(TextStylePreset.CLASSIC_GOLD),
        arabicFont = runCatching { FontChoice.valueOf(arabicFont) }.getOrDefault(FontChoice.AMIRI),
        translationFont = runCatching { FontChoice.valueOf(translationFont) }.getOrDefault(FontChoice.JAKARTA),
        animationStyle = runCatching { AnimationStyle.valueOf(animationStyle) }.getOrDefault(AnimationStyle.FADE_IN),
        textColorArgb = textColorArgb,
        accentColorArgb = accentColorArgb,
        shadowEnabled = shadowEnabled,
        shadowRadius = shadowRadius,
        textScale = textScale,
        textPositionX = textPositionX,
        textPositionY = textPositionY,
        overlayDarkness = overlayDarkness,
        videoSpeed = videoSpeed,
        trimStartMs = trimStartMs,
        trimEndMs = trimEndMs,
        ambientSound = runCatching { AmbientSound.valueOf(ambientSound) }.getOrDefault(AmbientSound.RAIN),
        audioVolume = audioVolume,
        customAudioUri = customAudioUri,
        customAudioName = customAudioName,
        showWatermark = showWatermark,
        watermarkText = watermarkText,
        watermarkPositionY = watermarkPositionY,
        showBismillah = showBismillah,
        resolution = runCatching { ExportResolution.valueOf(resolution) }.getOrDefault(ExportResolution.HD_720P),
        fps = fps,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(project: VideoProject): VideoProjectEntity = VideoProjectEntity(
            id = project.id,
            title = project.title,
            contentId = project.contentId,
            backgroundId = project.backgroundId,
            backgroundVideoUri = project.backgroundVideoUri,
            arabicText = project.arabicText,
            urduText = project.urduText,
            englishText = project.englishText,
            referenceText = project.referenceText,
            languageMode = project.languageMode.name,
            durationSeconds = project.durationSeconds,
            textStylePreset = project.textStylePreset.name,
            arabicFont = project.arabicFont.name,
            translationFont = project.translationFont.name,
            animationStyle = project.animationStyle.name,
            textColorArgb = project.textColorArgb,
            accentColorArgb = project.accentColorArgb,
            shadowEnabled = project.shadowEnabled,
            shadowRadius = project.shadowRadius,
            textScale = project.textScale,
            textPositionX = project.textPositionX,
            textPositionY = project.textPositionY,
            overlayDarkness = project.overlayDarkness,
            videoSpeed = project.videoSpeed,
            trimStartMs = project.trimStartMs,
            trimEndMs = project.trimEndMs,
            ambientSound = project.ambientSound.name,
            audioVolume = project.audioVolume,
            customAudioUri = project.customAudioUri,
            customAudioName = project.customAudioName,
            showWatermark = project.showWatermark,
            watermarkText = project.watermarkText,
            watermarkPositionY = project.watermarkPositionY,
            showBismillah = project.showBismillah,
            resolution = project.resolution.name,
            fps = project.fps,
            updatedAt = System.currentTimeMillis()
        )
    }
}

@Entity(tableName = "saved_videos")
data class SavedVideoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String,
    val filePath: String,
    val galleryUri: String?,
    val durationSeconds: Int,
    val width: Int,
    val height: Int,
    val fileSizeBytes: Long,
    val backgroundId: String,
    val referenceText: String,
    val createdAt: Long
) {
    fun toDomain(): SavedVideo = SavedVideo(
        id = id,
        projectId = projectId,
        title = title,
        filePath = filePath,
        galleryUri = galleryUri,
        durationSeconds = durationSeconds,
        width = width,
        height = height,
        fileSizeBytes = fileSizeBytes,
        backgroundId = backgroundId,
        referenceText = referenceText,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(video: SavedVideo): SavedVideoEntity = SavedVideoEntity(
            id = video.id,
            projectId = video.projectId,
            title = video.title,
            filePath = video.filePath,
            galleryUri = video.galleryUri,
            durationSeconds = video.durationSeconds,
            width = video.width,
            height = video.height,
            fileSizeBytes = video.fileSizeBytes,
            backgroundId = video.backgroundId,
            referenceText = video.referenceText,
            createdAt = video.createdAt
        )
    }
}

@Entity(tableName = "imported_backgrounds")
data class ImportedBackgroundEntity(
    @PrimaryKey val id: String,
    val title: String,
    val videoUri: String,
    val durationMs: Long,
    val createdAt: Long
) {
    fun toDomain(): BackgroundScene = BackgroundScene(
        id = id,
        title = title,
        category = BackgroundCategory.IMPORTED,
        videoUri = videoUri,
        isImported = true,
        durationMs = durationMs,
        accentColorHex = 0xFF0C2A20L,
        suggestedSound = AmbientSound.NONE,
        licenseNote = "Imported from your device"
    )
}

@Entity(tableName = "favorite_content")
data class FavoriteContentEntity(
    @PrimaryKey val contentId: String,
    val addedAt: Long = System.currentTimeMillis()
)
