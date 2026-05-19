package com.example.unplashapi.data.network.model

data class FirebasePostDto(
    val id: String = "",
    val authorName: String = "",
    val authorUserName: String = "",
    val authorAvatar: String = "",
    val imageUrl: String = "",
    val location: String? = null
)