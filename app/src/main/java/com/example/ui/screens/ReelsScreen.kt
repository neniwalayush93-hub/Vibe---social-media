package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Post
import com.example.ui.components.DoubleTapHeartOverlay
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.VibeAvatar
import com.example.ui.components.VibeMediaImage
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.LocalVibeAccent
import com.example.ui.theme.ObsidianBg
import kotlinx.coroutines.delay

@Composable
fun ReelsScreen(
    posts: List<Post>,
    currentUserId: String,
    likedIds: Set<String>,
    savedIds: Set<String>,
    followingIds: Set<String>,
    onBack: () -> Unit,
    onCreatorClick: (String) -> Unit,
    onToggleLike: (Post) -> Unit,
    onToggleSaved: (Post) -> Unit,
    onToggleFollow: (Post) -> Unit,
    onOpenComments: (Post) -> Unit,
    onSharePost: (Post) -> Unit,
    onMoreOptions: (Post) -> Unit
) {
    BackHandler(onBack = onBack)
    val accent = LocalVibeAccent.current
    val pagerState = rememberPagerState(pageCount = { posts.size.coerceAtLeast(1) })
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl_spin")
    val discRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
        label = "disc_rotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val post = posts.getOrNull(page) ?: return@VerticalPager
            val safeId = post.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val isLiked = likedIds.contains(safeId)
            val isSaved = savedIds.contains(safeId)
            val isFollowing = followingIds.contains(post.authorId)
            var showHeartBurst by remember { mutableStateOf(false) }

            LaunchedEffect(showHeartBurst) {
                if (showHeartBurst) {
                    delay(750L)
                    showHeartBurst = false
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(post.id, isLiked) {
                        detectTapGestures(
                            onDoubleTap = {
                                showHeartBurst = true
                                if (!isLiked) onToggleLike(post)
                            }
                        )
                    }
            ) {
                VibeMediaImage(
                    mediaKey = post.mediaKey,
                    contentDescription = post.caption,
                    filterName = post.filterName,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.45f),
                                0.45f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.85f)
                            )
                        )
                )

                DoubleTapHeartOverlay(
                    visible = showHeartBurst,
                    modifier = Modifier.align(Alignment.Center)
                )

                // Right-side Reels actions
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 108.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { onToggleLike(post) }) {
                            Icon(
                                if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Like reel",
                                tint = if (isLiked) HeartCrimson else Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(formatCompactCount(post.likesCount + if (isLiked && post.showcaseFlag) 1L else 0L), style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { onOpenComments(post) }) {
                            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comments", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        Text(formatCompactCount(post.commentsCount), style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { onSharePost(post) }) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share", tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Text(formatCompactCount(post.sharesCount), style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                    IconButton(onClick = { onToggleSaved(post) }) {
                        Icon(
                            if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save reel",
                            tint = if (isSaved) accent.primary else Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(onClick = { onMoreOptions(post) }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More options", tint = Color.White)
                    }

                    // Spinning audio disc
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1F1630),
                        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .size(38.dp)
                            .rotate(discRotation)
                    ) {
                        VibeMediaImage(
                            mediaKey = post.authorAvatarKey,
                            contentDescription = "Audio track",
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    }
                }

                // Bottom-left Creator, Follow pill, Caption & Audio marquee
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(0.76f)
                        .padding(start = 16.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VibeAvatar(
                            avatarKey = post.authorAvatarKey,
                            contentDescription = post.authorName,
                            size = 40.dp,
                            ringGradient = true,
                            onClick = { onCreatorClick(post.authorId) }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "@${post.authorUsername}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.clickable { onCreatorClick(post.authorId) }
                        )
                        if (post.authorId != currentUserId) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isFollowing) Color.White.copy(alpha = 0.22f) else Color.Transparent,
                                border = BorderStroke(1.dp, Color.White),
                                modifier = Modifier.clickable { onToggleFollow(post) }
                            ) {
                                Text(
                                    text = if (isFollowing) "Following" else "Follow",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    if (post.caption.isNotBlank()) {
                        Text(
                            text = post.caption,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 19.sp),
                            color = Color.White,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = post.audioTrack.ifBlank { "Original Audio • ${post.authorName}" },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Top Reels Header Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCircleIconButton(onClick = onBack, contentDescription = "Back", icon = Icons.Rounded.ArrowBackIosNew)
            Text(
                text = "Reels",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Spacer(modifier = Modifier.size(48.dp))
        }
    }
}
