package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CreatorShowcase
import com.example.data.Post
import com.example.data.ShowcaseData
import com.example.data.Story
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.LocalVibeAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceGlassStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

fun shareTextExternally(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, title))
}

@Composable
fun DoubleTapHeartOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (visible) 1.15f else 0.4f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "heart_burst_scale"
    )
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Rounded.Favorite,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .size(96.dp)
                .scale(scale)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostOptionsBottomSheet(
    post: Post,
    isOwner: Boolean,
    isSaved: Boolean,
    isFollowing: Boolean,
    onEdit: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit,
    onToggleFollow: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(),
        containerColor = SurfaceDark,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("@${post.authorUsername}", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
            Spacer(modifier = Modifier.height(4.dp))

            SheetOptionTile(
                icon = Icons.Rounded.Bookmark,
                label = if (isSaved) "Remove from Saved" else "Save Post",
                onClick = { onDismiss(); onToggleSave() }
            )
            SheetOptionTile(
                icon = Icons.Rounded.Share,
                label = "Share Post",
                onClick = { onDismiss(); onShare() }
            )
            if (!isOwner) {
                SheetOptionTile(
                    icon = if (isFollowing) Icons.Rounded.PersonRemove else Icons.Rounded.PersonAdd,
                    label = if (isFollowing) "Unfollow @${post.authorUsername}" else "Follow @${post.authorUsername}",
                    onClick = { onDismiss(); onToggleFollow() }
                )
            }
            if (isOwner) {
                HorizontalDivider(color = SurfaceGlassStroke, modifier = Modifier.padding(vertical = 4.dp))
                SheetOptionTile(
                    icon = Icons.Rounded.Edit,
                    label = "Edit Post",
                    onClick = { onDismiss(); onEdit() }
                )
                SheetOptionTile(
                    icon = if (post.visibility == "PRIVATE") Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                    label = if (post.visibility == "PRIVATE") "Restore to Discover" else "Archive (Make Private)",
                    onClick = { onDismiss(); onToggleArchive() }
                )
                SheetOptionTile(
                    icon = Icons.Rounded.DeleteOutline,
                    label = "Delete Post",
                    tint = HeartCrimson,
                    onClick = { onDismiss(); onDelete() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPostBottomSheet(
    post: Post,
    onDismiss: () -> Unit,
    onSave: (caption: String, category: String, filterName: String, locationTag: String, audioTrack: String, hashtags: String, visibility: String) -> Unit
) {
    val accent = LocalVibeAccent.current
    var caption by remember { mutableStateOf(post.caption) }
    var category by remember { mutableStateOf(post.category.ifBlank { "Editorial" }) }
    var filterName by remember { mutableStateOf(post.filterName.ifBlank { "Original" }) }
    var locationTag by remember { mutableStateOf(post.locationTag) }
    var audioTrack by remember { mutableStateOf(post.audioTrack.ifBlank { "Original Audio" }) }
    var hashtags by remember { mutableStateOf(post.hashtags.joinToString(", ")) }
    var isPrivate by remember { mutableStateOf(post.visibility == "PRIVATE") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedBorderColor = accent.primary,
        unfocusedBorderColor = SurfaceGlassStroke,
        focusedContainerColor = SurfaceCard,
        unfocusedContainerColor = SurfaceCard
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceDark,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Edit Post", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)

            VibeMediaImage(
                mediaKey = post.mediaKey,
                contentDescription = "Preview",
                filterName = filterName,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(18.dp))
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ShowcaseData.photoFilters) { f ->
                    val active = filterName == f
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) accent.primary else SurfaceCard,
                        border = BorderStroke(1.dp, if (active) accent.primary else SurfaceGlassStroke),
                        modifier = Modifier.clickable { filterName = f }
                    ) {
                        Text(f, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else TextSecondary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                    }
                }
            }

            OutlinedTextField(value = caption, onValueChange = { caption = it.take(500) }, label = { Text("Caption") }, maxLines = 3, colors = fieldColors, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = locationTag, onValueChange = { locationTag = it.take(60) }, label = { Text("Location") }, singleLine = true, colors = fieldColors, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = hashtags, onValueChange = { hashtags = it.take(120) }, label = { Text("Hashtags") }, singleLine = true, colors = fieldColors, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ShowcaseData.audioTracks) { track ->
                    val active = audioTrack == track
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) accent.primary.copy(alpha = 0.28f) else SurfaceCard,
                        border = BorderStroke(1.dp, if (active) accent.primary else SurfaceGlassStroke),
                        modifier = Modifier.clickable { audioTrack = track }
                    ) {
                        Text(track, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else TextSecondary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                    }
                }
            }

            Surface(shape = RoundedCornerShape(16.dp), color = SurfaceCard, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Public, contentDescription = null, tint = accent.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(if (isPrivate) "Archived (Private)" else "Public on Discover", color = TextPrimary)
                    }
                    Switch(checked = isPrivate, onCheckedChange = { isPrivate = it }, colors = SwitchDefaults.colors(checkedTrackColor = accent.primary))
                }
            }

            Button(
                onClick = {
                    onSave(caption, category, filterName, locationTag, audioTrack, hashtags, if (isPrivate) "PRIVATE" else "PUBLIC")
                    onDismiss()
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = accent.primary),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Save Changes", color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharePostBottomSheet(
    post: Post,
    onSendToCreator: (CreatorShowcase) -> Unit,
    onExternalShare: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(),
        containerColor = SurfaceDark,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Send to", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(ShowcaseData.showcaseCreators, key = { it.uid }) { creator ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(68.dp)
                            .clickable {
                                onSendToCreator(creator)
                                onDismiss()
                            }
                    ) {
                        VibeAvatar(avatarKey = creator.avatarKey, contentDescription = creator.displayName, size = 56.dp, ringGradient = true)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(creator.displayName.split(" ").first(), style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                    }
                }
            }
            HorizontalDivider(color = SurfaceGlassStroke)
            SheetOptionTile(
                icon = Icons.Rounded.Share,
                label = "Share to other apps (WhatsApp, Copy...)",
                onClick = { onDismiss(); onExternalShare() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionsBottomSheet(
    title: String,
    followingIds: Set<String>,
    onToggleFollow: (CreatorShowcase) -> Unit,
    onCreatorClick: (CreatorShowcase) -> Unit,
    onDismiss: () -> Unit
) {
    val accent = LocalVibeAccent.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        ShowcaseData.showcaseCreators.filter {
            query.isBlank() || it.displayName.contains(query, ignoreCase = true) || it.username.contains(query, ignoreCase = true)
        }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceDark,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 280.dp, max = 480.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search...", color = TextSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard,
                    focusedBorderColor = accent.primary,
                    unfocusedBorderColor = SurfaceGlassStroke,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.uid }) { creator ->
                    val isFollowing = followingIds.contains(creator.uid)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onDismiss()
                                onCreatorClick(creator)
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VibeAvatar(avatarKey = creator.avatarKey, contentDescription = creator.displayName, size = 46.dp, ringGradient = true)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(creator.displayName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("@${creator.username}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isFollowing) SurfaceCardElevated else accent.primary,
                            modifier = Modifier.clickable { onToggleFollow(creator) }
                        ) {
                            Text(
                                text = if (isFollowing) "Following" else "Follow",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoteEditorDialog(
    currentNote: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val accent = LocalVibeAccent.current
    var text by remember { mutableStateOf(currentNote) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceDark,
            border = BorderStroke(1.dp, SurfaceGlassStroke),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Share a Note", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Text("Visible to friends above your inbox (${text.length}/60)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(60) },
                    placeholder = { Text("What's on your mind?", color = TextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard,
                        focusedBorderColor = accent.primary,
                        unfocusedBorderColor = SurfaceGlassStroke,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (currentNote.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SurfaceCardElevated,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clickable { onSave(""); onDismiss() }
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text("Clear", color = HeartCrimson) }
                        }
                    }
                    Button(
                        onClick = { onSave(text); onDismiss() },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = accent.primary),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Text("Share", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun EnhancedStoryViewerDialog(
    stories: List<Story>,
    initialIndex: Int,
    onSendReply: (Story, String) -> Unit,
    onDismiss: () -> Unit
) {
    val safeStart = initialIndex.coerceIn(0, (stories.size - 1).coerceAtLeast(0))
    var currentIndex by remember { mutableIntStateOf(safeStart) }
    var replyText by remember { mutableStateOf("") }
    var reactionBurst by remember { mutableStateOf<String?>(null) }

    val story = stories.getOrNull(currentIndex) ?: run { onDismiss(); return }

    LaunchedEffect(currentIndex) {
        delay(5500L)
        if (currentIndex < stories.lastIndex) currentIndex++ else onDismiss()
    }

    LaunchedEffect(reactionBurst) {
        if (reactionBurst != null) {
            delay(900L)
            reactionBurst = null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
        ) {
            VibeMediaImage(
                mediaKey = story.mediaKey,
                contentDescription = story.caption,
                modifier = Modifier.fillMaxSize()
            )
            // Tap left/right zones for prev/next story
            Row(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f).fillMaxSize().clickable {
                    if (currentIndex > 0) currentIndex-- else onDismiss()
                })
                Box(modifier = Modifier.weight(1f).fillMaxSize().clickable {
                    if (currentIndex < stories.lastIndex) currentIndex++ else onDismiss()
                })
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.62f), Color.Transparent, Color.Black.copy(alpha = 0.8f))
                        )
                    )
            )

            // Floating emoji reaction burst
            if (reactionBurst != null) {
                Text(
                    text = reactionBurst.orEmpty(),
                    fontSize = 68.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 44.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    // Multi-segment progress indicator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        stories.indices.forEach { idx ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (idx <= currentIndex) Color.White else Color.White.copy(alpha = 0.35f))
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            VibeAvatar(avatarKey = story.authorAvatarKey, contentDescription = story.authorName, size = 40.dp, ringGradient = true)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(story.authorName, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                Text("@${story.authorUsername}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close story", tint = Color.White)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (story.caption.isNotBlank()) {
                        Surface(shape = RoundedCornerShape(18.dp), color = Color.Black.copy(alpha = 0.55f)) {
                            Text(story.caption, color = Color.White, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                        }
                    }
                    // Emoji quick reactions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf("❤️", "🔥", "😍", "👏", "😂").forEach { emoji ->
                            Text(
                                text = emoji,
                                fontSize = 26.sp,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        reactionBurst = emoji
                                        onSendReply(story, emoji)
                                    }
                                    .padding(8.dp)
                            )
                        }
                    }
                    // Quick DM reply input
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = replyText,
                            onValueChange = { replyText = it.take(200) },
                            placeholder = { Text("Send message...", color = Color.White.copy(alpha = 0.7f)) },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Black.copy(alpha = 0.48f),
                                unfocusedContainerColor = Color.Black.copy(alpha = 0.36f),
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.45f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (replyText.isNotBlank()) {
                                    onSendReply(story, replyText)
                                    replyText = ""
                                    reactionBurst = "Sent!"
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(LocalVibeAccent.current.primary)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send reply", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsMenuBottomSheet(
    languagePref: String,
    onOpenPreferences: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenArchive: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val isHindi = languagePref == "HI"
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(),
        containerColor = SurfaceDark,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isHindi) "सेटिंग्स और मेन्यू" else "Settings & Menu",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            SheetOptionTile(
                icon = Icons.Rounded.Palette,
                label = if (isHindi) "थीम, लेआउट और पसंद बदलें" else "Customize Theme & Layout",
                onClick = { onDismiss(); onOpenPreferences() }
            )
            SheetOptionTile(
                icon = Icons.Rounded.Bookmark,
                label = if (isHindi) "सेव किए गए पोस्ट" else "Saved Collection",
                onClick = { onDismiss(); onOpenSaved() }
            )
            SheetOptionTile(
                icon = Icons.Rounded.Archive,
                label = if (isHindi) "आर्काइव (प्राइवेट पोस्ट)" else "Archive (Private Posts)",
                onClick = { onDismiss(); onOpenArchive() }
            )
            SheetOptionTile(
                icon = Icons.Rounded.Language,
                label = if (isHindi) "भाषा: हिन्दी (English करें)" else "Language: English (Switch to हिन्दी)",
                onClick = { onToggleLanguage(); onDismiss() }
            )
            HorizontalDivider(color = SurfaceGlassStroke, modifier = Modifier.padding(vertical = 4.dp))
            SheetOptionTile(
                icon = Icons.AutoMirrored.Rounded.Logout,
                label = if (isHindi) "साइन आउट करें" else "Sign Out",
                tint = HeartCrimson,
                onClick = { onDismiss(); onSignOut() }
            )
        }
    }
}

@Composable
private fun SheetOptionTile(
    icon: ImageVector,
    label: String,
    tint: Color = TextPrimary,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium), color = tint)
        }
    }
}
