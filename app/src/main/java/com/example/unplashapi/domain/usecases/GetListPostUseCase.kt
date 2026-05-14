package com.example.unplashapi.domain.usecases

import androidx.paging.PagingData
import com.example.unplashapi.domain.models.Post
import com.example.unplashapi.domain.repo.PostRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetListPostUseCase @Inject constructor(private val repository: PostRepository) {
    suspend operator fun invoke(page: Int): List<Post> {
        return repository.getPosts(page)
    }

    fun getPaged(): Flow<PagingData<Post>> = repository.getPostsPaged()
}