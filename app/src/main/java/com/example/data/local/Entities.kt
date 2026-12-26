package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.BackgroundCategory
import com.example.data.model.BackgroundScene
import com.example.data.model.ContentCategory
import com.example.data.model.ExportResolution
import com.example.data.model.ImportedAudioItem
import com.example.data.model.IslamicContentItem
import com.example.data.model.SavedVideo
import com.example.data.model.SceneMood
import com.example.data.model.TypographyPreset
import com.example.data.model.VideoProject

@Entity(
    tableName = "islamic_content",
    indices = [Index(value = ["category"]), Index(value = ["surahNumber"])]
)
data class IslamicContentEntity(
    @PrimaryKey val id: String,
    val category: String,
    val titleUrdu: String,
    val urduText: String,
    val surahOrCollectionUrdu: String,
    val itemNumber: String,
    val surahNumber: Int,
    val bookNameUrdu: String,
    val translationSource: String,
    val sourceReference: String,
    val sourceEdition: String,
    val verificationStatus: String,
    val mood: String
) {
    fun toDomain(): IslamicContentItem = IslamicContentItem(
        id = id,
        category = runCatching { ContentCategory.valueOf(category) }.getOrDefault(ContentCategory.QURAN),
        titleUrdu = titleUrdu,
        urduText = urduText,
        surahOrCollectionUrdu = surahOrCollectionUrdu,
        itemNumber = itemNumber,
        surahNumber = surahNumber,
        bookNameUrdu = bookNameUrdu,
        translationSource = translationSource,
        sourceReference = sourceReference,
        sourceEdition = sourceEdition,
        verificationStatus = verificationStatus,
        mood = runCatching { SceneMood.valueOf(mood) }.getOrDefault(SceneMood.SPIRITUAL)
    )

    companion object {
        fun fromDomain(item: IslamicContentItem): IslamicContentEntity = IslamicContentEntity(
            id = item.id,
            category = item.category.name,
            titleUrdu = item.titleUrdu,
            urduText = item.urduText,
            surahOrCollectionUrdu = item.surahOrCollectionUrdu,
            itemNumber = item.itemNumber,
            surahNumber = item.surahNumber,
            bookNameUrdu = item.bookNameUrdu,
            translationSource = item.translationSource,
            sourceReference = item.sourceReference,
            sourceEdition = item.sourceEdition,
            verificationStatus = item.verificationStatus,
            mood = item.mood.name
        )
    }
}

@Entity(tableName = "video_projects")
data class VideoProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val contentId: String,
    val backgroundId: String,
    val backgroundVideoUri: String?,
    val urduText: String,
    val referenceText: String,
    val durationSeconds: Int,
    val typographyPreset: String,
    val overlayDarkness: Float,
    val videoClipsJson: String,
    val textLayersJson: String,
    val audioConfigJson: String,
    val showWatermark: Boolean,
    val watermarkText: String,
    val watermarkPositionY: Float,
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
        urduText = urduText,
        referenceText = referenceText,
        durationSeconds = durationSeconds,
        typographyPreset = runCatching { TypographyPreset.valueOf(typographyPreset) }.getOrDefault(TypographyPreset.ELEGANT_QURAN),
        overlayDarkness = overlayDarkness,
        videoClips = ProjectJsonSerializer.decodeVideoClips(videoClipsJson),
        textLayers = ProjectJsonSerializer.decodeTextLayers(textLayersJson),
        audioConfig = ProjectJsonSerializer.decodeAudioConfig(audioConfigJson),
        showWatermark = showWatermark,
        watermarkText = watermarkText,
        watermarkPositionY = watermarkPositionY,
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
            urduText = project.urduText,
            referenceText = project.referenceText,
            durationSeconds = project.durationSeconds,
            typographyPreset = project.typographyPreset.name,
            overlayDarkness = project.overlayDarkness,
            videoClipsJson = ProjectJsonSerializer.encodeVideoClips(project.videoClips),
            textLayersJson = ProjectJsonSerializer.encodeTextLayers(project.textLayers),
            audioConfigJson = ProjectJsonSerializer.encodeAudioConfig(project.audioConfig),
            showWatermark = project.showWatermark,
            watermarkText = project.watermarkText,
            watermarkPositionY = project.watermarkPositionY,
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
    val fps: Int = 30,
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
        fps = fps,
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
            fps = video.fps,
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
    val thumbnailPath: String? = null,
    val width: Int = 0,
    val height: Int = 0,
    val durationMs: Long,
    val createdAt: Long
) {
    fun toDomain(): BackgroundScene = BackgroundScene(
        id = id,
        title = title,
        category = BackgroundCategory.IMPORTED,
        videoUri = videoUri,
        thumbnailPath = thumbnailPath,
        isImported = true,
        isRealVideo = true,
        width = width,
        height = height,
        durationMs = durationMs,
        licenseNote = "Imported from your device"
    )
}

@Entity(tableName = "imported_audio")
data class ImportedAudioEntity(
    @PrimaryKey val id: String,
    val title: String,
    val filePath: String,
    val durationMs: Long,
    val createdAt: Long
) {
    fun toDomain(): ImportedAudioItem = ImportedAudioItem(
        id = id,
        title = title,
        filePath = filePath,
        durationMs = durationMs,
        createdAt = createdAt
    )
}

@Entity(tableName = "favorite_content")
data class FavoriteContentEntity(
    @PrimaryKey val contentId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_media")
data class FavoriteMediaEntity(
    @PrimaryKey val mediaId: String,
    val addedAt: Long = System.currentTimeMillis()
)
