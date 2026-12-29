package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CreatorShowcase
import com.example.data.MediaType
import com.example.data.Post
import com.example.data.ShowcaseData
import com.example.data.UiState
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.MediaBadgeChip
import com.example.ui.components.VibeAvatar
import com.example.ui.components.VibeMediaImage
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.LocalVibeAccent
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.SurfaceGlassStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ambientScreenBrush

@Composable
fun SearchScreen(
    feedState: UiState<List<Post>>,
    query: String,
    selectedFilter: String,
    likedIds: Set<String>,
    savedIds: Set<String>,
    hasUnreadNotifs: Boolean,
    isHindi: Boolean = false,
    onQueryChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onOpenMenu: () -> Unit,
    onOpenNotifications: () -> Unit,
    onCreatorClick: (String) -> Unit,
    onToggleLike: (Post) -> Unit,
    onToggleSaved: (Post) -> Unit,
    onOpenComments: (Post) -> Unit,
    onSharePost: (Post) -> Unit,
    onMoreOptions: (Post) -> Unit
) {
    val accent = LocalVibeAccent.current
    var exploreGridMode by remember { mutableStateOf(false) }
    val filters = listOf("All", "Live", "Premier", "Videos", "Photos", "Reels")

    val allPosts = (feedState as? UiState.Success)?.data ?: ShowcaseData.showcasePosts
    val filteredPosts = remember(allPosts, query, selectedFilter) {
        allPosts.filter { post ->
            val matchesFilter = when (selectedFilter) {
                "All" -> true
                "Live" -> post.mediaType == MediaType.LIVE.name
                "Premier" -> post.mediaType == MediaType.PREMIER.name
                "Videos" -> post.mediaType == MediaType.VIDEO.name
                "Photos" -> post.mediaType == MediaType.PHOTO.name
                "Reels" -> post.mediaType == MediaType.REEL.name
                else -> true
            }
            val cleanQ = query.removePrefix("#")
            val matchesQuery = cleanQ.isBlank() ||
                post.caption.contains(cleanQ, ignoreCase = true) ||
                post.authorName.contains(cleanQ, ignoreCase = true) ||
                post.authorUsername.contains(cleanQ, ignoreCase = true) ||
                post.category.contains(cleanQ, ignoreCase = true) ||
                post.locationTag.contains(cleanQ, ignoreCase = true) ||
                post.hashtags.any { it.contains(cleanQ, ignoreCase = true) }
            matchesFilter && matchesQuery
        }
    }

    val matchingCreators = remember(query) {
        if (query.isBlank()) ShowcaseData.showcaseCreators
        else ShowcaseData.showcaseCreators.filter {
            it.displayName.contains(query, ignoreCase = true) ||
                it.username.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientScreenBrush(accent.glow))
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCircleIconButton(onClick = onOpenMenu, contentDescription = "Menu", icon = Icons.Rounded.Menu)
            Text(
                text = if (isHindi) "खोजें" else "Search",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            GlassCircleIconButton(
                onClick = onOpenNotifications,
                contentDescription = "Notifications",
                icon = Icons.Rounded.Notifications,
                showBadge = hasUnreadNotifs
            )
        }

        // Search pill + Explore 3-col Grid toggle
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text(if (isHindi) "क्रिएटर, रील, #टैग खोजें..." else "Search creators, reels, #tags...", color = TextSecondary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceGlass,
                    unfocusedContainerColor = SurfaceGlass,
                    focusedBorderColor = accent.primary,
                    unfocusedBorderColor = SurfaceGlassStroke,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.weight(1f).testTag("search_input")
            )
            IconButton(
                onClick = { exploreGridMode = !exploreGridMode },
                modifier = Modifier.testTag("search_grid_toggle")
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (exploreGridMode) accent.primary else SurfaceGlass,
                    border = BorderStroke(1.dp, SurfaceGlassStroke),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (exploreGridMode) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                            contentDescription = "Toggle Explore grid",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Category Filters
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { filter ->
                val active = selectedFilter == filter
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) accent.primary else SurfaceCard,
                    border = BorderStroke(1.dp, if (active) accent.primary else SurfaceGlassStroke),
                    modifier = Modifier.clickable { onFilterChange(filter) }
                ) {
                    Text(
                        text = filter,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) Color.White else TextSecondary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Trending Hashtags Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ShowcaseData.trendingHashtags) { tag ->
                val active = query.equals(tag, ignoreCase = true)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) accent.primary.copy(alpha = 0.25f) else Color.Transparent,
                    border = BorderStroke(1.dp, if (active) accent.primary else SurfaceGlassStroke),
                    modifier = Modifier.clickable {
                        onQueryChange(if (active) "" else tag)
                    }
                ) {
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Color.White else accent.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 10.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (exploreGridMode) {
                // Classic 3-column Instagram Explore grid!
                items(filteredPosts.chunked(3), key = { row -> row.joinToString("_") { it.id } }) { triplet ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        triplet.forEach { post ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceCard)
                                    .clickable { onOpenComments(post) }
                            ) {
                                VibeMediaImage(
                                    mediaKey = post.mediaKey,
                                    contentDescription = post.caption,
                                    filterName = post.filterName,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        repeat(3 - triplet.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            } else {
                item(key = "live_premier_row") {
                    val livePost = allPosts.firstOrNull { it.mediaType == MediaType.LIVE.name } ?: ShowcaseData.showcasePosts[2]
                    val premierPost = allPosts.firstOrNull { it.mediaType == MediaType.PREMIER.name } ?: ShowcaseData.showcasePosts[4]
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HighlightStreamCard(livePost, "Live", true, { onOpenComments(livePost) }, Modifier.weight(1f))
                        HighlightStreamCard(premierPost, "Premier", false, { onOpenComments(premierPost) }, Modifier.weight(1f))
                    }
                }

                if (matchingCreators.isNotEmpty()) {
                    item(key = "creators_strip") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(if (isHindi) "क्रिएटर्स" else "Creators", style = MaterialTheme.typography.titleLarge, color = TextPrimary, modifier = Modifier.padding(horizontal = 16.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(matchingCreators, key = { it.uid }) { creator ->
                                    CreatorChipCard(creator = creator, onClick = { onCreatorClick(creator.uid) })
                                }
                            }
                        }
                    }
                }

                item(key = "trending_header") {
                    Text(
                        text = if (query.isBlank()) (if (isHindi) "ट्रेंडिंग" else "Trending") else "Results (${filteredPosts.size})",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                if (filteredPosts.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No posts match your search yet.", color = TextSecondary)
                        }
                    }
                } else {
                    items(filteredPosts, key = { it.id }) { post ->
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
            }
        }
    }
}

@Composable
private fun HighlightStreamCard(
    post: Post,
    badgeLabel: String,
    isLive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.9f)
            .clip(RoundedCornerShape(22.dp))
            .background(SurfaceCard)
            .clickable(onClick = onClick)
    ) {
        VibeMediaImage(mediaKey = post.mediaKey, contentDescription = post.caption, filterName = post.filterName, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent, Color.Black.copy(alpha = 0.72f))))
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MediaBadgeChip(label = badgeLabel, isLive = isLive)
            Surface(shape = RoundedCornerShape(50), color = Color.Black.copy(alpha = 0.52f)) {
                Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(formatCompactCount(post.viewsCount), style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        }
        Row(
            modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(formatCompactCount(post.likesCount), style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(formatCompactCount(post.commentsCount), style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
        }
    }
}

@Composable
private fun CreatorChipCard(
    creator: CreatorShowcase,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, SurfaceGlassStroke),
        modifier = Modifier.width(126.dp).clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            VibeAvatar(avatarKey = creator.avatarKey, contentDescription = creator.displayName, size = 52.dp, ringGradient = true, showLiveBadge = creator.liveFlag)
            Spacer(modifier = Modifier.height(8.dp))
            Text(creator.displayName.split(" ").first(), style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("@${creator.username}", style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
