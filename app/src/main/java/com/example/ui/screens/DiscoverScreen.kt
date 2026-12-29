package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FeedLayout
import com.example.data.MediaType
import com.example.data.Post
import com.example.data.Story
import com.example.data.UiState
import com.example.ui.components.DoubleTapHeartOverlay
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.MediaBadgeChip
import com.example.ui.components.VibeAvatar
import com.example.ui.components.VibeMediaImage
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.LocalVibeAccent
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceGlassStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ambientScreenBrush
import kotlinx.coroutines.delay

@Composable
fun DiscoverScreen(
    feedState: UiState<List<Post>>,
    storiesState: UiState<List<Story>>,
    feedLayout: FeedLayout,
    currentUserId: String,
    likedIds: Set<String>,
    savedIds: Set<String>,
    followingIds: Set<String>,
    hasUnreadNotifs: Boolean,
    isHindi: Boolean = false,
    onOpenMenu: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenReels: () -> Unit,
    onAddStoryClick: () -> Unit,
    onStoryClick: (Int) -> Unit,
    onCreatorClick: (String) -> Unit,
    onToggleLike: (Post) -> Unit,
    onToggleSaved: (Post) -> Unit,
    onOpenComments: (Post) -> Unit,
    onSharePost: (Post) -> Unit,
    onMoreOptions: (Post) -> Unit
) {
    val accent = LocalVibeAccent.current
    var feedScope by remember { mutableStateOf("FOR_YOU") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientScreenBrush(accent.glow))
            .statusBarsPadding()
    ) {
        // Top Header (matches Screenshot #1 Left)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCircleIconButton(
                onClick = onOpenMenu,
                contentDescription = "Menu",
                icon = Icons.Rounded.Menu,
                testTag = "discover_menu_button"
            )
            Text(
                text = if (isHindi) "डिस्कवर" else "Discover",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            GlassCircleIconButton(
                onClick = onOpenNotifications,
                contentDescription = "Notifications",
                icon = Icons.Rounded.Notifications,
                showBadge = hasUnreadNotifs,
                testTag = "discover_notif_button"
            )
        }

        // For You | Following | Reels switcher (Instagram Home upgrade!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FeedTabChip(
                label = if (isHindi) "आपके लिए" else "For You",
                selected = feedScope == "FOR_YOU",
                onClick = { feedScope = "FOR_YOU" },
                modifier = Modifier.weight(1f)
            )
            FeedTabChip(
                label = if (isHindi) "फ़ॉलोइंग" else "Following",
                selected = feedScope == "FOLLOWING",
                onClick = { feedScope = "FOLLOWING" },
                modifier = Modifier.weight(1f)
            )
            FeedTabChip(
                label = if (isHindi) "रील्स" else "Reels",
                selected = false,
                onClick = onOpenReels,
                modifier = Modifier.weight(1f).testTag("open_reels_button")
            )
        }

        val stories = (storiesState as? UiState.Success)?.data ?: emptyList()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "stories_row") {
                StoriesStrip(
                    stories = stories,
                    isHindi = isHindi,
                    onAddStoryClick = onAddStoryClick,
                    onStoryClick = onStoryClick
                )
            }

            when (feedState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(260.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = accent.primary)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(feedState.message, color = TextSecondary, modifier = Modifier.padding(20.dp))
                    }
                }
                is UiState.Success -> {
                    val posts = if (feedScope == "FOLLOWING") {
                        feedState.data.filter { followingIds.contains(it.authorId) || it.authorId == currentUserId }
                    } else {
                        feedState.data
                    }
                    if (posts.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = SurfaceCard,
                                border = BorderStroke(1.dp, SurfaceGlassStroke),
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (isHindi) "यहाँ अभी कोई पोस्ट नहीं है" else "Follow creators to see their posts here",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isHindi) "For You टैब में नए क्रिएटर्स खोजें" else "Switch to For You to discover creators.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        when (feedLayout) {
                            FeedLayout.IMMERSIVE -> {
                                items(posts, key = { it.id }) { post ->
                                    val safeId = post.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                                    ImmersiveFeedCard(
                                        post = post,
                                        isLiked = likedIds.contains(safeId),
                                        isSaved = savedIds.contains(safeId),
                                        onCreatorClick = { onCreatorClick(post.authorId) },
                                        onLikeClick = { onToggleLike(post) },
                                        onSaveClick = { onToggleSaved(post) },
                                        onCommentClick = { onOpenComments(post) },
                                        onShareClick = { onSharePost(post) },
                                        onMoreClick = { onMoreOptions(post) },
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                            FeedLayout.CLASSIC -> {
                                items(posts, key = { it.id }) { post ->
                                    val safeId = post.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                                    ClassicFeedCard(
                                        post = post,
                                        isLiked = likedIds.contains(safeId),
                                        isSaved = savedIds.contains(safeId),
                                        onCreatorClick = { onCreatorClick(post.authorId) },
                                        onLikeClick = { onToggleLike(post) },
                                        onSaveClick = { onToggleSaved(post) },
                                        onCommentClick = { onOpenComments(post) },
                                        onShareClick = { onSharePost(post) },
                                        onMoreClick = { onMoreOptions(post) },
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                            FeedLayout.COMPACT -> {
                                items(posts.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        pair.forEach { post ->
                                            CompactGridCard(
                                                post = post,
                                                onClick = { onOpenComments(post) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalVibeAccent.current
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) accent.primary.copy(alpha = 0.28f) else SurfaceCard.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, if (selected) accent.primary else SurfaceGlassStroke),
        modifier = modifier
            .height(38.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                color = if (selected) Color.White else TextSecondary
            )
        }
    }
}

@Composable
private fun StoriesStrip(
    stories: List<Story>,
    isHindi: Boolean,
    onAddStoryClick: () -> Unit,
    onStoryClick: (Int) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item(key = "add_story") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .testTag("add_story_button")
                    .clickable(onClick = onAddStoryClick)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF282136),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier.size(58.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Story", tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(if (isHindi) "नई स्टोरी" else "Add Story", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }

        items(stories.indices.toList(), key = { stories[it].id }) { index ->
            val story = stories[index]
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(64.dp)
                    .clickable { onStoryClick(index) }
            ) {
                VibeAvatar(
                    avatarKey = story.authorAvatarKey,
                    contentDescription = story.authorName,
                    size = 58.dp,
                    ringGradient = true
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = story.authorName.split(" ").first(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ImmersiveFeedCard(
    post: Post,
    isLiked: Boolean,
    isSaved: Boolean,
    onCreatorClick: () -> Unit,
    onLikeClick: () -> Unit,
    onSaveClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayedLikes = post.likesCount + if (isLiked && post.showcaseFlag) 1L else 0L
    var showHeartBurst by remember { mutableStateOf(false) }

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(720L)
            showHeartBurst = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.84f)
            .clip(RoundedCornerShape(28.dp))
            .background(SurfaceCard)
            .pointerInput(post.id, isLiked) {
                detectTapGestures(
                    onDoubleTap = {
                        showHeartBurst = true
                        if (!isLiked) onLikeClick()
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
                        0.0f to Color.Black.copy(alpha = 0.25f),
                        0.45f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.84f)
                    )
                )
        )

        DoubleTapHeartOverlay(visible = showHeartBurst, modifier = Modifier.align(Alignment.Center))

        val type = MediaType.safeValueOf(post.mediaType)
        if (type == MediaType.LIVE || type == MediaType.PREMIER || type == MediaType.REEL) {
            MediaBadgeChip(
                label = when (type) {
                    MediaType.LIVE -> "Live"
                    MediaType.PREMIER -> "Premier"
                    else -> "Reel"
                },
                isLive = type == MediaType.LIVE,
                modifier = Modifier.align(Alignment.TopStart).padding(14.dp)
            )
        }

        // More (...) menu top-right
        IconButton(
            onClick = onMoreClick,
            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.42f),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "More options", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Bottom-left creator, location/audio, caption
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.76f)
                .padding(start = 16.dp, bottom = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onCreatorClick)
            ) {
                VibeAvatar(avatarKey = post.authorAvatarKey, contentDescription = post.authorName, size = 38.dp, ringGradient = true)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = post.authorName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (post.locationTag.isNotBlank()) "@${post.authorUsername} • ${post.locationTag}" else "@${post.authorUsername}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (post.caption.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = post.caption,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                    color = Color.White.copy(alpha = 0.94f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (post.audioTrack.isNotBlank() && post.audioTrack != "Original Audio") {
                Spacer(modifier = Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = post.audioTrack,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Right-side vertical action stack
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 8.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            OverlayStatAction(
                icon = if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                tint = if (isLiked) HeartCrimson else Color.White,
                count = formatCompactCount(displayedLikes),
                contentDescription = "Like post",
                testTag = "like_button_${post.id}",
                onClick = onLikeClick
            )
            OverlayStatAction(
                icon = Icons.Rounded.Share,
                tint = Color.White,
                count = formatCompactCount(post.sharesCount),
                contentDescription = "Share post",
                testTag = "share_button_${post.id}",
                onClick = onShareClick
            )
            OverlayStatAction(
                icon = Icons.Outlined.ChatBubbleOutline,
                tint = Color.White,
                count = formatCompactCount(post.commentsCount),
                contentDescription = "Comment on post",
                testTag = "comment_button_${post.id}",
                onClick = onCommentClick
            )
            IconButton(
                onClick = onSaveClick,
                modifier = Modifier.testTag("save_button_${post.id}")
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Save post",
                    tint = if (isSaved) LocalVibeAccent.current.primary else Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun OverlayStatAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    count: String,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(24.dp))
        Text(text = count, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.White)
    }
}

@Composable
private fun ClassicFeedCard(
    post: Post,
    isLiked: Boolean,
    isSaved: Boolean,
    onCreatorClick: () -> Unit,
    onLikeClick: () -> Unit,
    onSaveClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showHeartBurst by remember { mutableStateOf(false) }
    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(720L)
            showHeartBurst = false
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, SurfaceGlassStroke),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCreatorClick)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VibeAvatar(avatarKey = post.authorAvatarKey, contentDescription = post.authorName, size = 38.dp, ringGradient = true)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(post.authorName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    if (post.locationTag.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(12.dp))
                            Text(post.locationTag, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    } else {
                        Text("@${post.authorUsername}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
                IconButton(onClick = onMoreClick) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "More options", tint = TextSecondary)
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .pointerInput(post.id, isLiked) {
                        detectTapGestures(onDoubleTap = {
                            showHeartBurst = true
                            if (!isLiked) onLikeClick()
                        })
                    }
            ) {
                VibeMediaImage(
                    mediaKey = post.mediaKey,
                    contentDescription = post.caption,
                    filterName = post.filterName,
                    modifier = Modifier.fillMaxSize()
                )
                DoubleTapHeartOverlay(visible = showHeartBurst, modifier = Modifier.align(Alignment.Center))
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onLikeClick) {
                    Icon(if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "Like", tint = if (isLiked) HeartCrimson else TextPrimary)
                }
                IconButton(onClick = onCommentClick) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = TextPrimary)
                }
                IconButton(onClick = onShareClick) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onSaveClick) {
                    Icon(if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder, contentDescription = "Save", tint = if (isSaved) LocalVibeAccent.current.primary else TextPrimary)
                }
            }
            Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)) {
                Text("${formatCompactCount(post.likesCount + if (isLiked && post.showcaseFlag) 1L else 0L)} likes", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(post.caption, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun CompactGridCard(
    post: Post,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.82f)
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceCard)
            .clickable(onClick = onClick)
    ) {
        VibeMediaImage(mediaKey = post.mediaKey, contentDescription = post.caption, filterName = post.filterName, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))))
        )
        Row(
            modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(2.dp))
            Text(formatCompactCount(post.viewsCount), style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
    }
}
