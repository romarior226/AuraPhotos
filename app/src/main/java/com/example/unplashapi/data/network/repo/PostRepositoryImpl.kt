package com.example.unplashapi.data.network.repo

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.unplashapi.data.MyPagingSource
import com.example.unplashapi.data.dao.PhotoDao
import com.example.unplashapi.data.mapper.toCached
import com.example.unplashapi.data.mapper.toModel
import com.example.unplashapi.data.network.remote.UnsplashApi
import com.example.unplashapi.domain.models.Post
import com.example.unplashapi.domain.models.SimplePhoto
import com.example.unplashapi.domain.models.UserDetail
import com.example.unplashapi.domain.repo.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(val unsplashApi: UnsplashApi, val photoDao: PhotoDao) :
    PostRepository {
    override fun getCachedPosts(): Flow<List<Post>> {
        return photoDao.getAllPhotos().map { list ->
            list.map {
                it.toModel()
            }
        }
    }

    override fun getPostsPaged(): Flow<PagingData<Post>> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { MyPagingSource(unsplashApi, photoDao) }
        ).flow
    }

    override suspend fun getPosts(page: Int): List<Post> {
        val posts = unsplashApi.getPosts(page).map { it.toModel() }
        photoDao.insertCachedPosts(posts.map { it.toCached() })
        return posts
    }

    override suspend fun getUser(username: String): UserDetail {
        return unsplashApi.getUser(username).toModel()
    }

    override suspend fun getUsersPhoto(userName: String, page: Int): List<SimplePhoto> {
        return unsplashApi.getUserPhotos(
            userName = userName,
            page = page
        ).map {
            it.toModel()
        }
    }

    override suspend fun triggerPost(id: String) {
        unsplashApi.triggerPost(id)
    }

    override suspend fun searchPhoto(query: String, page: Int): List<SimplePhoto> {
        return unsplashApi.searchPhotos(query, page = page).results.map {
            it.toModel()
        }
    }

}