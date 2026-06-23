package com.example.news_kmp.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteArticleDao {
    @Query("SELECT * FROM favorite_articles ORDER BY publishedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteArticleEntity>>

    @Query("SELECT id FROM favorite_articles")
    fun observeFavoriteIds(): Flow<List<String>>

    @Query("SELECT * FROM favorite_articles WHERE id = :id LIMIT 1")
    suspend fun getFavorite(id: String): FavoriteArticleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(article: FavoriteArticleEntity)

    @Delete
    suspend fun delete(article: FavoriteArticleEntity)
}
