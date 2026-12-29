package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class VibeRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- Profile ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snap ->
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.GET, "users/$userId", userId)

    suspend fun ensureUserProfile(
        userId: String,
        displayName: String,
        photoUrl: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val ref = db.collection("users").document(uid)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "Vibe Creator" }.take(50)
                val safeHandle = safeName.lowercase()
                    .replace(Regex("[^a-z0-9_]"), "_")
                    .trim('_')
                    .ifBlank { "vibe_${uid.take(5)}" }
                    .take(30)
                val avatar = photoUrl?.takeIf { it.isNotBlank() && it.length <= 500 } ?: "cinema"
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "username" to safeHandle,
                    "bio" to "Visual creator • Exploring reels, stories & moody frames",
                    "location" to "Mumbai, India",
                    "avatarKey" to avatar,
                    "bannerKey" to "royal_purple",
                    "accentTheme" to AccentTheme.PURPLE.name,
                    "feedLayout" to FeedLayout.IMMERSIVE.name,
                    "visibility" to "PUBLIC",
                    "passions" to listOf("Music", "Photography", "Design", "Travel", "Movie", "Tech"),
                    "socialInstagram" to safeHandle,
                    "socialTwitter" to safeHandle,
                    "socialWebsite" to "vibe.creator",
                    "followersCount" to 128L,
                    "followingCount" to 24L,
                    "likesCount" to 540L,
                    "liveFlag" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()

                // Seed one friendly welcome notification owned by the user
                val welcomeId = "welcome_init"
                db.collection("users").document(uid)
                    .collection("notifications").document(welcomeId)
                    .set(
                        mapOf(
                            "userId" to uid,
                            "title" to "Welcome to Vibe",
                            "body" to "Tap Adjust Preferences on your profile to customize your theme, layout & passions.",
                            "type" to "SYSTEM",
                            "readFlag" to false,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileDetails(
        userId: String,
        displayName: String,
        username: String,
        bio: String,
        location: String,
        avatarKey: String,
        socialInstagram: String,
        socialTwitter: String,
        socialWebsite: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile update." }
            val cleanName = displayName.trim().take(50)
            val cleanUser = username.trim().removePrefix("@").lowercase()
                .replace(Regex("[^a-z0-9._]"), "_").take(30)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty." }
            require(cleanUser.length >= 2) { "Username must be at least 2 characters." }
            val payload = mapOf(
                "displayName" to cleanName,
                "username" to cleanUser,
                "bio" to bio.trim().take(200),
                "location" to location.trim().take(80),
                "avatarKey" to avatarKey.trim().take(500),
                "socialInstagram" to socialInstagram.trim().take(80),
                "socialTwitter" to socialTwitter.trim().take(80),
                "socialWebsite" to socialWebsite.trim().take(120),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(
        userId: String,
        accentTheme: AccentTheme,
        feedLayout: FeedLayout,
        bannerKey: String,
        visibility: String,
        passions: List<String>
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user preferences update." }
            val cleanPassions = passions.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(16)
            val safeVis = if (visibility == "PRIVATE") "PRIVATE" else "PUBLIC"
            val payload = mapOf(
                "accentTheme" to accentTheme.name,
                "feedLayout" to feedLayout.name,
                "bannerKey" to bannerKey.take(100),
                "visibility" to safeVis,
                "passions" to cleanPassions,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateNote(userId: String, noteText: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "noteText" to noteText.trim().take(60),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLanguage(userId: String, langCode: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeLang = if (langCode == "HI") "HI" else "EN"
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "languagePref" to safeLang,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Feed Posts ---
    fun observePublicPosts(expectedUid: String): Flow<List<Post>> =
        db.collection("posts")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.toObjects(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "posts", expectedUid)

    fun observeMyPosts(userId: String): Flow<List<Post>> =
        db.collection("posts")
            .whereEqualTo("authorId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "posts", userId)

    suspend fun createPost(
        profile: UserProfile,
        caption: String,
        mediaKey: String,
        mediaType: MediaType,
        category: String,
        hashtags: List<String>,
        visibility: String,
        filterName: String = "Original",
        locationTag: String = "",
        audioTrack: String = ""
    ): Result<String> {
        var path = "posts"
        return try {
            val uid = requireUserId()
            val ref = db.collection("posts").document()
            path = ref.path
            val safeVis = if (visibility == "PRIVATE") "PRIVATE" else "PUBLIC"
            val cleanTags = hashtags.map { it.trim().removePrefix("#").lowercase() }
                .filter { it.isNotEmpty() }.distinct().take(10)
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to profile.displayName.ifBlank { "Vibe Creator" }.take(60),
                "authorUsername" to profile.username.ifBlank { "creator" }.take(40),
                "authorAvatarKey" to profile.avatarKey.ifBlank { "cinema" }.take(500),
                "caption" to caption.trim().take(500),
                "mediaKey" to mediaKey.trim().ifBlank { "cinema" }.take(500),
                "mediaType" to mediaType.name,
                "category" to category.trim().ifBlank { "Editorial" }.take(40),
                "filterName" to filterName.trim().ifBlank { "Original" }.take(30),
                "locationTag" to locationTag.trim().take(60),
                "audioTrack" to audioTrack.trim().take(60),
                "visibility" to safeVis,
                "hashtags" to cleanTags,
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "sharesCount" to 0L,
                "viewsCount" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun editPost(
        postId: String,
        caption: String,
        category: String,
        filterName: String,
        locationTag: String,
        audioTrack: String,
        hashtags: List<String>,
        visibility: String
    ): Result<Unit> {
        val path = "posts/$postId"
        return try {
            requireUserId()
            require(postId.isNotBlank()) { "Post ID required." }
            val safeVis = if (visibility == "PRIVATE") "PRIVATE" else "PUBLIC"
            val cleanTags = hashtags.map { it.trim().removePrefix("#").lowercase() }
                .filter { it.isNotEmpty() }.distinct().take(10)
            db.collection("posts").document(postId).update(
                mapOf(
                    "caption" to caption.trim().take(500),
                    "category" to category.trim().ifBlank { "Editorial" }.take(40),
                    "filterName" to filterName.trim().ifBlank { "Original" }.take(30),
                    "locationTag" to locationTag.trim().take(60),
                    "audioTrack" to audioTrack.trim().take(60),
                    "hashtags" to cleanTags,
                    "visibility" to safeVis,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        val path = "posts/$postId"
        return try {
            requireUserId()
            require(postId.isNotBlank()) { "Post ID required." }
            db.collection("posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementShare(post: Post): Result<Unit> {
        if (post.showcaseFlag || post.id.isBlank()) return Result.success(Unit)
        val path = "posts/${post.id}"
        return try {
            requireUserId()
            db.collection("posts").document(post.id).update(
                mapOf(
                    "sharesCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Comments ---
    fun observeComments(postId: String, expectedUid: String): Flow<List<Comment>> =
        db.collection("posts").document(postId)
            .collection("comments")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.toObjects(Comment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "posts/$postId/comments", expectedUid)

    suspend fun addComment(post: Post, profile: UserProfile, text: String): Result<Unit> {
        val cleanText = text.trim().take(300)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Comment cannot be empty."))
        val path = "posts/${post.id}/comments"
        return try {
            val uid = requireUserId()
            val commentRef = db.collection("posts").document(post.id)
                .collection("comments").document()
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to profile.displayName.ifBlank { "Vibe Creator" }.take(60),
                "authorAvatarKey" to profile.avatarKey.ifBlank { "cinema" }.take(500),
                "text" to cleanText,
                "visibility" to "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp()
            )
            commentRef.set(payload).await()
            if (!post.showcaseFlag && post.visibility == "PUBLIC") {
                db.collection("posts").document(post.id).update(
                    mapOf(
                        "commentsCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteComment(postId: String, commentId: String): Result<Unit> {
        val path = "posts/$postId/comments/$commentId"
        return try {
            requireUserId()
            db.collection("posts").document(postId)
                .collection("comments").document(commentId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Stories ---
    fun observePublicStories(expectedUid: String): Flow<List<Story>> =
        db.collection("stories")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.toObjects(Story::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "stories", expectedUid)

    suspend fun createStory(
        profile: UserProfile,
        mediaKey: String,
        caption: String,
        visibility: String
    ): Result<String> {
        var path = "stories"
        return try {
            val uid = requireUserId()
            val ref = db.collection("stories").document()
            path = ref.path
            val safeVis = if (visibility == "PRIVATE") "PRIVATE" else "PUBLIC"
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to profile.displayName.ifBlank { "You" }.take(60),
                "authorUsername" to profile.username.ifBlank { "creator" }.take(40),
                "authorAvatarKey" to profile.avatarKey.ifBlank { "cinema" }.take(500),
                "mediaKey" to mediaKey.trim().ifBlank { "friends" }.take(500),
                "caption" to caption.trim().take(200),
                "visibility" to safeVis,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Interactions: Liked, Saved, Following ---
    fun observeInteractionIds(userId: String, subcollection: String): Flow<Set<String>> =
        db.collection("users").document(userId)
            .collection(subcollection)
            .snapshots()
            .map { snap -> snap.documents.map { it.id }.toSet() }
            .logFirestoreErrors(OperationType.LIST, "users/$userId/$subcollection", userId)

    suspend fun toggleLike(post: Post, currentlyLiked: Boolean): Result<Unit> {
        val safePostId = post.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val path = "users/${auth.currentUser?.uid ?: "anon"}/liked/$safePostId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("liked").document(safePostId)
            if (currentlyLiked) {
                ref.delete().await()
                if (!post.showcaseFlag && post.visibility == "PUBLIC" && post.likesCount > 0L) {
                    db.collection("posts").document(post.id).update(
                        mapOf(
                            "likesCount" to FieldValue.increment(-1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "targetId" to safePostId,
                        "label" to post.category.take(80),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                if (!post.showcaseFlag && post.visibility == "PUBLIC") {
                    db.collection("posts").document(post.id).update(
                        mapOf(
                            "likesCount" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSaved(post: Post, currentlySaved: Boolean): Result<Unit> {
        val safePostId = post.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val path = "users/${auth.currentUser?.uid ?: "anon"}/saved/$safePostId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("saved").document(safePostId)
            if (currentlySaved) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "targetId" to safePostId,
                        "label" to post.caption.take(80),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFollow(targetUid: String, targetName: String, currentlyFollowing: Boolean): Result<Unit> {
        val safeTarget = targetUid.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val path = "users/${auth.currentUser?.uid ?: "anon"}/following/$safeTarget"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("following").document(safeTarget)
            if (currentlyFollowing) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "targetId" to safeTarget,
                        "label" to targetName.take(80),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Notifications ---
    fun observeNotifications(userId: String): Flow<List<NotificationItem>> =
        db.collection("users").document(userId)
            .collection("notifications")
            .snapshots()
            .map { snap ->
                snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "users/$userId/notifications", userId)

    suspend fun markNotificationRead(userId: String, notifId: String): Result<Unit> {
        val path = "users/$userId/notifications/$notifId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid)
                .collection("notifications").document(notifId)
                .update(mapOf("readFlag" to true))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Conversations & Direct Messages ---
    fun observeConversations(userId: String): Flow<List<Conversation>> =
        db.collection("conversations")
            .whereArrayContains("memberUids", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(Conversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "conversations", userId)

    fun observeMessages(convId: String, userId: String): Flow<List<DirectMessage>> =
        db.collection("conversations").document(convId)
            .collection("messages")
            .whereArrayContains("memberUids", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(DirectMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }
            .logFirestoreErrors(OperationType.LIST, "conversations/$convId/messages", userId)

    suspend fun startOrSendMessage(
        peerUid: String,
        peerName: String,
        peerHandle: String,
        peerAvatarKey: String,
        senderName: String,
        text: String
    ): Result<String> {
        val cleanText = text.trim().take(500)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty."))
        val safePeer = peerUid.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        var path = "conversations"
        return try {
            val uid = requireUserId()
            val sortedMembers = listOf(uid, safePeer).distinct().sorted()
            val convId = sortedMembers.joinToString("_") { it.take(24) }.take(120)
            val convRef = db.collection("conversations").document(convId)
            path = convRef.path
            val existing = convRef.get().await()
            if (!existing.exists()) {
                convRef.set(
                    mapOf(
                        "memberUids" to sortedMembers,
                        "peerName" to peerName.trim().ifBlank { "Creator" }.take(60),
                        "peerHandle" to peerHandle.trim().ifBlank { "creator" }.take(40),
                        "peerAvatarKey" to peerAvatarKey.trim().ifBlank { "cinema" }.take(500),
                        "lastMessage" to cleanText,
                        "lastSenderId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                convRef.update(
                    mapOf(
                        "lastMessage" to cleanText,
                        "lastSenderId" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val msgRef = convRef.collection("messages").document()
            msgRef.set(
                mapOf(
                    "memberUids" to sortedMembers,
                    "senderId" to uid,
                    "senderName" to senderName.trim().ifBlank { "You" }.take(60),
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(convId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Public Creator Profiles ---
    fun observePublicCreators(expectedUid: String): Flow<List<UserProfile>> =
        db.collection("users")
            .whereEqualTo("visibility", "PUBLIC")
            .snapshots()
            .map { snap ->
                snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "users", expectedUid)
}
