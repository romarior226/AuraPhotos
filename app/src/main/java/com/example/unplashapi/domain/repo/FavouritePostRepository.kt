package com.example.unplashapi.domain.repo

import com.example.unplashapi.domain.models.Post
import kotlinx.coroutines.flow.Flow

interface FavouritePostRepository {
    fun getFavouritePosts(userId: String): Flow<List<Post>>

    suspend fun addFavouritePost(userId: String , post: Post ): Long

    suspend fun deleteFavouritePost(userId: String , id: String)


}