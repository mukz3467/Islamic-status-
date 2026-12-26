package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.content.AuthenticIslamicLibrary
import com.example.data.content.BuiltInScenes
import com.example.data.local.FavoriteContentEntity
import com.example.data.local.FavoriteMediaEntity
import com.example.data.local.ImportedAudioEntity
import com.example.data.local.ImportedBackgroundEntity
import com.example.data.local.IslamicContentEntity
import com.example.data.local.NoorDao
import com.example.data.local.SavedVideoEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.VideoProjectEntity
import com.example.data.model.BackgroundScene
import com.example.data.model.ContentCategory
import com.example.data.model.ImportedAudioItem
import com.example.data.model.IslamicContentItem
import com.example.data.model.SavedVideo
import com.example.data.model.UserSettings
import com.example.data.model.VideoProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class NoorRepository(
    private val context: Context,
    private val dao: NoorDao,
    private val settingsStore: SettingsDataStore
) {

    val islamicContent: Flow<List<IslamicContentItem>> = dao.observeIslamicContent().map { list ->
        if (list.isEmpty()) AuthenticIslamicLibrary.allItems
        else list.map { it.toDomain() }
    }

    val builtInScenes: List<BackgroundScene> = BuiltInScenes.allScenes

    val projects: Flow<List<VideoProject>> = dao.observeProjects().map { list ->
        list.map { it.toDomain() }
    }

    val savedVideos: Flow<List<SavedVideo>> = dao.observeSavedVideos().map { list ->
        list.map { it.toDomain() }
    }

    val importedBackgrounds: Flow<List<BackgroundScene>> = dao.observeImportedBackgrounds().map { list ->
        list.map { it.toDomain() }
    }

    val importedAudio: Flow<List<ImportedAudioItem>> = dao.observeImportedAudio().map { list ->
        list.map { it.toDomain() }
    }

    val favoriteIds: Flow<Set<String>> = dao.observeFavoriteIds().map { it.toSet() }
    val favoriteMediaIds: Flow<Set<String>> = dao.observeFavoriteMediaIds().map { it.toSet() }

    val settings: Flow<UserSettings> = settingsStore.settingsFlow

    /**
     * Seeds the structured Room `islamic_content` table with verified Urdu-only entries.
     * Uses primary-key replacement so duplicate records can never accumulate.
     */
    suspend fun ensureIslamicContentSeeded() = withContext(Dispatchers.IO) {
        val entities = AuthenticIslamicLibrary.allItems
            .distinctBy { it.id }
            .map { IslamicContentEntity.fromDomain(it) }
        dao.upsertAllIslamicContent(entities)
    }

    fun getContentByCategory(category: ContentCategory): List<IslamicContentItem> =
        AuthenticIslamicLibrary.byCategory(category)

    suspend fun saveProject(project: VideoProject): Long =
        dao.upsertProject(VideoProjectEntity.fromDomain(project))

    suspend fun renameProject(id: Long, newTitle: String) {
        dao.renameProject(id, newTitle.trim().ifEmpty { "بغیر عنوان پروجیکٹ" }, System.currentTimeMillis())
    }

    suspend fun duplicateProject(project: VideoProject): Long {
        val copy = project.copy(
            id = 0,
            title = "${project.title} (کاپی)",
            updatedAt = System.currentTimeMillis()
        )
        return dao.upsertProject(VideoProjectEntity.fromDomain(copy))
    }

    suspend fun deleteProject(id: Long) =
        dao.deleteProjectById(id)

    suspend fun saveExportedVideo(video: SavedVideo): Long =
        dao.insertSavedVideo(SavedVideoEntity.fromDomain(video))

    suspend fun deleteSavedVideo(video: SavedVideo) {
        withContext(Dispatchers.IO) {
            runCatching { File(video.filePath).takeIf { it.exists() }?.delete() }
        }
        dao.deleteSavedVideoById(video.id)
    }

    suspend fun toggleFavorite(contentId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) dao.removeFavorite(contentId)
        else dao.addFavorite(FavoriteContentEntity(contentId))
    }

    suspend fun toggleFavoriteMedia(mediaId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) dao.removeFavoriteMedia(mediaId)
        else dao.addFavoriteMedia(FavoriteMediaEntity(mediaId))
    }

    suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        settingsStore.updateSettings(transform)
    }

    suspend fun storageUsageBytes(): Long = withContext(Dispatchers.IO) {
        listOf("imports", "audio", "exports", "thumbs").sumOf { dirName ->
            val dir = File(context.filesDir, dirName)
            if (!dir.exists()) 0L else dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }
    }

    suspend fun clearThumbCache() = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "thumbs")
        if (dir.exists()) dir.listFiles()?.forEach { it.delete() }
    }

    suspend fun importVideoFromUri(uri: Uri): Result<BackgroundScene> = withContext(Dispatchers.IO) {
        runCatching {
            val importsDir = File(context.filesDir, "imports").apply { mkdirs() }
            val thumbsDir = File(context.filesDir, "thumbs").apply { mkdirs() }
            val displayName = queryDisplayName(uri) ?: "Imported Video"
            val id = "imp_${UUID.randomUUID().toString().take(8)}"
            val destFile = File(importsDir, "$id.mp4")

            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                }
            } ?: error("Unable to open selected video file.")

            if (destFile.length() == 0L) {
                destFile.delete()
                error("Selected video appears empty or unreadable.")
            }

            val meta = extractVideoMetadata(destFile.absolutePath, File(thumbsDir, "$id.jpg"))
            val entity = ImportedBackgroundEntity(
                id = id,
                title = displayName.substringBeforeLast(".").take(40).ifBlank { "My Video" },
                videoUri = destFile.absolutePath,
                thumbnailPath = meta.thumbnailPath,
                width = meta.width,
                height = meta.height,
                durationMs = meta.durationMs,
                createdAt = System.currentTimeMillis()
            )
            dao.insertImportedBackground(entity)
            entity.toDomain()
        }
    }

    suspend fun deleteImportedBackground(scene: BackgroundScene) {
        withContext(Dispatchers.IO) {
            scene.videoUri?.let { runCatching { File(it).takeIf { f -> f.exists() }?.delete() } }
            scene.thumbnailPath?.let { runCatching { File(it).takeIf { f -> f.exists() }?.delete() } }
        }
        dao.deleteImportedBackgroundById(scene.id)
    }

    suspend fun importAudioFromUri(uri: Uri): Result<ImportedAudioItem> = withContext(Dispatchers.IO) {
        runCatching {
            val audioDir = File(context.filesDir, "audio").apply { mkdirs() }
            val displayName = queryDisplayName(uri) ?: "Custom Audio"
            val ext = displayName.substringAfterLast(".", "m4a").lowercase().take(5)
            val id = "aud_${UUID.randomUUID().toString().take(8)}"
            val destFile = File(audioDir, "$id.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                }
            } ?: error("Unable to open selected audio file.")
            if (destFile.length() == 0L) {
                destFile.delete()
                error("Selected audio appears empty.")
            }
            val durationMs = extractDurationMs(destFile.absolutePath).coerceAtLeast(1_000L)
            val entity = ImportedAudioEntity(
                id = id,
                title = displayName.substringBeforeLast(".").take(40).ifBlank { "Audio Track" },
                filePath = destFile.absolutePath,
                durationMs = durationMs,
                createdAt = System.currentTimeMillis()
            )
            dao.insertImportedAudio(entity)
            entity.toDomain()
        }
    }

    suspend fun deleteImportedAudio(item: ImportedAudioItem) {
        withContext(Dispatchers.IO) {
            runCatching { File(item.filePath).takeIf { it.exists() }?.delete() }
        }
        dao.deleteImportedAudioById(item.id)
    }

    private data class VideoMeta(
        val durationMs: Long,
        val width: Int,
        val height: Int,
        val thumbnailPath: String?
    )

    private fun extractVideoMetadata(path: String, thumbFile: File): VideoMeta {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(path)
            val dur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 10_000L
            val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
            val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
            val rot = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
            val effW = if (rot == 90 || rot == 270) h else w
            val effH = if (rot == 90 || rot == 270) w else h

            val thumbSaved = runCatching {
                val frame = retriever.getFrameAtTime(minOf(500_000L, dur * 500L), MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: retriever.frameAtTime
                if (frame != null) {
                    val scaled = Bitmap.createScaledBitmap(
                        frame,
                        360,
                        ((360f * frame.height) / frame.width.coerceAtLeast(1)).toInt().coerceIn(200, 640),
                        true
                    )
                    thumbFile.outputStream().use { out ->
                        scaled.compress(Bitmap.CompressFormat.JPEG, 80, out)
                    }
                    if (scaled !== frame) scaled.recycle()
                    frame.recycle()
                    thumbFile.absolutePath
                } else null
            }.getOrNull()

            VideoMeta(dur.coerceAtLeast(1_500L), effW, effH, thumbSaved)
        } catch (_: Exception) {
            VideoMeta(10_000L, 0, 0, null)
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun extractDurationMs(path: String): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(path)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 15_000L
        } catch (_: Exception) {
            15_000L
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun queryDisplayName(uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    }.getOrNull()
}
