package com.example.unplashapi.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.unplashapi.data.models.FavPhotoDbModel
import com.example.unplashapi.data.models.PostCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {

    @Query("SELECT * FROM favoritePhotos")
    fun getAllFavPhotos(): Flow<List<FavPhotoDbModel>>

    @Query("SELECT * FROM postCache")
    fun getAllPhotos(): Flow<List<PostCacheEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavPhoto(ingredient: FavPhotoDbModel): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedPosts(posts: List<PostCacheEntity>)

    @Query("DELETE FROM postCache")
    suspend fun clearCache()
    @Update
    suspend fun updatePhoto(ingredient: FavPhotoDbModel)

    @Query("DELETE FROM favoritePhotos WHERE id = :id")
    suspend fun deleteFavPhoto(id: String)

}