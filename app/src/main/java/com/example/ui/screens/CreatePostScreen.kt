package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import com.example.data.MediaType
import com.example.data.ShowcaseData
import com.example.ui.components.MediaBadgeChip
import com.example.ui.components.VibeMediaImage
import com.example.ui.theme.LocalVibeAccent
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceGlassStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ambientScreenBrush

@Composable
fun CreatePostScreen(
    isPublishing: Boolean,
    initialStoryMode: Boolean = false,
    onPublishPost: (
        caption: String,
        mediaKey: String,
        mediaType: MediaType,
        category: String,
        hashtags: String,
        visibility: String,
        filterName: String,
        locationTag: String,
        audioTrack: String
    ) -> Unit,
    onPublishStory: (mediaKey: String, caption: String, visibility: String) -> Unit
) {
    val accent = LocalVibeAccent.current
    var mode by remember(initialStoryMode) { mutableStateOf(if (initialStoryMode) "Story" else "Post") }
    var mediaKey by remember { mutableStateOf("cinema") }
    var filterName by remember { mutableStateOf("Original") }
    var locationTag by remember { mutableStateOf("") }
    var audioTrack by remember { mutableStateOf("Original Audio") }
    var caption by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Editorial") }
    var hashtags by remember { mutableStateOf("vibes, darkmood") }
    var isPrivate by remember { mutableStateOf(false) }

    val modes = listOf("Post", "Reel", "Story", "Live", "Premier")
    val categories = listOf("Editorial", "Lifestyle", "Fashion", "Nature", "Cinema", "Music", "Travel")

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) mediaKey = uri.toString()
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = SurfaceCard,
        unfocusedContainerColor = SurfaceCard,
        focusedBorderColor = accent.primary,
        unfocusedBorderColor = SurfaceGlassStroke,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientScreenBrush(accent.glow))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Create $mode",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(modes) { item ->
                val active = mode == item
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) accent.primary else SurfaceCard,
                    border = BorderStroke(1.dp, if (active) accent.primary else SurfaceGlassStroke),
                    modifier = Modifier.testTag("create_mode_${item.lowercase()}").clickable { mode = item }
                ) {
                    Text(item, style = MaterialTheme.typography.labelLarge, color = if (active) Color.White else TextSecondary, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                }
            }
        }

        // Live filtered preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .aspectRatio(if (mode == "Story") 0.85f else 1.05f)
                .clip(RoundedCornerShape(26.dp))
                .background(SurfaceCard)
        ) {
            VibeMediaImage(
                mediaKey = mediaKey,
                contentDescription = "Preview",
                filterName = filterName,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))))
            )
            MediaBadgeChip(label = "$mode • $filterName", isLive = mode == "Live", modifier = Modifier.align(Alignment.TopStart).padding(14.dp))
            if (caption.isNotBlank()) {
                Text(caption, style = MaterialTheme.typography.bodyMedium, color = Color.White, maxLines = 2, modifier = Modifier.align(Alignment.BottomStart).padding(16.dp))
            }
        }

        // Live Photo Filters Bar (real ColorMatrix preview!)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Filters", style = MaterialTheme.typography.labelMedium, color = TextSecondary, modifier = Modifier.padding(horizontal = 20.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(ShowcaseData.photoFilters) { f ->
                    val active = filterName == f
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { filterName = f }) {
                        VibeMediaImage(
                            mediaKey = mediaKey,
                            contentDescription = f,
                            filterName = f,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .then(if (active) Modifier.border(2.5.dp, accent.primary, RoundedCornerShape(14.dp)) else Modifier)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(f, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else TextSecondary)
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, accent.primary.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_gallery_photo_button")
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = accent.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Choose from Gallery", color = TextPrimary)
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ShowcaseData.mediaPresets) { (key, label) ->
                    val selected = mediaKey == key
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { mediaKey = key }) {
                        VibeMediaImage(
                            mediaKey = key,
                            contentDescription = label,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .then(if (selected) Modifier.border(2.5.dp, accent.primary, RoundedCornerShape(16.dp)) else Modifier)
                        )
                        Text(label.split(" ").first(), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it.take(if (mode == "Story") 200 else 500) },
                label = { Text("Caption") },
                placeholder = { Text("Share the story behind this shot...", color = TextSecondary) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(18.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth().testTag("create_caption_input")
            )

            if (mode != "Story") {
                OutlinedTextField(
                    value = locationTag,
                    onValueChange = { locationTag = it.take(60) },
                    label = { Text("Add Location") },
                    leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = accent.primary) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = accent.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Music / Audio", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ShowcaseData.audioTracks) { track ->
                        val active = audioTrack == track
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) accent.primary.copy(alpha = 0.28f) else SurfaceCard,
                            border = BorderStroke(1.dp, if (active) accent.primary else SurfaceGlassStroke),
                            modifier = Modifier.clickable { audioTrack = track }
                        ) {
                            Text(track, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else TextSecondary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                    }
                }

                Text("Category", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        val active = category == cat
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) accent.primary.copy(alpha = 0.28f) else SurfaceCard,
                            border = BorderStroke(1.dp, if (active) accent.primary else SurfaceGlassStroke),
                            modifier = Modifier.clickable { category = cat }
                        ) {
                            Text(cat, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else TextSecondary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = hashtags,
                    onValueChange = { hashtags = it.take(120) },
                    label = { Text("Hashtags (comma separated)") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Surface(shape = RoundedCornerShape(16.dp), color = SurfaceCard, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (isPrivate) Icons.Rounded.Lock else Icons.Rounded.Public, contentDescription = null, tint = accent.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(if (isPrivate) "Archived (Private)" else "Public on Discover", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                    Switch(checked = isPrivate, onCheckedChange = { isPrivate = it }, colors = SwitchDefaults.colors(checkedTrackColor = accent.primary))
                }
            }

            Button(
                onClick = {
                    val vis = if (isPrivate) "PRIVATE" else "PUBLIC"
                    if (mode == "Story") {
                        onPublishStory(mediaKey, caption, vis)
                    } else {
                        val mType = when (mode) {
                            "Reel" -> MediaType.REEL
                            "Live" -> MediaType.LIVE
                            "Premier" -> MediaType.PREMIER
                            else -> MediaType.PHOTO
                        }
                        onPublishPost(caption, mediaKey, mType, category, hashtags, vis, filterName, locationTag, audioTrack)
                    }
                },
                enabled = !isPublishing,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = accent.primary),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("publish_button")
            ) {
                if (isPublishing) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("Publish $mode", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
        }
    }
}
