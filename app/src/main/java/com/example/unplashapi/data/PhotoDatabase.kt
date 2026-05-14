package com.example.unplashapi.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.unplashapi.data.dao.PhotoDao
import com.example.unplashapi.data.models.FavPhotoDbModel
import com.example.unplashapi.data.models.PostCacheEntity

@Database(entities = [FavPhotoDbModel::class , PostCacheEntity::class], version = 2)
abstract class PhotoDatabase : RoomDatabase() {
    abstract fun photoDao(): PhotoDao
}