package com.example.unplashapi.presentation.screens

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import com.example.unplashapi.domain.models.Post
import com.example.unplashapi.navgition.Screen
import com.example.unplashapi.presentation.viewmodels.PostViewModel


@Composable
fun PhotoFeedScreen(
    viewModel: PostViewModel,
    onPostClickListener: (Post) -> Unit,
    onAvatarClickListener: (String) -> Unit,
) {
    val context = LocalContext.current
    val downloadManager = context.getSystemService(DownloadManager::class.java)

    val downloadPhoto = { url: String ->
        val request = DownloadManager.Request(url.toUri()).apply {
            setTitle("Завантаження зображення")
            setDescription("Збереження у галерею...")
            setMimeType("image/jpeg")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalPublicDir(
                Environment.DIRECTORY_PICTURES,
                "image_${System.currentTimeMillis()}.jpg"
            )
        }
        downloadManager.enqueue(request)
    }

    val lazyPosts = viewModel.pagedPosts.collectAsLazyPagingItems()
    val favouriteIds by viewModel.favouriteIds.collectAsState()

    Scaffold { paddingValues ->
        when {
            // Початкове завантаження
            lazyPosts.loadState.refresh is LoadState.Loading && lazyPosts.itemCount == 0 -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            // Помилка при першому завантаженні
            lazyPosts.loadState.refresh is LoadState.Error && lazyPosts.itemCount == 0 -> {
                val e = lazyPosts.loadState.refresh as LoadState.Error
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(e.error.message ?: "Помилка завантаження")
                }
            }

            else -> {
                LazyColumn(Modifier.padding(paddingValues)) {
                    items(
                        count = lazyPosts.itemCount,
                        key = lazyPosts.itemKey { it.id }
                    ) { index ->
                        val post = lazyPosts[index]?.copy(
                            isFavourite = lazyPosts[index]?.id in favouriteIds
                        )
                        if (post != null) {
                            PostItem(
                                currentPost = post,
                                changeFavourite = { viewModel.toggleFavourite(post) },
                                onPostClickListener,
                                onAvatarClickListener,
                                downloadPhoto
                            )
                        }
                    }
                    item {
                        if (lazyPosts.loadState.append is LoadState.Loading) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PostItem(
    currentPost: Post,
    changeFavourite: (Post) -> Unit,
    onPostClickListener: (Post) -> Unit,
    onAvatarClickListener: (String) -> Unit,
    onDownLoadClickListener: (String) -> Long
) {
    Box(
        Modifier
            .padding(vertical = 8.dp, horizontal = 15.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(5))

    ) {
        Column {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 15.dp, vertical = 10.dp)
                    .clickable(
                        interactionSource = null,
                        onClick = {
                            onAvatarClickListener(currentPost.authorUserName)
                        },
                        indication = null,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    currentPost.authorAvatar,
                    contentDescription = null,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(50))

                )
                Spacer(Modifier.width(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = currentPost.authorUserName,
                        modifier = Modifier.weight(1f),
                        fontSize = 12.sp
                    )
                    if (currentPost.location != null) {
                        Text(text = currentPost.location, fontSize = 12.sp)
                    }
                }

            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AsyncImage(
                    currentPost.imageUrl,
                    contentDescription = null,
                    placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .heightIn(max = 300.dp)
                        .clickable(
                            interactionSource = null,
                            onClick = {
                                onPostClickListener(currentPost)
                            },
                            indication = null,
                        ),
                    contentScale = ContentScale.FillWidth
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        Modifier
                            .size(30.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(),
                                onClick = {
                                    onDownLoadClickListener(currentPost.imageUrl)
                                }
                            )
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(20.dp))
                    Icon(
                        imageVector = if (!currentPost.isFavourite) Icons.Outlined.BookmarkBorder else Icons.Default.Bookmark,
                        contentDescription = null,
                        Modifier
                            .size(30.dp)
                            .clickable(
                                enabled = true,
                                interactionSource = null,
                                onClick = {
                                    changeFavourite(currentPost)
                                },
                                indication = ripple(),
                            )
                    )

                }
            }
        }
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Preview
@Composable
fun PhotoFeedPreview() {
    Scaffold(
        bottomBar = {
            BottomBar(
                currentRoute = Screen.PostsScreen.route,
                onItemClickListener = {

                },
                tryLoadUser = {

                },
                isUserNull = true,
                tryLoadPosts = {  }
            )
        }
    ) {
        Column {
            PostItem(
                currentPost = Post(
                    id = "sdfsfsdf",
                    authorName = "test author",
                    authorUserName = "test username",
                    authorAvatar = "afjhsdfk",
                    imageUrl = "",
                    location = "NDJFKHDFKDHFHFK"
                ),
                changeFavourite = {},
                {},
                {},
                onDownLoadClickListener = {
                    it.toLong()
                },
            )
            PostItem(
                currentPost = Post(
                    id = "sdfsfsdf",
                    authorName = "test author",
                    authorUserName = "test username",
                    authorAvatar = "afjhsdfk",
                    imageUrl = "",
                    location = "NDJFKHDFKDHFHFK"
                ),
                changeFavourite = {},
                {},
                {},
                onDownLoadClickListener = {
                    it.toLong()
                },
            )
        }

    }

}
