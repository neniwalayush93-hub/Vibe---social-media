package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.LiveBadgePurple
import com.example.ui.theme.LocalVibeAccent
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.SurfaceGlassStroke
import com.example.ui.theme.TextPrimary

fun resolveMediaModel(mediaKey: String): Any = when (mediaKey) {
    "cinema" -> R.drawable.img_feed_cinema_1798528796728
    "night" -> R.drawable.img_feed_night_1798528797312
    "campfire" -> R.drawable.img_live_campfire_1798528797510
    "friends" -> R.drawable.img_feed_friends_1798528798110
    else -> if (mediaKey.startsWith("content://") || mediaKey.startsWith("http")) {
        mediaKey
    } else {
        R.drawable.img_feed_cinema_1798528796728
    }
}

fun formatCompactCount(count: Long): String = when {
    count >= 1_000_000L -> {
        val m = count / 100_000L
        "${m / 10}.${m % 10}M".replace(".0M", "M")
    }
    count >= 1_000L -> {
        val k = count / 100L
        "${k / 10}.${k % 10}k".replace(".0k", "k")
    }
    else -> count.toString()
}

fun colorFilterForName(filterName: String): ColorFilter? = when (filterName) {
    "Moody" -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.72f) })
    "Violet" -> ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                1.05f, 0f, 0.12f, 0f, 0f,
                0f, 0.88f, 0.1f, 0f, 0f,
                0.15f, 0.05f, 1.25f, 0f, 10f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )
    "Warm" -> ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                1.18f, 0f, 0f, 0f, 8f,
                0f, 1.04f, 0f, 0f, 2f,
                0f, 0f, 0.82f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )
    "Noir" -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    "Cyber" -> ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                0.95f, 0f, 0.25f, 0f, 0f,
                0f, 1.12f, 0.18f, 0f, 0f,
                0.1f, 0.15f, 1.3f, 0f, 8f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )
    "Golden" -> ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                1.25f, 0.05f, 0f, 0f, 12f,
                0f, 1.1f, 0f, 0f, 6f,
                0f, 0f, 0.72f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )
    "Fade" -> ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                0.88f, 0f, 0f, 0f, 22f,
                0f, 0.88f, 0f, 0f, 20f,
                0f, 0f, 0.92f, 0f, 26f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )
    else -> null
}

@Composable
fun VibeMediaImage(
    mediaKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    filterName: String = "Original"
) {
    val model = resolveMediaModel(mediaKey)
    val previewPainter = if (LocalInspectionMode.current && model is Int) {
        painterResource(id = model)
    } else {
        null
    }
    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = painterResource(id = R.drawable.img_feed_cinema_1798528796728),
        modifier = modifier,
        contentScale = contentScale,
        colorFilter = colorFilterForName(filterName)
    )
}

@Composable
fun VibeAvatar(
    avatarKey: String,
    contentDescription: String?,
    size: Dp = 44.dp,
    ringGradient: Boolean = false,
    showLiveBadge: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val accent = LocalVibeAccent.current
    val outerModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(modifier = outerModifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .then(
                    if (ringGradient) {
                        Modifier.border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(accent.primary, accent.secondary, Color(0xFFFDBA74))),
                            shape = CircleShape
                        )
                    } else {
                        Modifier.border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                    }
                )
                .padding(if (ringGradient) 3.dp else 0.dp)
                .clip(CircleShape)
        ) {
            VibeMediaImage(
                mediaKey = avatarKey,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (showLiveBadge) {
            Surface(
                shape = RoundedCornerShape(50),
                color = LiveBadgePurple,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(top = size - 10.dp)
            ) {
                Text(
                    text = "LIVE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
fun GlassCircleIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    showBadge: Boolean = false,
    testTag: String? = null
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                shape = CircleShape,
                color = SurfaceGlass,
                border = BorderStroke(1.dp, SurfaceGlassStroke),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = contentDescription,
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (showBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(HeartCrimson)
                        .border(1.dp, Color(0xFF140D2C), CircleShape)
                )
            }
        }
    }
}

@Composable
fun MediaBadgeChip(
    label: String,
    isLive: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isLive) LiveBadgePurple else Color.Black.copy(alpha = 0.58f),
        border = if (!isLive) BorderStroke(0.5.dp, Color.White.copy(alpha = 0.25f)) else null,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLive) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )
        }
    }
}
