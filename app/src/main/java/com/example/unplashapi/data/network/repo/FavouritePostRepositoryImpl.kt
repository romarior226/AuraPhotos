package com.example.unplashapi.data.network.repo

import com.example.unplashapi.data.dao.PhotoDao
import com.example.unplashapi.data.mapper.toDbModel
import com.example.unplashapi.data.mapper.toModel
import com.example.unplashapi.domain.models.Post
import com.example.unplashapi.domain.repo.FavouritePostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FavouritePostRepositoryImpl @Inject constructor(val photoDao: PhotoDao) :
    FavouritePostRepository {


    override fun getFavouritePosts(userId: String): Flow<List<Post>> {
        return photoDao.getAllFavPhotos().map { it ->
            it.map { photoDbModel ->
                photoDbModel.toModel()
            }
        }
    }

    override suspend fun addFavouritePost(
        userId: String,
        post: Post
    ): Long {
        return photoDao.insertFavPhoto(post.toDbModel())
    }

    override suspend fun deleteFavouritePost(userId: String, id: String) {
        photoDao.deleteFavPhoto(id)
    }
}