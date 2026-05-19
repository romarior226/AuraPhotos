package com.example.unplashapi.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.unplashapi.data.dao.PhotoDao
import com.example.unplashapi.data.mapper.toCached
import com.example.unplashapi.data.mapper.toModel
import com.example.unplashapi.data.network.remote.UnsplashApi
import com.example.unplashapi.domain.models.Post

class MyPagingSource(
    private val unsplashApi: UnsplashApi,
    private val photoDao: PhotoDao
) : PagingSource<Int, Post>() {


    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Post> {
        val page = params.key ?: 1
        return try {
            val posts = unsplashApi.getPosts(page = page, perPage = params.loadSize)
                .map { it.toModel() }
            // Кешуємо тільки першу сторінку
            if (page == 1) {
                photoDao.insertCachedPosts(posts.map { it.toCached() })
            }
            LoadResult.Page(
                data = posts,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (posts.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Post>): Int? {
        return state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }
    }
}