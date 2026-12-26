package com.example.data.repository

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.content.AuthenticIslamicLibrary
import com.example.data.content.BuiltInScenes
import com.example.data.local.FavoriteContentEntity
import com.example.data.local.ImportedBackgroundEntity
import com.example.data.local.NoorDao
import com.example.data.local.SavedVideoEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.VideoProjectEntity
import com.example.data.model.BackgroundScene
import com.example.data.model.ContentCategory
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

    val allContent: List<IslamicContentItem> = AuthenticIslamicLibrary.allItems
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

    val favoriteIds: Flow<Set<String>> = dao.observeFavoriteIds().map { it.toSet() }

    val settings: Flow<UserSettings> = settingsStore.settingsFlow

    fun getContentByCategory(category: ContentCategory): List<IslamicContentItem> =
        AuthenticIslamicLibrary.byCategory(category)

    fun searchContent(query: String, category: ContentCategory? = null): List<IslamicContentItem> =
        AuthenticIslamicLibrary.search(query, category)

    suspend fun saveProject(project: VideoProject): Long =
        dao.upsertProject(VideoProjectEntity.fromDomain(project))

    suspend fun getProject(id: Long): VideoProject? =
        dao.getProjectById(id)?.toDomain()

    suspend fun deleteProject(id: Long) =
        dao.deleteProjectById(id)

    suspend fun saveExportedVideo(video: SavedVideo): Long =
        dao.insertSavedVideo(SavedVideoEntity.fromDomain(video))

    suspend fun deleteSavedVideo(video: SavedVideo) {
        withContext(Dispatchers.IO) {
            runCatching {
                val f = File(video.filePath)
                if (f.exists()) f.delete()
            }
        }
        dao.deleteSavedVideoById(video.id)
    }

    suspend fun toggleFavorite(contentId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) dao.removeFavorite(contentId)
        else dao.addFavorite(FavoriteContentEntity(contentId))
    }

    suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        settingsStore.updateSettings(transform)
    }

    /**
     * Copies a user-picked video safely into app-private cache/imports so it remains
     * accessible offline for previews and MediaMetadataRetriever/MediaCodec export
     * even after temporary URI permissions expire.
     */
    suspend fun importVideoFromUri(uri: Uri): Result<BackgroundScene> = withContext(Dispatchers.IO) {
        runCatching {
            val importsDir = File(context.filesDir, "imports").apply { mkdirs() }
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
                error("Selected video appears empty.")
            }

            val durationMs = extractDurationMs(destFile.absolutePath).coerceAtLeast(3_000L)
            val entity = ImportedBackgroundEntity(
                id = id,
                title = displayName.substringBeforeLast(".").take(40).ifBlank { "My Video" },
                videoUri = destFile.absolutePath,
                durationMs = durationMs,
                createdAt = System.currentTimeMillis()
            )
            dao.insertImportedBackground(entity)
            entity.toDomain()
        }
    }

    suspend fun deleteImportedBackground(scene: BackgroundScene) {
        withContext(Dispatchers.IO) {
            scene.videoUri?.let { path ->
                runCatching {
                    val f = File(path)
                    if (f.exists()) f.delete()
                }
            }
        }
        dao.deleteImportedBackgroundById(scene.id)
    }

    /**
     * Copies a user-picked audio file into app-private storage for reliable offline
     * mixing and playback.
     */
    suspend fun importAudioFromUri(uri: Uri): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        runCatching {
            val audioDir = File(context.filesDir, "audio").apply { mkdirs() }
            val displayName = queryDisplayName(uri) ?: "Custom Audio"
            val ext = displayName.substringAfterLast(".", "m4a").take(5)
            val destFile = File(audioDir, "aud_${UUID.randomUUID().toString().take(8)}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                }
            } ?: error("Unable to open selected audio file.")
            if (destFile.length() == 0L) {
                destFile.delete()
                error("Selected audio appears empty.")
            }
            destFile.absolutePath to displayName.take(40)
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

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull()
    }
}
