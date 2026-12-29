package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CreatorShowcase
import com.example.data.MediaType
import com.example.data.Post
import com.example.data.ShowcaseData
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.VibeAvatar
import com.example.ui.components.VibeMediaImage
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.LocalVibeAccent
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.SurfaceGlassStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ambientScreenBrush
import com.example.ui.theme.bannerBrush

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profileState: UiState<UserProfile>,
    myPostsState: UiState<List<Post>>,
    allFeedState: UiState<List<Post>>,
    savedIds: Set<String>,
    initialTab: String = "Videos",
    isHindi: Boolean = false,
    onOpenEditProfile: () -> Unit,
    onOpenPreferences: () -> Unit,
    onOpenConnections: (String) -> Unit = {},
    onShareProfile: () -> Unit = {},
    onHighlightClick: (Int) -> Unit = {},
    onPostClick: (Post) -> Unit
) {
    val accent = LocalVibeAccent.current
    val profile = (profileState as? UiState.Success)?.data ?: UserProfile(
        displayName = "Eleanor Rosie",
        username = "eleanor_rosie",
        bio = "Videomaker & photographer",
        location = "Barcelona, Spain",
        passions = listOf("Music", "Movie", "Books", "Gaming", "Design", "Tech")
    )
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    val tabs = listOf("Videos", "Photos", "Reels", "Saved", "Archive")

    val myPosts = (myPostsState as? UiState.Success)?.data ?: emptyList()
    val myPublicPosts = remember(myPosts) { myPosts.filter { it.visibility != "PRIVATE" } }
    val myArchivedPosts = remember(myPosts) { myPosts.filter { it.visibility == "PRIVATE" } }
    val allPosts = (allFeedState as? UiState.Success)?.data ?: ShowcaseData.showcasePosts
    val displayedPosts = remember(selectedTab, myPublicPosts, myArchivedPosts, allPosts, savedIds) {
        when (selectedTab) {
            "Saved" -> allPosts.filter {
                savedIds.contains(it.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_"))
            }
            "Archive" -> myArchivedPosts
            "Videos" -> myPublicPosts.filter { it.mediaType == MediaType.VIDEO.name || it.mediaType == MediaType.LIVE.name }
                .ifEmpty { myPublicPosts }
            "Photos" -> myPublicPosts.filter { it.mediaType == MediaType.PHOTO.name }
                .ifEmpty { myPublicPosts }
            "Reels" -> myPublicPosts.filter { it.mediaType == MediaType.REEL.name || it.mediaType == MediaType.PREMIER.name }
                .ifEmpty { myPublicPosts }
            else -> myPublicPosts
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientScreenBrush(accent.glow))
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isHindi) "प्रोफ़ाइल" else "Profile",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                modifier = Modifier.padding(start = 6.dp)
            )
            GlassCircleIconButton(
                onClick = onOpenEditProfile,
                contentDescription = "Edit profile",
                icon = Icons.Rounded.Edit,
                testTag = "edit_profile_button"
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner + Overlapping Avatar Card (matches Screenshot #2 Left & Screenshot #1 Right)
            item(key = "profile_hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, SurfaceGlassStroke),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp)
                                    .background(bannerBrush(profile.bannerKey, accent.primary, accent.secondary))
                            )
                            Spacer(modifier = Modifier.height(48.dp))
                            Text(
                                text = profile.displayName.ifBlank { "Vibe Creator" },
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "@${profile.username}",
                                style = MaterialTheme.typography.bodySmall,
                                color = accent.primary
                            )
                            if (profile.bio.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = profile.bio,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                            }
                            if (profile.location.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(profile.location, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }

                            // Social pills row
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (profile.socialWebsite.isNotBlank()) {
                                    Surface(shape = CircleShape, color = SurfaceCardElevated) {
                                        Icon(Icons.Rounded.Language, contentDescription = "Website", tint = accent.primary, modifier = Modifier.padding(10.dp).size(18.dp))
                                    }
                                }
                                IconButton(
                                    onClick = onShareProfile,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceCardElevated)
                                        .testTag("share_profile_button")
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = if (isHindi) "प्रोफ़ाइल शेयर करें" else "Share profile", tint = TextPrimary, modifier = Modifier.size(18.dp))
                                }
                            }

                            // Stats Row
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                StatColumn(
                                    value = formatCompactCount(profile.followersCount),
                                    label = if (isHindi) "फ़ॉलोअर्स" else "Followers",
                                    onClick = { onOpenConnections(if (isHindi) "फ़ॉलोअर्स" else "Followers") }
                                )
                                StatColumn(
                                    value = formatCompactCount(profile.followingCount),
                                    label = if (isHindi) "फ़ॉलोइंग" else "Following",
                                    onClick = { onOpenConnections(if (isHindi) "फ़ॉलोइंग" else "Following") }
                                )
                                StatColumn(
                                    value = formatCompactCount(profile.likesCount),
                                    label = if (isHindi) "लाइक्स" else "Likes"
                                )
                            }

                            // Adjust Preferences Pill Button (matches Screenshot #2 Left!)
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = onOpenPreferences,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                contentPadding = PaddingValues(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(accent.primary, accent.secondary)))
                                    .testTag("adjust_preferences_button")
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (isHindi) "प्राथमिकताएं बदलें" else "Adjust Preferences",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }

                    // Overlapping circular avatar
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = 32.dp)
                    ) {
                        VibeAvatar(
                            avatarKey = profile.avatarKey,
                            contentDescription = profile.displayName,
                            size = 86.dp,
                            ringGradient = true,
                            onClick = onOpenEditProfile
                        )
                    }
                }
            }

            // Passion Interest Chips Section (matches Screenshot #2 Left)
            item(key = "passion_section") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, SurfaceGlassStroke),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (isHindi) "पसंद" else "Passion",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onOpenPreferences)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(if (isHindi) "बदलें" else "Edit", style = MaterialTheme.typography.labelMedium, color = accent.primary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit passions", tint = accent.primary, modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val chips = profile.passions.ifEmpty { listOf("Music", "Movie", "Design", "Tech") }
                            chips.forEach { passion ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SurfaceCardElevated,
                                    border = BorderStroke(1.dp, accent.primary.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = passion,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Story Highlights Row (Instagram-style!)
            item(key = "story_highlights") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isHindi) "स्टोरी हाइलाइट्स" else "Story Highlights",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(ShowcaseData.storyHighlights.indices.toList(), key = { "hl_$it" }) { idx ->
                            val hl = ShowcaseData.storyHighlights[idx]
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(68.dp)
                                    .clickable { onHighlightClick(idx) }
                                    .testTag("highlight_item_$idx")
                            ) {
                                VibeAvatar(
                                    avatarKey = hl.authorAvatarKey,
                                    contentDescription = hl.authorName,
                                    size = 58.dp,
                                    ringGradient = true
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = hl.authorName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Tabs Row (Videos / Photos / Reels / Saved / Archive)
            item(key = "tabs_row") {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tabs, key = { it }) { tab ->
                        val active = selectedTab == tab
                        val tabLabel = when {
                            !isHindi -> tab
                            tab == "Videos" -> "वीडियो"
                            tab == "Photos" -> "फ़ोटो"
                            tab == "Reels" -> "रील्स"
                            tab == "Saved" -> "सेव्ड"
                            tab == "Archive" -> "आर्काइव"
                            else -> tab
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedTab = tab }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("profile_tab_${tab.lowercase()}")
                        ) {
                            Text(
                                text = tabLabel,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (active) TextPrimary else TextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) accent.primary else Color.Transparent)
                            )
                        }
                    }
                }
            }

            // 2-Column Media Grid
            if (displayedPosts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val emptyText = when (selectedTab) {
                            "Saved" -> if (isHindi) "किसी भी पोस्ट को यहाँ सेव करने के लिए बुकमार्क आइकन दबाएं।" else "Tap the bookmark icon on any post to save it here."
                            "Archive" -> if (isHindi) "आर्काइव किए गए प्राइवेट पोस्ट यहाँ दिखेंगे।" else "Archived private posts appear here."
                            else -> if (isHindi) "अभी कोई पोस्ट नहीं है।" else "No posts yet."
                        }
                        Text(
                            text = emptyText,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(displayedPosts.chunked(2), key = { r -> r.joinToString("_") { it.id } }) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { post ->
                            ProfileMediaTile(
                                post = post,
                                onClick = { onPostClick(post) },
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

@Composable
fun CreatorProfileScreen(
    creator: CreatorShowcase,
    posts: List<Post>,
    isFollowing: Boolean,
    onBack: () -> Unit,
    onToggleFollow: () -> Unit,
    onMessageClick: () -> Unit,
    onPostClick: (Post) -> Unit
) {
    BackHandler(onBack = onBack)
    val accent = LocalVibeAccent.current
    var selectedTab by remember { mutableStateOf("Space") }
    val tabs = listOf("Space", "Stories", "Videos", "Reels")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientScreenBrush(accent.glow))
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCircleIconButton(onClick = onBack, contentDescription = "Back", icon = Icons.Rounded.ArrowBackIosNew)
            Text(creator.displayName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            GlassCircleIconButton(onClick = onToggleFollow, contentDescription = "Notify", icon = Icons.Rounded.Notifications)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "creator_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    VibeAvatar(
                        avatarKey = creator.avatarKey,
                        contentDescription = creator.displayName,
                        size = 86.dp,
                        ringGradient = true,
                        showLiveBadge = creator.liveFlag
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("@${creator.username}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = creator.bio,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatColumn(formatCompactCount(creator.followingCount), "Following")
                        StatColumn(formatCompactCount(creator.followersCount + if (isFollowing) 1L else 0L), "Followers")
                        StatColumn(formatCompactCount(creator.likesCount), "Likes")
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onToggleFollow,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowing) SurfaceCardElevated else accent.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("creator_follow_button")
                        ) {
                            Text(if (isFollowing) "Following" else "+ Follow", color = Color.White)
                        }
                        Button(
                            onClick = onMessageClick,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceCardElevated),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("creator_message_button")
                        ) {
                            Text("Message", color = TextPrimary)
                        }
                    }
                }
            }

            item(key = "creator_tabs") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    tabs.forEach { tab ->
                        val active = selectedTab == tab
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) accent.primary else SurfaceCard,
                            modifier = Modifier.clickable { selectedTab = tab }
                        ) {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color.White else TextSecondary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            val creatorPosts = posts.filter { it.authorId == creator.uid }.ifEmpty { posts.take(4) }
            items(creatorPosts.chunked(2), key = { r -> r.joinToString("_") { it.id } }) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { post ->
                        ProfileMediaTile(post = post, onClick = { onPostClick(post) }, modifier = Modifier.weight(1f))
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StatColumn(
    value: String,
    label: String,
    onClick: (() -> Unit)? = null
) {
    val mod = if (onClick != null) {
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    } else {
        Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = mod
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun ProfileMediaTile(
    post: Post,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.84f)
            .clip(RoundedCornerShape(22.dp))
            .background(SurfaceCard)
            .clickable(onClick = onClick)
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
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))))
        )
        if (post.visibility == "PRIVATE") {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.58f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Archived",
                    tint = Color.White,
                    modifier = Modifier.padding(6.dp).size(14.dp)
                )
            }
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(formatCompactCount(post.viewsCount), style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
    }
}
