package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NoorDao {

    // ==================== ISLAMIC CONTENT (URDU ONLY) ====================
    @Query("SELECT * FROM islamic_content ORDER BY category, surahNumber, id")
    fun observeIslamicContent(): Flow<List<IslamicContentEntity>>

    @Query("SELECT * FROM islamic_content WHERE category = :category ORDER BY surahNumber, id")
    fun observeContentByCategory(category: String): Flow<List<IslamicContentEntity>>

    @Query("SELECT COUNT(*) FROM islamic_content")
    suspend fun countIslamicContent(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllIslamicContent(items: List<IslamicContentEntity>)

    // ==================== PROJECTS ====================
    @Query("SELECT * FROM video_projects ORDER BY updatedAt DESC")
    fun observeProjects(): Flow<List<VideoProjectEntity>>

    @Query("SELECT * FROM video_projects WHERE id = :id LIMIT 1")
    suspend fun getProjectById(id: Long): VideoProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(entity: VideoProjectEntity): Long

    @Query("UPDATE video_projects SET title = :title, updatedAt = :updatedAt WHERE id = :id")
    suspend fun renameProject(id: Long, title: String, updatedAt: Long)

    @Query("DELETE FROM video_projects WHERE id = :id")
    suspend fun deleteProjectById(id: Long)

    // ==================== SAVED VIDEOS ====================
    @Query("SELECT * FROM saved_videos ORDER BY createdAt DESC")
    fun observeSavedVideos(): Flow<List<SavedVideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedVideo(entity: SavedVideoEntity): Long

    @Query("DELETE FROM saved_videos WHERE id = :id")
    suspend fun deleteSavedVideoById(id: Long)

    // ==================== IMPORTED MEDIA ====================
    @Query("SELECT * FROM imported_backgrounds ORDER BY createdAt DESC")
    fun observeImportedBackgrounds(): Flow<List<ImportedBackgroundEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImportedBackground(entity: ImportedBackgroundEntity)

    @Query("DELETE FROM imported_backgrounds WHERE id = :id")
    suspend fun deleteImportedBackgroundById(id: String)

    @Query("SELECT * FROM imported_audio ORDER BY createdAt DESC")
    fun observeImportedAudio(): Flow<List<ImportedAudioEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImportedAudio(entity: ImportedAudioEntity)

    @Query("DELETE FROM imported_audio WHERE id = :id")
    suspend fun deleteImportedAudioById(id: String)

    // ==================== FAVORITES ====================
    @Query("SELECT contentId FROM favorite_content")
    fun observeFavoriteIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entity: FavoriteContentEntity)

    @Query("DELETE FROM favorite_content WHERE contentId = :contentId")
    suspend fun removeFavorite(contentId: String)

    @Query("SELECT mediaId FROM favorite_media")
    fun observeFavoriteMediaIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteMedia(entity: FavoriteMediaEntity)

    @Query("DELETE FROM favorite_media WHERE mediaId = :mediaId")
    suspend fun removeFavoriteMedia(mediaId: String)
}
