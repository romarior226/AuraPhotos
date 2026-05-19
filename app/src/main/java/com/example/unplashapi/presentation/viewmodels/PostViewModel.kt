package com.example.unplashapi.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.unplashapi.domain.models.Post
import com.example.unplashapi.domain.models.SimplePhoto
import com.example.unplashapi.domain.models.UserDetail
import com.example.unplashapi.domain.usecases.AddFavouriteUseCase
import com.example.unplashapi.domain.usecases.DeleteFavouriteUseCase
import com.example.unplashapi.domain.usecases.GetCachedPostUseCase
import com.example.unplashapi.domain.usecases.GetListFavouritePostUseCase
import com.example.unplashapi.domain.usecases.GetListPostUseCase
import com.example.unplashapi.domain.usecases.GetLoggedUserUseCase
import com.example.unplashapi.domain.usecases.GetUserUseCase
import com.example.unplashapi.domain.usecases.GetUsersPhotoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class PostViewModel @Inject constructor(
    val getListPostsUseCase: GetListPostUseCase,
    val getListFavouritePostUseCase: GetListFavouritePostUseCase,
    val addFavouriteUseCase: AddFavouriteUseCase,
    val deleteFavouriteUseCase: DeleteFavouriteUseCase,
    val getUserUseCase: GetUserUseCase,
    val getUsersPhotoUseCase: GetUsersPhotoUseCase,
    val getCachedPostUseCase: GetCachedPostUseCase,
    val getLoggedUserUseCase: GetLoggedUserUseCase
) : ViewModel() {

    val myUserId = MutableStateFlow("")
    private val _favouriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favouriteIds: StateFlow<Set<String>> = _favouriteIds

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    private val _currentUser = MutableStateFlow<UserDetail?>(null)
    val currentUser: StateFlow<UserDetail?> = _currentUser

    private val _usersPhotos = MutableStateFlow<List<SimplePhoto>>(emptyList())
    val usersPhotos: StateFlow<List<SimplePhoto>> = _usersPhotos


    private val _remotePosts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = combine(_remotePosts, favouriteIds) { remote, favouriteIds ->
        remote.map {
            it.copy(isFavourite = it.id in favouriteIds)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    val cachedPosts = getCachedPostUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val pagedPosts: Flow<PagingData<Post>> =
        getListPostsUseCase.getPaged()
            .cachedIn(viewModelScope)

    init {
        loadPosts(1)
        loadMyUser()
    }
    fun loadMyUser(){
        viewModelScope.launch {
            try {
                val userId = getLoggedUserUseCase().id
                myUserId.value = userId
                viewModelScope.launch {
                    getListFavouritePostUseCase(userId = userId).collect { list ->
                        _favouriteIds.value = list.map { it.id }.toSet()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    fun loadUser(id: String) {
        viewModelScope.launch {
            try {
                _currentUser.value = null
                _usersPhotos.value = emptyList()
                val user = getUserUseCase(id)
                _currentUser.value = user
                loadUsersPhoto(user.username)
            } catch (e: Exception) {
                _error.value = "Помилка юзера"
            }

        }
    }

    fun loadNextPage(userName: String, page: Int) {
        viewModelScope.launch {
            try {
                _usersPhotos.value += getUsersPhotoUseCase(userName, page)
            } catch (e: Exception) {
                _error.value = "Помилка в loadNextPage"
            }

        }

    }

    fun loadUsersPhoto(userName: String) {
        viewModelScope.launch {
            try {
                _usersPhotos.value = getUsersPhotoUseCase(userName)
            } catch (e: Exception) {
                throw RuntimeException(e.message)
            }

        }

    }

    fun toggleFavourite(post: Post) {
        viewModelScope.launch {
            val currentUserId = myUserId.value
            if (currentUserId.isEmpty()) return@launch
            val isCurrentlyFavourite = favouriteIds.value.contains(post.id)
            if (isCurrentlyFavourite) {
                deleteFavouriteUseCase(myUserId.value,post.id )
            } else {
                addFavouriteUseCase(myUserId.value, post.copy(isFavourite = true))
            }
        }
    }

    fun loadPosts(page: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _remotePosts.value = getListPostsUseCase(page)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
}