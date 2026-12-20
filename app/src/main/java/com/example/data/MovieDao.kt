package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movie_posts ORDER BY publishedMillis DESC")
    fun observeAllPosts(): Flow<List<MoviePost>>

    @Query("SELECT * FROM movie_posts WHERE isSaved = 1 ORDER BY publishedMillis DESC")
    fun observeSavedPosts(): Flow<List<MoviePost>>

    @Query("SELECT * FROM movie_posts WHERE isNewUnread = 1 ORDER BY publishedMillis DESC")
    fun observeUnreadAlerts(): Flow<List<MoviePost>>

    @Query("SELECT COUNT(*) FROM movie_posts WHERE isNewUnread = 1")
    fun observeUnreadCount(): Flow<Int>

    @Query("SELECT * FROM movie_posts WHERE id = :id LIMIT 1")
    fun observePostById(id: String): Flow<MoviePost?>

    @Query("SELECT * FROM movie_posts WHERE id = :id LIMIT 1")
    suspend fun getPostById(id: String): MoviePost?

    @Query("SELECT id FROM movie_posts")
    suspend fun getAllPostIds(): List<String>

    @Query("SELECT COUNT(*) FROM movie_posts")
    suspend fun getPostCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPosts(posts: List<MoviePost>)

    @Query("UPDATE movie_posts SET isSaved = :saved WHERE id = :id")
    suspend fun setSaved(id: String, saved: Boolean)

    @Query("UPDATE movie_posts SET isNewUnread = 0 WHERE id = :id")
    suspend fun markAlertRead(id: String)

    @Query("UPDATE movie_posts SET isNewUnread = 0 WHERE isNewUnread = 1")
    suspend fun markAllAlertsRead()
}
