package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Conversation
import com.example.data.CreatorShowcase
import com.example.data.DirectMessage
import com.example.data.ShowcaseData
import com.example.data.UiState
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.VibeAvatar
import com.example.ui.theme.LocalVibeAccent
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.SurfaceGlassStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ambientScreenBrush

@Composable
fun MessagesInboxScreen(
    conversationsState: UiState<List<Conversation>>,
    currentUserNote: String = "",
    currentUserAvatar: String = "cinema",
    isHindi: Boolean = false,
    onEditNote: () -> Unit = {},
    onOpenCreatorChat: (CreatorShowcase) -> Unit,
    onOpenConversation: (Conversation) -> Unit
) {
    val accent = LocalVibeAccent.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientScreenBrush(accent.glow))
            .statusBarsPadding()
    ) {
        Text(
            text = if (isHindi) "मैसेज" else "Messages",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "active_creators") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isHindi) "नोट्स और क्रिएटर्स" else "Notes & Creators",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Own Instagram Note bubble
                        item(key = "my_note") {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(74.dp)
                                    .clickable(onClick = onEditNote)
                                    .testTag("edit_my_note_button")
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SurfaceCardElevated,
                                    border = BorderStroke(1.dp, SurfaceGlassStroke),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                ) {
                                    Text(
                                        text = currentUserNote.ifBlank { if (isHindi) "नोट..." else "Note..." },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (currentUserNote.isBlank()) TextSecondary else TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    VibeAvatar(
                                        avatarKey = currentUserAvatar,
                                        contentDescription = if (isHindi) "आपका नोट" else "Your note",
                                        size = 56.dp,
                                        ringGradient = currentUserNote.isNotBlank()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(accent.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = if (isHindi) "नोट जोड़ें" else "Add note",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isHindi) "आपका नोट" else "Your Note",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        items(ShowcaseData.showcaseCreators, key = { it.uid }) { creator ->
                            val note = ShowcaseData.creatorNotes[creator.uid]
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(74.dp)
                                    .clickable { onOpenCreatorChat(creator) }
                            ) {
                                if (!note.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = SurfaceCardElevated,
                                        border = BorderStroke(1.dp, accent.primary.copy(alpha = 0.4f)),
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    ) {
                                        Text(
                                            text = note,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(26.dp))
                                }
                                VibeAvatar(
                                    avatarKey = creator.avatarKey,
                                    contentDescription = creator.displayName,
                                    size = 56.dp,
                                    ringGradient = true,
                                    showLiveBadge = creator.liveFlag
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = creator.displayName.split(" ").first(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = if (isHindi) "इनबॉक्स" else "Inbox",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }

            when (conversationsState) {
                is UiState.Loading -> {
                    item {
                        Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = accent.primary)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(conversationsState.message, color = TextSecondary, modifier = Modifier.padding(horizontal = 20.dp))
                    }
                }
                is UiState.Success -> {
                    if (conversationsState.data.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = SurfaceCard,
                                border = BorderStroke(1.dp, SurfaceGlassStroke),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = accent.primary, modifier = Modifier.size(36.dp))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        if (isHindi) "आपका इनबॉक्स खाली है" else "Your inbox is quiet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        if (isHindi) "मैसेज भेजने के लिए ऊपर किसी भी क्रिएटर पर टैप करें।" else "Tap any creator above to send a direct message.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        items(conversationsState.data, key = { it.id }) { conv ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = SurfaceCard,
                                border = BorderStroke(1.dp, SurfaceGlassStroke),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                                    .clickable { onOpenConversation(conv) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    VibeAvatar(avatarKey = conv.peerAvatarKey, contentDescription = conv.peerName, size = 48.dp, ringGradient = true)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(conv.peerName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text(
                                            text = conv.lastMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text("@${conv.peerHandle}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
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
fun ChatThreadScreen(
    peerName: String,
    peerHandle: String,
    peerAvatarKey: String,
    currentUserId: String,
    messagesState: UiState<List<DirectMessage>>,
    isHindi: Boolean = false,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val accent = LocalVibeAccent.current
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientScreenBrush(accent.glow))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCircleIconButton(
                onClick = onBack,
                contentDescription = "Back",
                icon = Icons.Rounded.ArrowBackIosNew
            )
            Spacer(modifier = Modifier.width(6.dp))
            VibeAvatar(avatarKey = peerAvatarKey, contentDescription = peerName, size = 40.dp, ringGradient = true)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(peerName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text("@$peerHandle", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (messagesState) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Say hi to $peerName!", color = TextSecondary)
                }
                is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(messagesState.message, color = TextSecondary)
                }
                is UiState.Success -> {
                    if (messagesState.data.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Start your conversation with $peerName", color = TextSecondary)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(messagesState.data, key = { it.id }) { msg ->
                                val isMine = msg.senderId == currentUserId
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(
                                            topStart = 18.dp,
                                            topEnd = 18.dp,
                                            bottomStart = if (isMine) 18.dp else 4.dp,
                                            bottomEnd = if (isMine) 4.dp else 18.dp
                                        ),
                                        color = if (isMine) accent.primary else SurfaceCardElevated,
                                        modifier = Modifier.widthIn(max = 280.dp)
                                    ) {
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick emoji reaction bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("❤️", "🔥", "😍", "👍", "😂").forEach { emoji ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, SurfaceGlassStroke),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSendMessage(emoji) }
                        .testTag("chat_quick_emoji_$emoji")
                ) {
                    Text(
                        text = emoji,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it.take(500) },
                placeholder = {
                    Text(
                        if (isHindi) "$peerName को मैसेज लिखें..." else "Message $peerName...",
                        color = TextSecondary
                    )
                },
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
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_message_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSendMessage(draft)
                        draft = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.primary)
                    .testTag("chat_send_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}
