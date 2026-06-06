package com.example.unplashapi.data.network.repo


import com.example.unplashapi.data.mapper.toFirebaseDto
import com.example.unplashapi.data.mapper.toModel
import com.example.unplashapi.data.network.model.FirebasePostDto
import com.example.unplashapi.domain.models.Post
import com.example.unplashapi.domain.repo.FavouritePostRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestoreSettings
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

class FirebaseFavouritePostRepositoryImpl @Inject constructor() : FavouritePostRepository {

    private val firestore = FirebaseFirestore.getInstance().apply {
        firestoreSettings = firestoreSettings {
            isPersistenceEnabled = true
        }
    }

    private fun getFavouriteCollectionRef(userId: String) = firestore
        .collection("users")
        .document(userId)
        .collection("favourite_posts")

    override fun getFavouritePosts(userId: String): Flow<List<Post>> =
        callbackFlow {

            val listener =
                getFavouriteCollectionRef(userId).addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val posts =
                            snapshot.toObjects(FirebasePostDto::class.java).map { dto ->

                                dto.toModel()
                            }
                        trySend(posts)
                    }
                }
            awaitClose { listener.remove() }
        }

    override suspend fun addFavouritePost(userId: String, post: Post): Long {
        return try {
            val dto = post.toFirebaseDto()
            getFavouriteCollectionRef(userId).document(post.id).set(dto).await()
            1L
        } catch (e: Exception) {
            e.printStackTrace()
            0L
        }
    }

    override suspend fun deleteFavouritePost(userId: String, id: String) {
        try {
            getFavouriteCollectionRef(userId).document(id).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}