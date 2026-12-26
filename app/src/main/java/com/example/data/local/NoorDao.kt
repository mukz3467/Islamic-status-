package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NoorDao {

    @Query("SELECT * FROM video_projects ORDER BY updatedAt DESC")
    fun observeProjects(): Flow<List<VideoProjectEntity>>

    @Query("SELECT * FROM video_projects WHERE id = :id LIMIT 1")
    suspend fun getProjectById(id: Long): VideoProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(entity: VideoProjectEntity): Long

    @Query("DELETE FROM video_projects WHERE id = :id")
    suspend fun deleteProjectById(id: Long)

    @Query("SELECT * FROM saved_videos ORDER BY createdAt DESC")
    fun observeSavedVideos(): Flow<List<SavedVideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedVideo(entity: SavedVideoEntity): Long

    @Query("DELETE FROM saved_videos WHERE id = :id")
    suspend fun deleteSavedVideoById(id: Long)

    @Query("SELECT * FROM imported_backgrounds ORDER BY createdAt DESC")
    fun observeImportedBackgrounds(): Flow<List<ImportedBackgroundEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImportedBackground(entity: ImportedBackgroundEntity)

    @Query("DELETE FROM imported_backgrounds WHERE id = :id")
    suspend fun deleteImportedBackgroundById(id: String)

    @Query("SELECT contentId FROM favorite_content")
    fun observeFavoriteIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entity: FavoriteContentEntity)

    @Query("DELETE FROM favorite_content WHERE contentId = :contentId")
    suspend fun removeFavorite(contentId: String)
}
