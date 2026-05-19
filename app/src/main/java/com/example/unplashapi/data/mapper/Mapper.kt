package com.example.unplashapi.data.mapper

import com.example.unplashapi.data.models.FavPhotoDbModel
import com.example.unplashapi.data.models.PostCacheEntity
import com.example.unplashapi.data.network.model.DetailPhotoDTO
import com.example.unplashapi.data.network.model.DetailPhotoStatisticDTO
import com.example.unplashapi.data.network.model.FirebasePostDto
import com.example.unplashapi.data.network.model.PostDTO
import com.example.unplashapi.data.network.model.SimplePhotoDTO
import com.example.unplashapi.data.network.model.TokenDTO
import com.example.unplashapi.data.network.model.UserDetailDTO
import com.example.unplashapi.domain.models.DailyValue
import com.example.unplashapi.domain.models.DetailPhoto
import com.example.unplashapi.domain.models.PhotoStatistics
import com.example.unplashapi.domain.models.Post
import com.example.unplashapi.domain.models.SimplePhoto
import com.example.unplashapi.domain.models.Token
import com.example.unplashapi.domain.models.UserDetail


fun PostDTO.toModel(): Post {
    return Post(
        id = this.id,
        authorName = this.user.name,
        authorUserName = this.user.username,
        authorAvatar = this.user.profileImage.medium,
        imageUrl = this.urls.regularUrl,
        location = this.user.location,
    )
}

fun DetailPhotoStatisticDTO.toModel(): PhotoStatistics {
    return PhotoStatistics(
        id = this.id,
        downloads = this.downloads.total,
        views = this.views.total,
        changeViews = this.views.historical.change,
        changeDownloads = this.downloads.historical.change,
        valuesViews = this.views.historical.values.map {
            DailyValue(it.date, it.value)
        },
        valuesDownloads = this.downloads.historical.values.map {
            DailyValue(it.date, it.value)
        }
    )
}

fun FavPhotoDbModel.toModel(): Post {
    return Post(
        id = this.id,
        authorName = this.authorName,
        authorUserName = this.authorUserName,
        authorAvatar = this.authorAvatar,
        imageUrl = this.imageUrl,
        location = this.location,
        isFavourite = this.isFavourite
    )
}

fun Post.toDbModel(): FavPhotoDbModel {
    return FavPhotoDbModel(
        id = this.id,
        authorName = this.authorName,
        authorUserName = this.authorUserName,
        authorAvatar = this.authorAvatar,
        imageUrl = this.imageUrl,
        location = this.location,
        isFavourite = this.isFavourite
    )
}

fun FirebasePostDto.toModel(): Post {
    return Post(
        id = id,
        authorName = authorName,
        authorUserName = authorUserName,
        authorAvatar = authorAvatar,
        imageUrl = imageUrl,
        location = location,
        isFavourite = true
    )
}

fun Post.toFirebaseDto(): FirebasePostDto {
    return FirebasePostDto(
        id = id,
        authorName = authorName,
        authorUserName = authorUserName,
        authorAvatar = authorAvatar,
        imageUrl = imageUrl,
        location = location
    )
}
fun Post.toCached(): PostCacheEntity {
    return PostCacheEntity(
        id = id,
        authorName = authorName,
        authorUserName = authorUserName,
        authorAvatar = authorAvatar,
        imageUrl = imageUrl,
        location = location
    )
}

fun PostCacheEntity.toModel(): Post {
    return Post(
        id = id,
        authorName = authorName,
        authorUserName = authorUserName,
        authorAvatar = authorAvatar,
        imageUrl = imageUrl,
        location = location
    )
}

fun DetailPhotoDTO.toModel(): DetailPhoto {
    return DetailPhoto(
        id = this.id,
        createdAt = this.createdAt,
        downloads = this.downloads,
        urls = this.urls.regularUrl,
        location = listOfNotNull(this.location?.city, this.location?.country).joinToString(", "),
        authorName = this.user.name,
        authorUserName = this.user.username,
        authorAvatar = this.user.profileImage.medium,
        tags = this.tags.map { it.title },
        link = this.links.html,
    )
}

fun SimplePhotoDTO.toModel(): SimplePhoto {
    return SimplePhoto(
        id = this.id,
        urls = this.urls.regularUrl
    )
}

fun TokenDTO.toModel(): Token {
    return Token(
        accessToken = this.accessToken,
        username = this.username
    )
}

fun UserDetailDTO.toModel(): UserDetail {
    return UserDetail(
        id = this.id,
        username = this.username,
        profileImage = this.profileImage.large,
        name = this.name,
        bio = this.bio,
        totalCollections = this.totalCollections,
        location = this.location,
        totalPhotos = this.totalPhotos,
        firstName = this.firstName,
        lastName = this.lastName,
        email = this.email,
        instagramUsername = this.instagramUsername,
    )
}