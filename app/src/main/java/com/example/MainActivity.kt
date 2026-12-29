package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.AccentTheme
import com.example.data.CreatorShowcase
import com.example.data.FeedLayout
import com.example.data.Post
import com.example.data.ShowcaseData
import com.example.data.Story
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VibeRepository
import com.example.ui.VibeViewModel
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.ConnectionsBottomSheet
import com.example.ui.components.EditPostBottomSheet
import com.example.ui.components.EditProfileBottomSheet
import com.example.ui.components.EnhancedStoryViewerDialog
import com.example.ui.components.FloatingBottomNavPill
import com.example.ui.components.NoteEditorDialog
import com.example.ui.components.NotificationsBottomSheet
import com.example.ui.components.PostOptionsBottomSheet
import com.example.ui.components.PreferencesBottomSheet
import com.example.ui.components.SettingsMenuBottomSheet
import com.example.ui.components.SharePostBottomSheet
import com.example.ui.components.VibeRoutes
import com.example.ui.components.shareTextExternally
import com.example.ui.screens.ChatThreadScreen
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.CreatorProfileScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.MessagesInboxScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.VibeTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            AppContent()
        }
    }
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        VibeTheme(accentTheme = AccentTheme.PURPLE) {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        key(user.uid) {
            MainVibeApp(
                currentUserId = user.uid,
                initialDisplayName = user.displayName ?: "Vibe Creator",
                initialPhotoUrl = user.photoUrl?.toString()
            )
        }
    }
}

