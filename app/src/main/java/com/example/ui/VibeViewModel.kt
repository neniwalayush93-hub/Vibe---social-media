package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccentTheme
import com.example.data.Comment
import com.example.data.Conversation
import com.example.data.DirectMessage
import com.example.data.FeedLayout
import com.example.data.MediaType
import com.example.data.NotificationItem
import com.example.data.Post
import com.example.data.ShowcaseData
import com.example.data.Story
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VibeRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VibeViewModel(
    private val repository: VibeRepository,
    val currentUserId: String,
    private val initialDisplayName: String,
    initialPhotoUrl: String?
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isPublishing = MutableStateFlow(false)
    val isPublishing: StateFlow<Boolean> = _isPublishing.asStateFlow()

    private val _activeCommentsPost = MutableStateFlow<Post?>(null)
    val activeCommentsPost: StateFlow<Post?> = _activeCommentsPost.asStateFlow()

    private val _activeComments = MutableStateFlow<UiState<List<Comment>>>(UiState.Loading)
    val activeComments: StateFlow<UiState<List<Comment>>> = _activeComments.asStateFlow()

    private val _activeMessages = MutableStateFlow<UiState<List<DirectMessage>>>(UiState.Loading)
    val activeMessages: StateFlow<UiState<List<DirectMessage>>> = _activeMessages.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedMediaFilter = MutableStateFlow("All")
    val selectedMediaFilter: StateFlow<String> = _selectedMediaFilter.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, initialDisplayName, initialPhotoUrl)
                .onFailure { _toastMessage.value = "Could not sync profile right now." }
        }
    }

    private fun <T> unwrapAndCatch(tag: String, fallbackMessage: String, flow: kotlinx.coroutines.flow.Flow<T>): StateFlow<UiState<T>> =
        flow.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "$tag stream error", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: fallbackMessage))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile>> { prof ->
                UiState.Success(
                    prof ?: UserProfile(
                        userId = currentUserId,
                        displayName = initialDisplayName.ifBlank { "Vibe Creator" },
                        username = initialDisplayName.lowercase().replace(Regex("[^a-z0-9_]"), "_").ifBlank { "vibe_user" },
                        bio = "Visual creator • Exploring reels, stories & moody frames",
                        location = "Mumbai, India",
                        avatarKey = initialPhotoUrl ?: "cinema",
                        bannerKey = "royal_purple",
                        accentTheme = AccentTheme.PURPLE.name,
                        feedLayout = FeedLayout.IMMERSIVE.name,
                        passions = listOf("Music", "Photography", "Design", "Travel", "Movie", "Tech"),
                        followersCount = 128L,
                        followingCount = 24L,
                        likesCount = 540L
                    )
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Profile error", firestoreError ?: error)
                emit(UiState.Error((firestoreError ?: error).localizedMessage ?: "Failed to load profile"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val feedPostsState: StateFlow<UiState<List<Post>>> =
        combine(
            repository.observePublicPosts(currentUserId),
            repository.observeMyPosts(currentUserId)
        ) { publicPosts, myPosts ->
            val combined = (myPosts + publicPosts).distinctBy { it.id }
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
            combined + ShowcaseData.showcasePosts
        }
            .let { unwrapAndCatch("Feed", "Unable to load posts", it) }

    val myPostsState: StateFlow<UiState<List<Post>>> =
        repository.observeMyPosts(currentUserId)
            .map { myPosts ->
                if (myPosts.isEmpty()) ShowcaseData.showcasePosts.take(4) else myPosts
            }
            .let { unwrapAndCatch("MyPosts", "Unable to load your posts", it) }

    val storiesState: StateFlow<UiState<List<Story>>> =
        repository.observePublicStories(currentUserId)
            .map { live -> live + ShowcaseData.showcaseStories }
            .let { unwrapAndCatch("Stories", "Unable to load stories", it) }

    val likedIds: StateFlow<Set<String>> =
        repository.observeInteractionIds(currentUserId, "liked")
            .catch { error ->
                val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fe == null && error is CancellationException) throw error
                emit(emptySet())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val savedIds: StateFlow<Set<String>> =
        repository.observeInteractionIds(currentUserId, "saved")
            .catch { error ->
                val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fe == null && error is CancellationException) throw error
                emit(emptySet())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val followingIds: StateFlow<Set<String>> =
        repository.observeInteractionIds(currentUserId, "following")
            .catch { error ->
                val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fe == null && error is CancellationException) throw error
                emit(emptySet())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val notificationsState: StateFlow<UiState<List<NotificationItem>>> =
        unwrapAndCatch(
            "Notifications",
            "Unable to load notifications",
            repository.observeNotifications(currentUserId)
        )

    val conversationsState: StateFlow<UiState<List<Conversation>>> =
        unwrapAndCatch(
            "Conversations",
            "Unable to load messages",
            repository.observeConversations(currentUserId)
        )

    fun currentProfileSnapshot(): UserProfile =
        (profileState.value as? UiState.Success)?.data ?: UserProfile(
            userId = currentUserId,
            displayName = initialDisplayName.ifBlank { "Vibe Creator" },
            username = "vibe_user"
        )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateMediaFilter(filter: String) {
        _selectedMediaFilter.value = filter
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun updatePreferences(
        accentTheme: AccentTheme,
        feedLayout: FeedLayout,
        bannerKey: String,
        visibility: String,
        passions: List<String>
    ) {
        viewModelScope.launch {
            repository.updatePreferences(currentUserId, accentTheme, feedLayout, bannerKey, visibility, passions)
                .onSuccess { _toastMessage.value = "Preferences saved!" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to save preferences" }
        }
    }

    fun updateProfileDetails(
        displayName: String,
        username: String,
        bio: String,
        location: String,
        avatarKey: String,
        socialInstagram: String,
        socialTwitter: String,
        socialWebsite: String
    ) {
        viewModelScope.launch {
            repository.updateProfileDetails(
                currentUserId, displayName, username, bio, location,
                avatarKey, socialInstagram, socialTwitter, socialWebsite
            )
                .onSuccess { _toastMessage.value = "Profile updated!" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to update profile" }
        }
    }

    fun publishPost(
        caption: String,
        mediaKey: String,
        mediaType: MediaType,
        category: String,
        hashtagsRaw: String,
        visibility: String,
        filterName: String = "Original",
        locationTag: String = "",
        audioTrack: String = "",
        onPublished: () -> Unit
    ) {
        val tags = hashtagsRaw.split(Regex("[,\\s]+")).map { it.trim() }.filter { it.isNotEmpty() }
        viewModelScope.launch {
            _isPublishing.value = true
            repository.createPost(
                currentProfileSnapshot(), caption, mediaKey, mediaType, category, tags, visibility,
                filterName = filterName, locationTag = locationTag, audioTrack = audioTrack
            )
                .onSuccess {
                    _toastMessage.value = "${mediaType.label} published!"
                    onPublished()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Publish failed" }
            _isPublishing.value = false
        }
    }

    fun editPost(
        postId: String,
        caption: String,
        category: String,
        filterName: String,
        locationTag: String,
        audioTrack: String,
        hashtagsRaw: String,
        visibility: String
    ) {
        val tags = hashtagsRaw.split(Regex("[,\\s]+")).map { it.trim() }.filter { it.isNotEmpty() }
        viewModelScope.launch {
            repository.editPost(postId, caption, category, filterName, locationTag, audioTrack, tags, visibility)
                .onSuccess { _toastMessage.value = "Post updated!" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Update failed" }
        }
    }

    fun togglePostVisibility(post: Post) {
        if (post.showcaseFlag) return
        val newVis = if (post.visibility == "PRIVATE") "PUBLIC" else "PRIVATE"
        viewModelScope.launch {
            repository.editPost(
                postId = post.id,
                caption = post.caption,
                category = post.category,
                filterName = post.filterName,
                locationTag = post.locationTag,
                audioTrack = post.audioTrack,
                hashtags = post.hashtags,
                visibility = newVis
            ).onSuccess {
                _toastMessage.value = if (newVis == "PRIVATE") "Moved to Archive" else "Restored to Discover"
            }
        }
    }

    fun updateNote(noteText: String) {
        viewModelScope.launch {
            repository.updateNote(currentUserId, noteText)
                .onSuccess {
                    _toastMessage.value = if (noteText.isBlank()) "Note cleared" else "Note shared!"
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not save note" }
        }
    }

    fun setLanguage(langCode: String) {
        viewModelScope.launch {
            repository.updateLanguage(currentUserId, langCode)
                .onSuccess {
                    _toastMessage.value = if (langCode == "HI") "भाषा: हिन्दी" else "Language: English"
                }
        }
    }

    fun publishStory(
        mediaKey: String,
        caption: String,
        visibility: String,
        onPublished: () -> Unit
    ) {
        viewModelScope.launch {
            _isPublishing.value = true
            repository.createStory(currentProfileSnapshot(), mediaKey, caption, visibility)
                .onSuccess {
                    _toastMessage.value = "Story added!"
                    onPublished()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not add story" }
            _isPublishing.value = false
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
                .onSuccess { _toastMessage.value = "Post deleted" }
                .onFailure { _toastMessage.value = "Could not delete post" }
        }
    }

    fun toggleLike(post: Post) {
        val isLiked = likedIds.value.contains(post.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_"))
        viewModelScope.launch {
            repository.toggleLike(post, isLiked)
        }
    }

    fun toggleSaved(post: Post) {
        val isSaved = savedIds.value.contains(post.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_"))
        viewModelScope.launch {
            repository.toggleSaved(post, isSaved)
                .onSuccess {
                    _toastMessage.value = if (isSaved) "Removed from saved" else "Saved to collection"
                }
        }
    }

    fun toggleFollow(targetUid: String, targetName: String) {
        val safeId = targetUid.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val isFollowing = followingIds.value.contains(safeId)
        viewModelScope.launch {
            repository.toggleFollow(targetUid, targetName, isFollowing)
                .onSuccess {
                    _toastMessage.value = if (isFollowing) "Unfollowed $targetName" else "Following $targetName"
                }
        }
    }

    fun sharePost(post: Post) {
        viewModelScope.launch {
            repository.incrementShare(post)
            _toastMessage.value = "Shared @${post.authorUsername}'s post!"
        }
    }

    fun openComments(post: Post) {
        _activeCommentsPost.value = post
        if (post.showcaseFlag) {
            _activeComments.value = UiState.Success(
                listOf(
                    Comment(
                        id = "sc_1",
                        authorId = "creator_eleanor",
                        authorName = "Eleanor Rosie",
                        authorAvatarKey = "friends",
                        text = "The mood and lighting on this frame are unreal!"
                    ),
                    Comment(
                        id = "sc_2",
                        authorId = "creator_olivia",
                        authorName = "Olivia Kaira",
                        authorAvatarKey = "night",
                        text = "Love this color grading so much"
                    )
                )
            )
            return
        }
        _activeComments.value = UiState.Loading
        viewModelScope.launch {
            repository.observeComments(post.id, currentUserId)
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    _activeComments.value = UiState.Error("Unable to load comments")
                }
                .collect { list ->
                    _activeComments.value = UiState.Success(list)
                }
        }
    }

    fun closeComments() {
        _activeCommentsPost.value = null
    }

    fun sendComment(post: Post, text: String) {
        if (text.isBlank()) return
        if (post.showcaseFlag) {
            val current = (_activeComments.value as? UiState.Success)?.data ?: emptyList()
            val prof = currentProfileSnapshot()
            _activeComments.value = UiState.Success(
                current + Comment(
                    id = "local_${System.currentTimeMillis()}",
                    authorId = currentUserId,
                    authorName = prof.displayName,
                    authorAvatarKey = prof.avatarKey,
                    text = text.trim()
                )
            )
            _toastMessage.value = "Comment added!"
            return
        }
        viewModelScope.launch {
            repository.addComment(post, currentProfileSnapshot(), text)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to comment" }
        }
    }

    fun deleteComment(post: Post, commentId: String) {
        if (post.showcaseFlag) {
            val current = (_activeComments.value as? UiState.Success)?.data ?: emptyList()
            _activeComments.value = UiState.Success(current.filterNot { it.id == commentId })
            return
        }
        viewModelScope.launch {
            repository.deleteComment(post.id, commentId)
                .onSuccess { _toastMessage.value = "Comment deleted" }
                .onFailure { _toastMessage.value = "Could not delete comment" }
        }
    }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(currentUserId, notifId)
        }
    }

    fun observeChat(convId: String) {
        _activeMessages.value = UiState.Loading
        viewModelScope.launch {
            repository.observeMessages(convId, currentUserId)
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    _activeMessages.value = UiState.Error("Unable to load messages")
                }
                .collect { list ->
                    _activeMessages.value = UiState.Success(list)
                }
        }
    }

    fun sendMessage(
        peerUid: String,
        peerName: String,
        peerHandle: String,
        peerAvatarKey: String,
        text: String,
        onConversationReady: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.startOrSendMessage(
                peerUid, peerName, peerHandle, peerAvatarKey,
                currentProfileSnapshot().displayName, text
            )
                .onSuccess { convId -> onConversationReady(convId) }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Message failed" }
        }
    }

    private companion object {
        const val TAG = "VibeVM"
    }
}
