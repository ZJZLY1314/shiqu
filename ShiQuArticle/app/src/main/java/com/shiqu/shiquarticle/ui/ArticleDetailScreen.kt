package com.shiqu.shiquarticle.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.shiqu.shiquarticle.viewmodel.ArticleViewModel
import kotlin.OptIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.platform.LocalContext
import android.os.Handler
import android.os.Looper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut

/**
 * 文章详情页面
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalAnimationApi::class)
@Composable
fun ArticleDetailScreen(viewModel: ArticleViewModel) {
    val currentPage by viewModel.currentPage
    val totalPages by viewModel.totalPages
    val isLoading by viewModel.isLoading
    val error by viewModel.error
    val currentWordIndex by viewModel.currentWordIndex
    val pageContents = viewModel.pageContents
    
    // 缓存当前页面数据
    val currentPageData by remember(currentPage) {
        derivedStateOf {
            pageContents[currentPage - 1]
        }
    }
    
    // ExoPlayer实现
    val context = LocalContext.current
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build()
    }
    
    // 生命周期管理
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }
    
    // 页面切换时重置播放器
    DisposableEffect(currentPage) {
        exoPlayer.pause()
        exoPlayer.seekTo(0)
        viewModel.currentWordIndex.value = 0
        
        // 加载当前页面的音频
        if (currentPageData.audioUrl.isNotEmpty()) {
            val mediaItem = MediaItem.fromUri(currentPageData.audioUrl)
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
        }
        
        onDispose {}
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部标题栏
        TopAppBar(
            title = {
                Text(
                    text = "后羿射日",
                    style = MaterialTheme.typography.titleMedium
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        )

        // 主要内容
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures {
                        _, dragAmount ->
                        when {
                            dragAmount < -40 -> viewModel.nextPage() // 向左滑动，调整阈值
                            dragAmount > 40 -> viewModel.previousPage() // 向右滑动，调整阈值
                        }
                    }
                }
        ) {
            when {
                isLoading -> {
                    // 加载中状态
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                error != null -> {
                    // 错误状态
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = error ?: "加载失败",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                else -> {
                    // 内容状态
                    androidx.compose.animation.AnimatedVisibility(
                        visible = true,
                        enter = androidx.compose.animation.fadeIn(initialAlpha = 0.3f),
                        exit = androidx.compose.animation.fadeOut(targetAlpha = 0.3f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Top
                        ) {
                            // 页码指示器
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$currentPage/$totalPages",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            // 图片展示
                            if (currentPageData.imageUrl.isNotEmpty()) {
                                Image(
                                    painter = rememberAsyncImagePainter(currentPageData.imageUrl),
                                    contentDescription = "文章图片",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .padding(horizontal = 16.dp),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            // 音频控制
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        if (viewModel.isPlaying.value) {
                                            viewModel.pausePlayback()
                                            exoPlayer.pause()
                                        } else {
                                            viewModel.startPlayback()
                                            exoPlayer.play()
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    Text(
                                        text = if (viewModel.isPlaying.value) "暂停" else "播放",
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            // 文字内容
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = currentPageData.content,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 18.sp,
                                        lineHeight = 28.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            // 底部翻页指示器
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                (1..totalPages).forEach { page ->
                                    Box(
                                        modifier = Modifier
                                            .size(if (page == currentPage) 16.dp else 8.dp)
                                            .pointerInput(Unit) {
                                                detectTapGestures {
                                                    viewModel.currentPage.value = page
                                                }
                                            }
                                    ) {
                                        Text(
                                            text = "",
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                                .background(
                                                    if (page == currentPage) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        Color.LightGray
                                                    }
                                                )
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
