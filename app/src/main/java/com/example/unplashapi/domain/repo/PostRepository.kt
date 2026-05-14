package com.example.unplashapi.domain.repo

import androidx.paging.PagingData
import com.example.unplashapi.domain.models.Post
import com.example.unplashapi.domain.models.SimplePhoto
import com.example.unplashapi.domain.models.UserDetail
import kotlinx.coroutines.flow.Flow

interface PostRepository {

    fun getCachedPosts(): Flow<List<Post>>

    fun getPostsPaged(): Flow<PagingData<Post>>
    suspend fun getPosts(page: Int): List<Post>

    suspend fun getUser(id: String): UserDetail

    suspend fun getUsersPhoto(userName: String, page: Int = 1): List<SimplePhoto>

    suspend fun triggerPost(id: String)

    suspend fun searchPhoto(query: String , page : Int): List<SimplePhoto>

}