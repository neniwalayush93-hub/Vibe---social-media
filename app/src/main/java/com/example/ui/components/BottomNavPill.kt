package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalVibeAccent
import com.example.ui.theme.NavPillBg
import com.example.ui.theme.TextSecondary

object VibeRoutes {
    const val DISCOVER = "discover"
    const val REELS = "reels"
    const val SEARCH = "search"
    const val CREATE = "create"
    const val MESSAGES = "messages"
    const val PROFILE = "profile"
    const val CHAT = "chat"
    const val CREATOR_PROFILE = "creator_profile"
}

@Composable
fun FloatingBottomNavPill(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalVibeAccent.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = NavPillBg,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            shadowElevation = 14.dp,
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .height(62.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavPillIcon(
                    selected = currentRoute == VibeRoutes.DISCOVER,
                    activeIcon = Icons.Rounded.Home,
                    inactiveIcon = Icons.Outlined.Home,
                    contentDescription = "Discover",
                    testTag = "nav_discover",
                    onClick = { onNavigate(VibeRoutes.DISCOVER) }
                )
                NavPillIcon(
                    selected = currentRoute == VibeRoutes.SEARCH,
                    activeIcon = Icons.Rounded.Search,
                    inactiveIcon = Icons.Outlined.Search,
                    contentDescription = "Search",
                    testTag = "nav_search",
                    onClick = { onNavigate(VibeRoutes.SEARCH) }
                )

                // Signature glowing raised center + button from Screenshot #1
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(
                            elevation = 10.dp,
                            shape = CircleShape,
                            ambientColor = accent.primary,
                            spotColor = accent.primary
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(accent.primary, accent.secondary))
                        )
                        .testTag("nav_create")
                        .clickable { onNavigate(VibeRoutes.CREATE) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Create post or story",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                NavPillIcon(
                    selected = currentRoute == VibeRoutes.MESSAGES || currentRoute == VibeRoutes.CHAT,
                    activeIcon = Icons.Rounded.ChatBubble,
                    inactiveIcon = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Messages",
                    testTag = "nav_messages",
                    onClick = { onNavigate(VibeRoutes.MESSAGES) }
                )
                NavPillIcon(
                    selected = currentRoute == VibeRoutes.PROFILE || currentRoute == VibeRoutes.CREATOR_PROFILE,
                    activeIcon = Icons.Rounded.Person,
                    inactiveIcon = Icons.Outlined.PersonOutline,
                    contentDescription = "Profile",
                    testTag = "nav_profile",
                    onClick = { onNavigate(VibeRoutes.PROFILE) }
                )
            }
        }
    }
}

@Composable
private fun NavPillIcon(
    selected: Boolean,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    val accent = LocalVibeAccent.current
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Icon(
            imageVector = if (selected) activeIcon else inactiveIcon,
            contentDescription = contentDescription,
            tint = if (selected) Color.White else TextSecondary,
            modifier = Modifier
                .size(24.dp)
                .then(
                    if (selected) Modifier.shadow(4.dp, CircleShape, spotColor = accent.primary)
                    else Modifier
                )
        )
    }
}
