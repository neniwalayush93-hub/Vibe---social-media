package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AccentTheme(val label: String) {
    PURPLE("Royal Purple"),
    MAGENTA("Neon Orchid"),
    AMBER("Golden Dusk"),
    EMERALD("Mint Night"),
    CYAN("Electric Sky");

    companion object {
        fun safeValueOf(raw: String?): AccentTheme =
            entries.firstOrNull { it.name == raw } ?: PURPLE
    }
}

enum class FeedLayout(val label: String, val subtitle: String) {
    IMMERSIVE("Immersive", "Full-bleed vertical cards"),
    CLASSIC("Classic", "Instagram-style feed cards"),
    COMPACT("Grid", "2-column visual gallery");

    companion object {
        fun safeValueOf(raw: String?): FeedLayout =
            entries.firstOrNull { it.name == raw } ?: IMMERSIVE
    }
}

enum class MediaType(val label: String) {
    PHOTO("Photos"),
    VIDEO("Videos"),
    REEL("Reels"),
    LIVE("Live"),
    PREMIER("Premier");

    companion object {
        fun safeValueOf(raw: String?): MediaType =
            entries.firstOrNull { it.name == raw } ?: PHOTO
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val username: String = "",
    val bio: String = "",
    val location: String = "",
    val avatarKey: String = "cinema",
    val bannerKey: String = "royal_purple",
    val accentTheme: String = AccentTheme.PURPLE.name,
    val feedLayout: String = FeedLayout.IMMERSIVE.name,
    val visibility: String = "PUBLIC",
    val passions: List<String> = emptyList(),
    val socialInstagram: String = "",
    val socialTwitter: String = "",
    val socialWebsite: String = "",
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val likesCount: Long = 0L,
    val liveFlag: Boolean = false,
    val noteText: String = "",
    val languagePref: String = "EN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Post(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorUsername: String = "",
    val authorAvatarKey: String = "cinema",
    val caption: String = "",
    val mediaKey: String = "cinema",
    val mediaType: String = MediaType.PHOTO.name,
    val category: String = "Editorial",
    val filterName: String = "Original",
    val locationTag: String = "",
    val audioTrack: String = "",
    val visibility: String = "PUBLIC",
    val hashtags: List<String> = emptyList(),
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val sharesCount: Long = 0L,
    val viewsCount: Long = 0L,
    val showcaseFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Comment(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatarKey: String = "cinema",
    val text: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Story(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorUsername: String = "",
    val authorAvatarKey: String = "cinema",
    val mediaKey: String = "friends",
    val caption: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserInteraction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetId: String = "",
    val label: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "SYSTEM",
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Conversation(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val peerName: String = "",
    val peerHandle: String = "",
    val peerAvatarKey: String = "cinema",
    val lastMessage: String = "",
    val lastSenderId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectMessage(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class CreatorShowcase(
    val uid: String,
    val displayName: String,
    val username: String,
    val bio: String,
    val location: String,
    val avatarKey: String,
    val bannerKey: String,
    val followersCount: Long,
    val followingCount: Long,
    val likesCount: Long,
    val liveFlag: Boolean,
    val passions: List<String>
)

object ShowcaseData {
    val allPassions = listOf(
        "Music", "Movie", "Books", "Gaming",
        "Nature", "Adventure", "Wellness", "Design",
        "Tech", "Singing", "Cycling", "News",
        "Football", "Photography", "Travel", "Coffee"
    )

    val bannerPresets = listOf(
        "royal_purple" to "Royal Purple",
        "neon_pink" to "Neon Orchid",
        "sunset_amber" to "Sunset Amber",
        "ocean_cyan" to "Ocean Cyan",
        "midnight_emerald" to "Midnight Mint"
    )

    val mediaPresets = listOf(
        "cinema" to "Crimson Studio",
        "friends" to "Candlelight Duo",
        "night" to "City Bokeh",
        "campfire" to "Twilight Lake"
    )

    val photoFilters = listOf(
        "Original", "Moody", "Violet", "Warm", "Noir", "Cyber", "Golden", "Fade"
    )

    val audioTracks = listOf(
        "Original Audio",
        "Midnight Synth • Neon Pulse",
        "Lo-Fi Rain • Chill Vibes",
        "Golden Hour • Dusk Tape",
        "Velvet Drift • Studio Mix",
        "Acoustic Dusk • Live"
    )

    val trendingHashtags = listOf(
        "#cinema", "#portrait", "#streetwear", "#twilight", "#trending", "#vibes", "#live", "#studio"
    )

    val storyHighlights = listOf(
        Story(id = "hl_travel", authorId = "hl", authorName = "Travel", authorUsername = "highlights", authorAvatarKey = "campfire", mediaKey = "campfire", caption = "Twilight lake escape & campfire nights"),
        Story(id = "hl_studio", authorId = "hl", authorName = "Studio", authorUsername = "highlights", authorAvatarKey = "cinema", mediaKey = "cinema", caption = "Behind the scenes velvet lighting"),
        Story(id = "hl_reels", authorId = "hl", authorName = "Reels", authorUsername = "highlights", authorAvatarKey = "night", mediaKey = "night", caption = "Late-night street fashion edits"),
        Story(id = "hl_mood", authorId = "hl", authorName = "Mood", authorUsername = "highlights", authorAvatarKey = "friends", mediaKey = "friends", caption = "Warm candlelight memories")
    )

    val creatorNotes = mapOf(
        "creator_eleanor" to "Shooting at dusk",
        "creator_charlotte" to "New reel soon!",
        "creator_olivia" to "Tokyo nights",
        "creator_bessie" to "Live by the lake"
    )

    val showcaseCreators = listOf(
        CreatorShowcase(
            uid = "creator_eleanor",
            displayName = "Eleanor Rosie",
            username = "eleanor_rosie",
            bio = "Videomaker & visual photographer crafting moody evening stories.",
            location = "Barcelona, Spain",
            avatarKey = "cinema",
            bannerKey = "royal_purple",
            followersCount = 132000,
            followingCount = 120,
            likesCount = 2500000,
            liveFlag = false,
            passions = listOf("Music", "Movie", "Photography", "Design", "Travel", "Coffee")
        ),
        CreatorShowcase(
            uid = "creator_charlotte",
            displayName = "Charlotte Ava",
            username = "charlotte",
            bio = "Editorial portraits, cinema lighting & late-night creative reels.",
            location = "London, UK",
            avatarKey = "friends",
            bannerKey = "sunset_amber",
            followersCount = 84200,
            followingCount = 214,
            likesCount = 940000,
            liveFlag = false,
            passions = listOf("Movie", "Photography", "Books", "Wellness")
        ),
        CreatorShowcase(
            uid = "creator_olivia",
            displayName = "Olivia Kaira",
            username = "olivia_k",
            bio = "Street fashion frames & midnight bokeh diaries across neon cities.",
            location = "Tokyo, Japan",
            avatarKey = "night",
            bannerKey = "ocean_cyan",
            followersCount = 245000,
            followingCount = 98,
            likesCount = 3100000,
            liveFlag = true,
            passions = listOf("Design", "Travel", "Music", "Tech")
        ),
        CreatorShowcase(
            uid = "creator_bessie",
            displayName = "Bessie Cooper",
            username = "bessicop",
            bio = "Vision Day creator • Acoustic campfire sessions & outdoor reels.",
            location = "Mumbai, India",
            avatarKey = "campfire",
            bannerKey = "neon_pink",
            followersCount = 655000,
            followingCount = 121,
            likesCount = 4800000,
            liveFlag = true,
            passions = listOf("Adventure", "Nature", "Singing", "Camping")
        )
    )

    val showcaseStories = listOf(
        Story(
            id = "showcase_story_1",
            authorId = "creator_charlotte",
            authorName = "Lilly M",
            authorUsername = "lilly_m",
            authorAvatarKey = "cinema",
            mediaKey = "cinema",
            caption = "Backstage golden lighting before the shoot begins"
        ),
        Story(
            id = "showcase_story_2",
            authorId = "creator_eleanor",
            authorName = "Camila",
            authorUsername = "camila_r",
            authorAvatarKey = "friends",
            mediaKey = "friends",
            caption = "Warm candlelight coffee talk tonight"
        ),
        Story(
            id = "showcase_story_3",
            authorId = "creator_olivia",
            authorName = "Kim009",
            authorUsername = "kim009",
            authorAvatarKey = "night",
            mediaKey = "night",
            caption = "City lights hitting different after 10 PM"
        ),
        Story(
            id = "showcase_story_4",
            authorId = "creator_bessie",
            authorName = "Mark07",
            authorUsername = "mark07",
            authorAvatarKey = "campfire",
            mediaKey = "campfire",
            caption = "Live campfire reflections by the purple lake"
        )
    )

    val showcasePosts = listOf(
        Post(
            id = "showcase_post_1",
            authorId = "creator_charlotte",
            authorName = "Charlotte Ava",
            authorUsername = "charlotte",
            authorAvatarKey = "cinema",
            caption = "Dramatic crimson curtains and warm golden tungsten light on set tonight.",
            mediaKey = "cinema",
            mediaType = MediaType.VIDEO.name,
            category = "Editorial",
            hashtags = listOf("cinema", "portrait", "studio"),
            likesCount = 23500,
            commentsCount = 1300,
            sharesCount = 358,
            viewsCount = 142000,
            showcaseFlag = true
        ),
        Post(
            id = "showcase_post_2",
            authorId = "creator_eleanor",
            authorName = "Eleanor Rosie",
            authorUsername = "eleanor_rosie",
            authorAvatarKey = "friends",
            caption = "Candlelit evening conversations that turn into lifelong creative projects.",
            mediaKey = "friends",
            mediaType = MediaType.PHOTO.name,
            category = "Lifestyle",
            hashtags = listOf("friends", "warmth", "vibes"),
            likesCount = 18900,
            commentsCount = 612,
            sharesCount = 125,
            viewsCount = 98400,
            showcaseFlag = true
        ),
        Post(
            id = "showcase_post_3",
            authorId = "creator_bessie",
            authorName = "Bessie Cooper",
            authorUsername = "bessicop",
            authorAvatarKey = "campfire",
            caption = "Quiet twilight lake session live right now — pull up a chair by the fire.",
            mediaKey = "campfire",
            mediaType = MediaType.LIVE.name,
            category = "Nature",
            hashtags = listOf("live", "campfire", "twilight"),
            likesCount = 3580,
            commentsCount = 120,
            sharesCount = 94,
            viewsCount = 1200,
            showcaseFlag = true
        ),
        Post(
            id = "showcase_post_4",
            authorId = "creator_olivia",
            authorName = "Olivia Kaira",
            authorUsername = "olivia_k",
            authorAvatarKey = "night",
            caption = "Midnight street frame with neon bokeh and leather jacket aesthetics.",
            mediaKey = "night",
            mediaType = MediaType.REEL.name,
            category = "Fashion",
            hashtags = listOf("trending", "streetwear", "night"),
            likesCount = 23500,
            commentsCount = 3000,
            sharesCount = 358,
            viewsCount = 215000,
            showcaseFlag = true
        ),
        Post(
            id = "showcase_post_5",
            authorId = "creator_eleanor",
            authorName = "Eleanor Rosie",
            authorUsername = "eleanor_rosie",
            authorAvatarKey = "cinema",
            caption = "Premiering our short visual film behind the curtain this weekend.",
            mediaKey = "cinema",
            mediaType = MediaType.PREMIER.name,
            category = "Cinema",
            hashtags = listOf("premier", "filmmaking", "art"),
            likesCount = 1125,
            commentsCount = 86,
            sharesCount = 42,
            viewsCount = 1800,
            showcaseFlag = true
        )
    )
}
