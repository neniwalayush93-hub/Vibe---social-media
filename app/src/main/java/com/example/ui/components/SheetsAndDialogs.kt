package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AccentTheme
import com.example.data.Comment
import com.example.data.FeedLayout
import com.example.data.NotificationItem
import com.example.data.Post
import com.example.data.ShowcaseData
import com.example.data.Story
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.theme.LocalVibeAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceGlassStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.accentPaletteFor
import com.example.ui.theme.bannerBrush

@Composable
private fun darkTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = LocalVibeAccent.current.primary,
    unfocusedBorderColor = SurfaceGlassStroke,
    focusedContainerColor = SurfaceCard,
    unfocusedContainerColor = SurfaceCard,
    focusedLabelColor = LocalVibeAccent.current.primary,
    unfocusedLabelColor = TextSecondary
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PreferencesBottomSheet(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (AccentTheme, FeedLayout, String, String, List<String>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTheme by remember { mutableStateOf(AccentTheme.safeValueOf(profile.accentTheme)) }
    var selectedLayout by remember { mutableStateOf(FeedLayout.safeValueOf(profile.feedLayout)) }
    var selectedBanner by remember { mutableStateOf(profile.bannerKey.ifBlank { "royal_purple" }) }
    var isPrivate by remember { mutableStateOf(profile.visibility == "PRIVATE") }
    val selectedPassions = remember {
        mutableStateListOf<String>().apply { addAll(profile.passions) }
    }
    val accent = LocalVibeAccent.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceDark,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Customize Vibe", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            // Live Accent Theme Selector
            Text("Accent Theme", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(AccentTheme.entries) { theme ->
                    val palette = accentPaletteFor(theme)
                    val isSelected = selectedTheme == theme
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) palette.primary.copy(alpha = 0.22f) else SurfaceCard,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) palette.primary else SurfaceGlassStroke
                        ),
                        modifier = Modifier
                            .testTag("theme_${theme.name.lowercase()}")
                            .clickable { selectedTheme = theme }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(palette.primary, palette.secondary)))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(theme.label, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                    }
                }
            }

            // Feed Layout Selector
            Text("Feed Layout", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FeedLayout.entries.forEach { layout ->
                    val isSelected = selectedLayout == layout
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) accent.primary.copy(alpha = 0.22f) else SurfaceCard,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) accent.primary else SurfaceGlassStroke
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("layout_${layout.name.lowercase()}")
                            .clickable { selectedLayout = layout }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(layout.label, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Text(
                                text = when (layout) {
                                    FeedLayout.IMMERSIVE -> "Full card"
                                    FeedLayout.CLASSIC -> "Classic"
                                    FeedLayout.COMPACT -> "2-col grid"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Profile Banner Gradient
            Text("Profile Banner", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ShowcaseData.bannerPresets) { (key, label) ->
                    val isSelected = selectedBanner == key
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { selectedBanner = key }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 72.dp, height = 40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bannerBrush(key, accent.primary, accent.secondary))
                                .then(
                                    if (isSelected) Modifier.border(2.dp, Color.White, RoundedCornerShape(12.dp))
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(label.split(" ").first(), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }

            // Passion / Interest Chips
            Text("Your Passions (${selectedPassions.size}/16)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShowcaseData.allPassions.forEach { passion ->
                    val active = selectedPassions.contains(passion)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) accent.primary.copy(alpha = 0.3f) else SurfaceCard,
                        border = BorderStroke(1.dp, if (active) accent.primary else SurfaceGlassStroke),
                        modifier = Modifier.clickable {
                            if (active) selectedPassions.remove(passion)
                            else if (selectedPassions.size < 16) selectedPassions.add(passion)
                        }
                    ) {
                        Text(
                            text = passion,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) Color.White else TextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Privacy Toggle
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (isPrivate) Icons.Rounded.Lock else Icons.Rounded.Public,
                            contentDescription = null,
                            tint = accent.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Private Profile", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Hide profile from public search", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    Switch(
                        checked = isPrivate,
                        onCheckedChange = { isPrivate = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = accent.primary)
                    )
                }
            }

            Button(
                onClick = {
                    onSave(
                        selectedTheme,
                        selectedLayout,
                        selectedBanner,
                        if (isPrivate) "PRIVATE" else "PUBLIC",
                        selectedPassions.toList()
                    )
                    onDismiss()
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = accent.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_preferences_button")
            ) {
                Text("Save Preferences", style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileBottomSheet(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var displayName by remember { mutableStateOf(profile.displayName) }
    var username by remember { mutableStateOf(profile.username) }
    var bio by remember { mutableStateOf(profile.bio) }
    var location by remember { mutableStateOf(profile.location) }
    var avatarKey by remember { mutableStateOf(profile.avatarKey.ifBlank { "cinema" }) }
    var instagram by remember { mutableStateOf(profile.socialInstagram) }
    var twitter by remember { mutableStateOf(profile.socialTwitter) }
    var website by remember { mutableStateOf(profile.socialWebsite) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            avatarKey = uri.toString()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
            Text("Edit Profile", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                VibeAvatar(avatarKey = avatarKey, contentDescription = "Avatar", size = 64.dp, ringGradient = true)
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, SurfaceGlassStroke)
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Change Photo")
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ShowcaseData.mediaPresets) { (key, label) ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (avatarKey == key) LocalVibeAccent.current.primary.copy(alpha = 0.25f) else SurfaceCard,
                        border = BorderStroke(1.dp, if (avatarKey == key) LocalVibeAccent.current.primary else SurfaceGlassStroke),
                        modifier = Modifier.clickable { avatarKey = key }
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    }
                }
            }

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(50) },
                label = { Text("Display Name") },
                singleLine = true,
                colors = darkTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = username,
                onValueChange = { username = it.take(30) },
                label = { Text("Username") },
                prefix = { Text("@", color = TextSecondary) },
                singleLine = true,
                colors = darkTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(200) },
                label = { Text("Bio") },
                maxLines = 3,
                colors = darkTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it.take(80) },
                label = { Text("Location") },
                singleLine = true,
                colors = darkTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = instagram,
                onValueChange = { instagram = it.take(80) },
                label = { Text("Instagram Handle") },
                singleLine = true,
                colors = darkTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = twitter,
                onValueChange = { twitter = it.take(80) },
                label = { Text("X / Twitter Handle") },
                singleLine = true,
                colors = darkTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = website,
                onValueChange = { website = it.take(120) },
                label = { Text("Website") },
                singleLine = true,
                colors = darkTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    onSave(displayName, username, bio, location, avatarKey, instagram, twitter, website)
                    onDismiss()
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = LocalVibeAccent.current.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_profile_button")
            ) {
                Text("Save Profile", style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    post: Post,
    currentUserId: String,
    commentsState: UiState<List<Comment>>,
    onDismiss: () -> Unit,
    onSendComment: (String) -> Unit,
    onDeleteComment: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var inputText by remember { mutableStateOf("") }
    val accent = LocalVibeAccent.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceDark,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 520.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Text("Comments (${post.commentsCount})", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = SurfaceGlassStroke)
            Spacer(modifier = Modifier.height(12.dp))

            Box(modifier = Modifier.weight(1f)) {
                when (commentsState) {
                    is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = accent.primary)
                    }
                    is UiState.Error -> Text(commentsState.message, color = TextSecondary)
                    is UiState.Success -> {
                        if (commentsState.data.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Be the first to drop a comment!", color = TextSecondary)
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(commentsState.data, key = { it.id }) { comment ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        VibeAvatar(
                                            avatarKey = comment.authorAvatarKey,
                                            contentDescription = comment.authorName,
                                            size = 36.dp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = comment.authorName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = comment.text,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextSecondary
                                            )
                                        }
                                        if (comment.authorId == currentUserId) {
                                            IconButton(onClick = { onDeleteComment(comment.id) }) {
                                                Icon(
                                                    Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Delete comment",
                                                    tint = TextSecondary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it.take(300) },
                    placeholder = { Text("Add a comment...", color = TextSecondary) },
                    singleLine = true,
                    colors = darkTextFieldColors(),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onSendComment(inputText)
                            inputText = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(accent.primary)
                        .testTag("send_comment_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send comment", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun StoryViewerDialog(
    story: Story,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
                .clickable(onClick = onDismiss)
        ) {
            VibeMediaImage(
                mediaKey = story.mediaKey,
                contentDescription = story.caption,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent, Color.Black.copy(alpha = 0.72f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 48.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.35f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(3.dp)
                                .background(Color.White)
                        )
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
                if (story.caption.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = story.caption,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsBottomSheet(
    state: UiState<List<NotificationItem>>,
    onMarkRead: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceDark,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 240.dp, max = 460.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text("Activity", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            when (state) {
                is UiState.Loading -> Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LocalVibeAccent.current.primary)
                }
                is UiState.Error -> Text(state.message, color = TextSecondary)
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        Text("You're all caught up!", color = TextSecondary)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(state.data, key = { it.id }) { item ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (item.readFlag) SurfaceCard else SurfaceCardElevated,
                                    border = if (!item.readFlag) BorderStroke(1.dp, LocalVibeAccent.current.primary.copy(alpha = 0.5f)) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { if (!item.readFlag) onMarkRead(item.id) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.Notifications,
                                            contentDescription = null,
                                            tint = if (item.readFlag) TextSecondary else LocalVibeAccent.current.primary
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(item.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                            Text(item.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickMenuBottomSheet(
    onOpenPreferences: () -> Unit,
    onOpenSaved: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
            Text("Vibe Menu", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            MenuActionRow(Icons.Rounded.Palette, "Customize Theme & Layout") {
                onDismiss()
                onOpenPreferences()
            }
            MenuActionRow(Icons.Rounded.Bookmark, "Saved Collection") {
                onDismiss()
                onOpenSaved()
            }
            HorizontalDivider(color = SurfaceGlassStroke, modifier = Modifier.padding(vertical = 4.dp))
            MenuActionRow(Icons.AutoMirrored.Rounded.Logout, "Sign Out", tint = Color(0xFFFF6B86)) {
                onDismiss()
                onSignOut()
            }
        }
    }
}

@Composable
private fun MenuActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