@Composable
private fun MainVibeApp(
    currentUserId: String,
    initialDisplayName: String,
    initialPhotoUrl: String?
) {
    val vm: VibeViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                VibeViewModel(
                    repository = VibeRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName,
                    initialPhotoUrl = initialPhotoUrl
                )
            }
        }
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val feedState by vm.feedPostsState.collectAsStateWithLifecycle()
    val myPostsState by vm.myPostsState.collectAsStateWithLifecycle()
    val storiesState by vm.storiesState.collectAsStateWithLifecycle()
    val likedIds by vm.likedIds.collectAsStateWithLifecycle()
    val savedIds by vm.savedIds.collectAsStateWithLifecycle()
    val followingIds by vm.followingIds.collectAsStateWithLifecycle()
    val notificationsState by vm.notificationsState.collectAsStateWithLifecycle()
    val conversationsState by vm.conversationsState.collectAsStateWithLifecycle()
    val activeCommentsPost by vm.activeCommentsPost.collectAsStateWithLifecycle()
    val activeCommentsState by vm.activeComments.collectAsStateWithLifecycle()
    val activeMessagesState by vm.activeMessages.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedFilter by vm.selectedMediaFilter.collectAsStateWithLifecycle()
    val isPublishing by vm.isPublishing.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

    val currentProfile = (profileState as? UiState.Success)?.data ?: UserProfile(
        userId = currentUserId,
        displayName = initialDisplayName,
        username = "vibe_creator"
    )
    val accentTheme = AccentTheme.safeValueOf(currentProfile.accentTheme)
    val feedLayout = FeedLayout.safeValueOf(currentProfile.feedLayout)
    val isHindi = currentProfile.languagePref == "HI"
    val hasUnreadNotifs = (notificationsState as? UiState.Success)?.data?.any { !it.readFlag } == true

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: VibeRoutes.DISCOVER
    val snackbarHostState = remember { SnackbarHostState() }

    // Sheet & overlay state
    var showPreferences by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showQuickMenu by remember { mutableStateOf(false) }
    var showNoteEditor by remember { mutableStateOf(false) }
    var activeStoryList by remember { mutableStateOf<List<Story>?>(null) }
    var activeStoryIndex by remember { mutableIntStateOf(0) }
    var postOptionsTarget by remember { mutableStateOf<Post?>(null) }
    var editPostTarget by remember { mutableStateOf<Post?>(null) }
    var sharePostTarget by remember { mutableStateOf<Post?>(null) }
    var connectionsSheetTitle by remember { mutableStateOf<String?>(null) }
    var createInStoryMode by remember { mutableStateOf(false) }
    var profileInitialTab by remember { mutableStateOf("Videos") }
    var selectedCreator by remember { mutableStateOf<CreatorShowcase?>(null) }
    var chatPeerUid by remember { mutableStateOf("") }
    var chatPeerName by remember { mutableStateOf("") }
    var chatPeerHandle by remember { mutableStateOf("") }
    var chatPeerAvatar by remember { mutableStateOf("cinema") }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    fun openCreatorProfileById(uid: String) {
        if (uid == currentUserId) {
            navController.navigate(VibeRoutes.PROFILE) { launchSingleTop = true }
            return
        }
        val creator = ShowcaseData.showcaseCreators.firstOrNull { it.uid == uid }
            ?: ShowcaseData.showcaseCreators.first()
        selectedCreator = creator
        navController.navigate(VibeRoutes.CREATOR_PROFILE) { launchSingleTop = true }
    }

    fun openChatWith(uid: String, name: String, handle: String, avatar: String, existingConvId: String? = null) {
        chatPeerUid = uid
        chatPeerName = name
        chatPeerHandle = handle
        chatPeerAvatar = avatar
        if (!existingConvId.isNullOrBlank()) {
            vm.observeChat(existingConvId)
        } else {
            val safePeer = uid.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val derivedId = listOf(currentUserId, safePeer).distinct().sorted().joinToString("_") { it.take(24) }.take(120)
            vm.observeChat(derivedId)
        }
        navController.navigate(VibeRoutes.CHAT) { launchSingleTop = true }
    }

    VibeTheme(accentTheme = accentTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
        ) {
            NavHost(
                navController = navController,
                startDestination = VibeRoutes.DISCOVER,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(VibeRoutes.DISCOVER) {
                    val liveStories = (storiesState as? UiState.Success)?.data ?: ShowcaseData.showcaseStories
                    DiscoverScreen(
                        feedState = feedState,
                        storiesState = storiesState,
                        feedLayout = feedLayout,
                        currentUserId = currentUserId,
                        likedIds = likedIds,
                        savedIds = savedIds,
                        followingIds = followingIds,
                        hasUnreadNotifs = hasUnreadNotifs,
                        isHindi = isHindi,
                        onOpenMenu = { showQuickMenu = true },
                        onOpenNotifications = { showNotifications = true },
                        onOpenReels = {
                            navController.navigate(VibeRoutes.REELS) { launchSingleTop = true }
                        },
                        onAddStoryClick = {
                            createInStoryMode = true
                            navController.navigate(VibeRoutes.CREATE) { launchSingleTop = true }
                        },
                        onStoryClick = { idx ->
                            if (liveStories.isNotEmpty()) {
                                activeStoryList = liveStories
                                activeStoryIndex = idx.coerceIn(0, liveStories.lastIndex)
                            }
                        },
                        onCreatorClick = { openCreatorProfileById(it) },
                        onToggleLike = { vm.toggleLike(it) },
                        onToggleSaved = { vm.toggleSaved(it) },
                        onOpenComments = { vm.openComments(it) },
                        onSharePost = { sharePostTarget = it },
                        onMoreOptions = { postOptionsTarget = it }
                    )
                }

                composable(VibeRoutes.REELS) {
                    val reelPosts = ((feedState as? UiState.Success)?.data ?: ShowcaseData.showcasePosts)
                        .filter { it.visibility != "PRIVATE" }
                        .ifEmpty { ShowcaseData.showcasePosts }
                    ReelsScreen(
                        posts = reelPosts,
                        currentUserId = currentUserId,
                        likedIds = likedIds,
                        savedIds = savedIds,
                        followingIds = followingIds,
                        onBack = { navController.popBackStack() },
                        onCreatorClick = { openCreatorProfileById(it) },
                        onToggleLike = { vm.toggleLike(it) },
                        onToggleSaved = { vm.toggleSaved(it) },
                        onToggleFollow = { post -> vm.toggleFollow(post.authorId, post.authorName) },
                        onOpenComments = { vm.openComments(it) },
                        onSharePost = { sharePostTarget = it },
                        onMoreOptions = { postOptionsTarget = it }
                    )
                }

                composable(VibeRoutes.SEARCH) {
                    SearchScreen(
                        feedState = feedState,
                        query = searchQuery,
                        selectedFilter = selectedFilter,
                        likedIds = likedIds,
                        savedIds = savedIds,
                        hasUnreadNotifs = hasUnreadNotifs,
                        isHindi = isHindi,
                        onQueryChange = vm::updateSearchQuery,
                        onFilterChange = vm::updateMediaFilter,
                        onOpenMenu = { showQuickMenu = true },
                        onOpenNotifications = { showNotifications = true },
                        onCreatorClick = { openCreatorProfileById(it) },
                        onToggleLike = { vm.toggleLike(it) },
                        onToggleSaved = { vm.toggleSaved(it) },
                        onOpenComments = { vm.openComments(it) },
                        onSharePost = { sharePostTarget = it },
                        onMoreOptions = { postOptionsTarget = it }
                    )
                }

                composable(VibeRoutes.CREATE) {
                    CreatePostScreen(
                        isPublishing = isPublishing,
                        initialStoryMode = createInStoryMode,
                        onPublishPost = { caption, mediaKey, mediaType, category, hashtags, vis, filterName, locationTag, audioTrack ->
                            vm.publishPost(
                                caption = caption,
                                mediaKey = mediaKey,
                                mediaType = mediaType,
                                category = category,
                                hashtagsRaw = hashtags,
                                visibility = vis,
                                filterName = filterName,
                                locationTag = locationTag,
                                audioTrack = audioTrack
                            ) {
                                createInStoryMode = false
                                navController.navigate(VibeRoutes.DISCOVER) {
                                    popUpTo(VibeRoutes.DISCOVER) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        },
                        onPublishStory = { mediaKey, caption, vis ->
                            vm.publishStory(mediaKey, caption, vis) {
                                createInStoryMode = false
                                navController.navigate(VibeRoutes.DISCOVER) {
                                    popUpTo(VibeRoutes.DISCOVER) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }

                composable(VibeRoutes.MESSAGES) {
                    MessagesInboxScreen(
                        conversationsState = conversationsState,
                        currentUserNote = currentProfile.noteText,
                        currentUserAvatar = currentProfile.avatarKey,
                        isHindi = isHindi,
                        onEditNote = { showNoteEditor = true },
                        onOpenCreatorChat = { creator ->
                            openChatWith(creator.uid, creator.displayName, creator.username, creator.avatarKey)
                        },
                        onOpenConversation = { conv ->
                            val otherUid = conv.memberUids.firstOrNull { it != currentUserId } ?: currentUserId
                            openChatWith(otherUid, conv.peerName, conv.peerHandle, conv.peerAvatarKey, conv.id)
                        }
                    )
                }

                composable(VibeRoutes.CHAT) {
                    ChatThreadScreen(
                        peerName = chatPeerName.ifBlank { "Creator" },
                        peerHandle = chatPeerHandle.ifBlank { "creator" },
                        peerAvatarKey = chatPeerAvatar,
                        currentUserId = currentUserId,
                        messagesState = activeMessagesState,
                        isHindi = isHindi,
                        onBack = { navController.popBackStack() },
                        onSendMessage = { text ->
                            vm.sendMessage(chatPeerUid, chatPeerName, chatPeerHandle, chatPeerAvatar, text) { convId ->
                                vm.observeChat(convId)
                            }
                        }
                    )
                }

                composable(VibeRoutes.PROFILE) {
                    ProfileScreen(
                        profileState = profileState,
                        myPostsState = myPostsState,
                        allFeedState = feedState,
                        savedIds = savedIds,
                        initialTab = profileInitialTab,
                        isHindi = isHindi,
                        onOpenEditProfile = { showEditProfile = true },
                        onOpenPreferences = { showPreferences = true },
                        onOpenConnections = { title -> connectionsSheetTitle = title },
                        onShareProfile = {
                            shareTextExternally(
                                context = context,
                                title = currentProfile.displayName,
                                text = "Check out @${currentProfile.username} on Vibe! ${currentProfile.bio}"
                            )
                        },
                        onHighlightClick = { idx ->
                            activeStoryList = ShowcaseData.storyHighlights
                            activeStoryIndex = idx.coerceIn(0, ShowcaseData.storyHighlights.lastIndex)
                        },
                        onPostClick = { post: Post -> postOptionsTarget = post }
                    )
                }

                composable(VibeRoutes.CREATOR_PROFILE) {
                    val creator = selectedCreator ?: ShowcaseData.showcaseCreators.first()
                    val allPosts = (feedState as? UiState.Success)?.data ?: ShowcaseData.showcasePosts
                    CreatorProfileScreen(
                        creator = creator,
                        posts = allPosts,
                        isFollowing = followingIds.contains(creator.uid),
                        onBack = { navController.popBackStack() },
                        onToggleFollow = { vm.toggleFollow(creator.uid, creator.displayName) },
                        onMessageClick = {
                            openChatWith(creator.uid, creator.displayName, creator.username, creator.avatarKey)
                        },
                        onPostClick = { post -> vm.openComments(post) }
                    )
                }
            }

            // Floating Pill Bottom Navigation (hidden in immersive Chat thread)
            if (currentRoute != VibeRoutes.CHAT) {
                FloatingBottomNavPill(
                    currentRoute = currentRoute,
                    onNavigate = { target ->
                        if (target == VibeRoutes.CREATE) createInStoryMode = false
                        if (target == VibeRoutes.PROFILE) profileInitialTab = "Videos"
                        navController.navigate(target) {
                            popUpTo(VibeRoutes.DISCOVER) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = if (currentRoute != VibeRoutes.CHAT) 86.dp else 72.dp)
            )

            // Sheets & Dialogs
            if (showPreferences) {
                PreferencesBottomSheet(
                    profile = currentProfile,
                    onDismiss = { showPreferences = false },
                    onSave = { theme, layout, banner, vis, passions ->
                        vm.updatePreferences(theme, layout, banner, vis, passions)
                    }
                )
            }

            if (showEditProfile) {
                EditProfileBottomSheet(
                    profile = currentProfile,
                    onDismiss = { showEditProfile = false },
                    onSave = { name, user, bio, loc, avatar, ig, tw, web ->
                        vm.updateProfileDetails(name, user, bio, loc, avatar, ig, tw, web)
                    }
                )
            }

            val commentsPost = activeCommentsPost
            if (commentsPost != null) {
                CommentsBottomSheet(
                    post = commentsPost,
                    currentUserId = currentUserId,
                    commentsState = activeCommentsState,
                    onDismiss = { vm.closeComments() },
                    onSendComment = { text -> vm.sendComment(commentsPost, text) },
                    onDeleteComment = { commentId -> vm.deleteComment(commentsPost, commentId) }
                )
            }

            if (showNotifications) {
                NotificationsBottomSheet(
                    state = notificationsState,
                    onMarkRead = { vm.markNotificationRead(it) },
                    onDismiss = { showNotifications = false }
                )
            }

            if (showQuickMenu) {
                SettingsMenuBottomSheet(
                    languagePref = currentProfile.languagePref,
                    onOpenPreferences = { showPreferences = true },
                    onOpenSaved = {
                        profileInitialTab = "Saved"
                        navController.navigate(VibeRoutes.PROFILE) { launchSingleTop = true }
                    },
                    onOpenArchive = {
                        profileInitialTab = "Archive"
                        navController.navigate(VibeRoutes.PROFILE) { launchSingleTop = true }
                    },
                    onToggleLanguage = {
                        vm.setLanguage(if (isHindi) "EN" else "HI")
                    },
                    onSignOut = {
                        signOutUser(credentialManager, scope)
                    },
                    onDismiss = { showQuickMenu = false }
                )
            }

            val optionsPost = postOptionsTarget
            if (optionsPost != null) {
                val safeId = optionsPost.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                PostOptionsBottomSheet(
                    post = optionsPost,
                    isOwner = optionsPost.authorId == currentUserId && !optionsPost.showcaseFlag,
                    isSaved = savedIds.contains(safeId),
                    isFollowing = followingIds.contains(optionsPost.authorId),
                    onEdit = { editPostTarget = optionsPost },
                    onToggleArchive = { vm.togglePostVisibility(optionsPost) },
                    onDelete = { vm.deletePost(optionsPost.id) },
                    onToggleSave = { vm.toggleSaved(optionsPost) },
                    onShare = { sharePostTarget = optionsPost },
                    onToggleFollow = { vm.toggleFollow(optionsPost.authorId, optionsPost.authorName) },
                    onDismiss = { postOptionsTarget = null }
                )
            }

            val editingPost = editPostTarget
            if (editingPost != null) {
                EditPostBottomSheet(
                    post = editingPost,
                    onDismiss = { editPostTarget = null },
                    onSave = { caption, category, filterName, locationTag, audioTrack, hashtags, visibility ->
                        vm.editPost(
                            postId = editingPost.id,
                            caption = caption,
                            category = category,
                            filterName = filterName,
                            locationTag = locationTag,
                            audioTrack = audioTrack,
                            hashtagsRaw = hashtags,
                            visibility = visibility
                        )
                    }
                )
            }

            val sharingPost = sharePostTarget
            if (sharingPost != null) {
                SharePostBottomSheet(
                    post = sharingPost,
                    onSendToCreator = { creator ->
                        vm.sendMessage(
                            peerUid = creator.uid,
                            peerName = creator.displayName,
                            peerHandle = creator.username,
                            peerAvatarKey = creator.avatarKey,
                            text = "Check out @${sharingPost.authorUsername}'s post: ${sharingPost.caption.take(120)}"
                        ) {
                            vm.showToast("Sent to ${creator.displayName}!")
                        }
                        vm.sharePost(sharingPost)
                    },
                    onExternalShare = {
                        vm.sharePost(sharingPost)
                        shareTextExternally(
                            context = context,
                            title = "Post by @${sharingPost.authorUsername}",
                            text = "${sharingPost.caption}\n\n— @${sharingPost.authorUsername} on Vibe"
                        )
                    },
                    onDismiss = { sharePostTarget = null }
                )
            }

            val connTitle = connectionsSheetTitle
            if (connTitle != null) {
                ConnectionsBottomSheet(
                    title = connTitle,
                    followingIds = followingIds,
                    onToggleFollow = { creator -> vm.toggleFollow(creator.uid, creator.displayName) },
                    onCreatorClick = { creator -> openCreatorProfileById(creator.uid) },
                    onDismiss = { connectionsSheetTitle = null }
                )
            }

            if (showNoteEditor) {
                NoteEditorDialog(
                    currentNote = currentProfile.noteText,
                    onDismiss = { showNoteEditor = false },
                    onSave = { note -> vm.updateNote(note) }
                )
            }

            val storiesToShow = activeStoryList
            if (!storiesToShow.isNullOrEmpty()) {
                EnhancedStoryViewerDialog(
                    stories = storiesToShow,
                    initialIndex = activeStoryIndex,
                    onSendReply = { story, reply ->
                        if (story.authorId != currentUserId && story.authorId != "hl") {
                            vm.sendMessage(
                                peerUid = story.authorId,
                                peerName = story.authorName,
                                peerHandle = story.authorUsername,
                                peerAvatarKey = story.authorAvatarKey,
                                text = "Replied to story: $reply"
                            )
                        } else {
                            vm.showToast(if (isHindi) "रिएक्शन भेजा गया!" else "Reaction sent!")
                        }
                    },
                    onDismiss = { activeStoryList = null }
                )
            }
        }
    }
}
