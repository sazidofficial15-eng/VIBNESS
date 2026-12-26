package com.example.data

import android.content.Context
import android.net.Uri
import com.example.model.ChatMessage
import com.example.model.ChatMessageType
import com.example.model.ChatThread
import com.example.model.CommentItem
import com.example.model.ContentType
import com.example.model.CreatorSummary
import com.example.model.PaymentMethod
import com.example.model.PostAudience
import com.example.model.PromotionInfo
import com.example.model.StoryItem
import com.example.model.UserAccount
import com.example.model.VERIFIED_BADGE_FEE_BDT
import com.example.model.VIBNESS_SEND_MONEY_NUMBER
import com.example.model.VerificationPaymentInfo
import com.example.model.VibnessPost
import com.example.model.computeProfileCompletion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Full persistent localStorage-style repository backed by Android SharedPreferences JSON stores
 * and local app storage for picked images, videos, and recorded voice clips.
 */
class LocalStorageVibnessRepository(
    private val context: Context
) : VibnessRepository {

    override val preferencesStore: LocalPreferencesStore = SharedPrefsLocalPreferencesStore(context)

    private val prefs = context.getSharedPreferences("vibness_local_storage_v3", Context.MODE_PRIVATE)

    private val activeUid = MutableStateFlow<String?>(loadActiveUid())
    private val profiles = MutableStateFlow<Map<String, UserAccount>>(loadUsers())
    private val pendingOtps = MutableStateFlow<Map<String, Pair<String, String>>>(emptyMap())
    private val posts = MutableStateFlow<List<VibnessPost>>(loadPosts())
    private val stories = MutableStateFlow<List<StoryItem>>(loadStories())
    private val chats = MutableStateFlow<List<ChatThread>>(loadChats())
    private val chatMessages = MutableStateFlow<Map<String, List<ChatMessage>>>(loadMessages())
    private val promotions = MutableStateFlow<Map<String, List<PromotionInfo>>>(loadPromotions())
    private val verificationPayments = MutableStateFlow<Map<String, VerificationPaymentInfo>>(loadVerificationPayments())

    override fun observeActiveSessionUser(): Flow<UserAccount?> =
        combine(activeUid, profiles) { uid, map -> uid?.let { map[it] } }

    override suspend fun getActiveSessionUser(): UserAccount? =
        activeUid.value?.let { profiles.value[it] }

    override fun observeAllUsers(): Flow<List<UserAccount>> =
        profiles.map { it.values.toList() }

    override fun observePosts(): Flow<List<VibnessPost>> = posts

    override fun observeStories(): Flow<List<StoryItem>> = stories

    override fun observeChats(uid: String): Flow<List<ChatThread>> =
        chats.map { list -> list.filter { it.participantIds.contains(uid) } }

    override fun observeActiveChatMessages(chatId: String): Flow<List<ChatMessage>> =
        chatMessages.map { it[chatId].orEmpty() }

    override fun observePromotions(uid: String): Flow<List<PromotionInfo>> =
        promotions.map { it[uid].orEmpty() }

    override fun observeVerificationPayment(uid: String): Flow<VerificationPaymentInfo?> =
        verificationPayments.map { it[uid] }

    override suspend fun sendPhoneOtp(
        phoneNumber: String,
        otpCode: String,
        purpose: String,
        requireExistingAccount: Boolean
    ): Result<Unit> {
        val existing = preferencesStore.findPhoneCredential(phoneNumber)
        if (!requireExistingAccount && existing != null) {
            return Result.failure(IllegalStateException("Phone number is already registered. Please log in."))
        }
        if (requireExistingAccount && existing == null) {
            return Result.failure(IllegalStateException("No account found for that phone number."))
        }
        pendingOtps.update { it + (phoneNumber to (otpCode to purpose)) }
        return Result.success(Unit)
    }

    override suspend fun checkPhoneOtp(
        phoneNumber: String,
        otpInput: String
    ): Result<Unit> {
        val expectedOtp = pendingOtps.value[phoneNumber]?.first
            ?: return Result.failure(IllegalStateException("Please tap Send OTP for this phone number first."))
        if (expectedOtp != otpInput.trim()) {
            return Result.failure(IllegalArgumentException("Invalid OTP code. Check the SMS notification."))
        }
        return Result.success(Unit)
    }

    override suspend fun registerPhoneAccount(
        fullName: String,
        username: String,
        phoneNumber: String,
        email: String,
        dateOfBirth: String,
        gender: String,
        city: String,
        hometown: String,
        country: String,
        otpInput: String,
        passwordHash: String
    ): Result<UserAccount> {
        if (preferencesStore.findPhoneCredential(phoneNumber) != null) {
            return Result.failure(IllegalStateException("Phone number is already registered. Please log in."))
        }
        val expectedOtp = pendingOtps.value[phoneNumber]?.first
            ?: return Result.failure(IllegalStateException("Please tap Send OTP for this phone number first."))
        if (expectedOtp != otpInput.trim()) {
            return Result.failure(IllegalArgumentException("Invalid OTP code. Check the SMS notification."))
        }

        val uid = "user_${UUID.randomUUID().toString().take(8)}"
        val draft = UserAccount(
            id = uid,
            fullName = fullName,
            username = username,
            phoneNumber = phoneNumber,
            email = email,
            dateOfBirth = dateOfBirth,
            gender = gender,
            city = city,
            hometown = hometown,
            country = country,
            bio = "",
            isVerified = false,
            isPhoneVerified = true,
            isPrivateAccount = false,
            createdAt = nowFormatted()
        )
        val account = draft.copy(isVerified = computeProfileCompletion(draft).isComplete)
        pendingOtps.update { it - phoneNumber }

        val updatedProfiles = profiles.value + (uid to account)
        profiles.value = updatedProfiles
        saveUsers(updatedProfiles)

        preferencesStore.savePhoneCredential(
            LocalCredentialRecord(uid, fullName, username, phoneNumber, passwordHash)
        )
        preferencesStore.setSessionLoggedIn(uid, true)
        activeUid.value = uid
        saveActiveUid(uid)
        return Result.success(account)
    }

    override suspend fun loginWithPhonePassword(
        phoneNumber: String,
        passwordHash: String
    ): Result<UserAccount> {
        val cred = preferencesStore.findPhoneCredential(phoneNumber)
            ?: return Result.failure(IllegalArgumentException("No account registered with this phone number."))
        if (cred.passwordHash != passwordHash) {
            return Result.failure(IllegalArgumentException("Incorrect phone number or password."))
        }

        val account = profiles.value[cred.uid] ?: UserAccount(
            id = cred.uid,
            fullName = cred.fullName,
            username = cred.username,
            phoneNumber = cred.phoneNumber,
            isPhoneVerified = true
        ).also { created ->
            val updated = profiles.value + (cred.uid to created)
            profiles.value = updated
            saveUsers(updated)
        }
        preferencesStore.setSessionLoggedIn(cred.uid, true)
        activeUid.value = cred.uid
        saveActiveUid(cred.uid)
        return Result.success(account)
    }

    override suspend fun resetPasswordWithOtp(
        phoneNumber: String,
        otpInput: String,
        newPasswordHash: String
    ): Result<Unit> {
        if (preferencesStore.findPhoneCredential(phoneNumber) == null) {
            return Result.failure(IllegalStateException("No registered account found for that phone number."))
        }
        val expectedOtp = pendingOtps.value[phoneNumber]?.first
            ?: return Result.failure(IllegalStateException("Please tap Send OTP for this phone number first."))
        if (expectedOtp != otpInput.trim()) {
            return Result.failure(IllegalArgumentException("Invalid OTP code. Check the SMS notification."))
        }
        pendingOtps.update { it - phoneNumber }
        preferencesStore.updatePhonePassword(phoneNumber, newPasswordHash)
        return Result.success(Unit)
    }

    override suspend fun changePassword(
        phoneNumber: String,
        currentPasswordHash: String,
        newPasswordHash: String
    ): Result<Unit> {
        val cred = preferencesStore.findPhoneCredential(phoneNumber)
            ?: return Result.failure(IllegalStateException("No registered account found for this phone number."))
        if (cred.passwordHash != currentPasswordHash) {
            return Result.failure(IllegalArgumentException("Current password is incorrect."))
        }
        preferencesStore.updatePhonePassword(phoneNumber, newPasswordHash)
        return Result.success(Unit)
    }

    override suspend fun setAccountPrivacy(
        uid: String,
        isPrivate: Boolean
    ): Result<UserAccount> {
        val current = profiles.value[uid] ?: return Result.failure(IllegalStateException("User not found"))
        val updatedAccount = current.copy(isPrivateAccount = isPrivate)
        val updatedProfiles = profiles.value + (uid to updatedAccount)
        profiles.value = updatedProfiles
        saveUsers(updatedProfiles)
        return Result.success(updatedAccount)
    }

    override suspend fun setAutoEngagement(
        uid: String,
        enabled: Boolean
    ): Result<UserAccount> {
        val current = profiles.value[uid] ?: return Result.failure(IllegalStateException("User not found"))
        val updatedAccount = current.copy(autoEngagementEnabled = enabled)
        val updatedProfiles = profiles.value + (uid to updatedAccount)
        profiles.value = updatedProfiles
        saveUsers(updatedProfiles)
        return Result.success(updatedAccount)
    }

    override suspend fun logoutActiveSession() {
        activeUid.value?.let { preferencesStore.setSessionLoggedIn(it, false) }
        activeUid.value = null
        saveActiveUid(null)
    }

    override suspend fun updateProfile(
        uid: String,
        fullName: String,
        username: String,
        email: String,
        dateOfBirth: String,
        gender: String,
        city: String,
        hometown: String,
        country: String,
        bio: String,
        avatarUriString: String?,
        coverBannerUriString: String?
    ): Result<UserAccount> {
        val current = profiles.value[uid] ?: return Result.failure(IllegalStateException("User not found"))
        val hasPaid = verificationPayments.value[uid] != null
        val persistedAvatar = avatarUriString?.let { persistLocalMedia(it, "avatar_$uid") }
        val persistedBanner = coverBannerUriString?.let { persistLocalMedia(it, "banner_$uid") }

        val draft = current.copy(
            fullName = fullName,
            username = username,
            email = email,
            dateOfBirth = dateOfBirth,
            gender = gender,
            city = city,
            hometown = hometown,
            country = country,
            bio = bio,
            avatarUriString = persistedAvatar,
            coverBannerUriString = persistedBanner
        )
        val autoVerified = hasPaid || current.isVerified || computeProfileCompletion(draft).isComplete
        val updatedAccount = draft.copy(isVerified = autoVerified)
        val updatedProfiles = profiles.value + (uid to updatedAccount)
        profiles.value = updatedProfiles
        saveUsers(updatedProfiles)

        preferencesStore.findPhoneCredential(current.phoneNumber)?.let { cred ->
            preferencesStore.savePhoneCredential(
                cred.copy(fullName = fullName, username = username)
            )
        }

        val updatedPosts = posts.value.map { post ->
            if (post.creator.id == uid) {
                post.copy(
                    creator = post.creator.copy(
                        fullName = fullName,
                        username = username,
                        isVerified = autoVerified,
                        avatarUriString = persistedAvatar
                    )
                )
            } else post
        }
        posts.value = updatedPosts
        savePosts(updatedPosts)

        val updatedStories = stories.value.map { story ->
            if (story.creator.id == uid) {
                story.copy(
                    creator = story.creator.copy(
                        fullName = fullName,
                        username = username,
                        isVerified = autoVerified,
                        avatarUriString = persistedAvatar
                    )
                )
            } else story
        }
        stories.value = updatedStories
        saveStories(updatedStories)
        return Result.success(updatedAccount)
    }

    override suspend fun submitVerificationPayment(
        user: UserAccount,
        method: PaymentMethod,
        senderPhone: String,
        transactionId: String
    ): Result<VerificationPaymentInfo> {
        val info = VerificationPaymentInfo(
            userId = user.id,
            feeBdt = VERIFIED_BADGE_FEE_BDT,
            paymentMethod = method,
            receiverNumber = VIBNESS_SEND_MONEY_NUMBER,
            senderPhoneNumber = senderPhone,
            transactionId = transactionId,
            statusLabel = "Verified Badge Active",
            submittedAt = nowFormatted()
        )
        val updatedPays = verificationPayments.value + (user.id to info)
        verificationPayments.value = updatedPays
        saveVerificationPayments(updatedPays)

        val current = profiles.value[user.id] ?: user
        val updatedProfiles = profiles.value + (user.id to current.copy(isVerified = true))
        profiles.value = updatedProfiles
        saveUsers(updatedProfiles)

        val updatedPosts = posts.value.map { post ->
            if (post.creator.id == user.id) {
                post.copy(creator = post.creator.copy(isVerified = true))
            } else post
        }
        posts.value = updatedPosts
        savePosts(updatedPosts)

        val updatedStories = stories.value.map { story ->
            if (story.creator.id == user.id) {
                story.copy(creator = story.creator.copy(isVerified = true))
            } else story
        }
        stories.value = updatedStories
        saveStories(updatedStories)
        return Result.success(info)
    }

    override suspend fun createPost(
        user: UserAccount,
        type: ContentType,
        title: String,
        caption: String,
        keywords: List<String>,
        hashtags: List<String>,
        durationText: String,
        mediaUriString: String?,
        audience: PostAudience
    ): Result<Unit> {
        val persistedMedia = mediaUriString?.let {
            persistLocalMedia(it, "post_${type.name.lowercase()}")
        }
        val post = VibnessPost(
            id = "post_${UUID.randomUUID()}",
            creator = CreatorSummary(
                id = user.id,
                fullName = user.fullName,
                username = user.username,
                isVerified = user.isVerified,
                avatarUriString = user.avatarUriString
            ),
            type = type,
            title = title,
            caption = caption,
            keywords = keywords,
            hashtags = hashtags,
            durationText = durationText,
            mediaUriString = persistedMedia,
            createdAt = nowFormatted(),
            createdAtMillis = System.currentTimeMillis(),
            viewsCount = 1,
            audience = audience
        )
        val updated = listOf(post) + posts.value
        posts.value = updated
        savePosts(updated)
        return Result.success(Unit)
    }

    override suspend fun editPost(
        postId: String,
        title: String,
        caption: String,
        keywords: List<String>,
        hashtags: List<String>,
        audience: PostAudience
    ): Result<Unit> {
        val updated = posts.value.map { post ->
            if (post.id == postId) {
                post.copy(
                    title = title,
                    caption = caption,
                    keywords = keywords,
                    hashtags = hashtags,
                    audience = audience
                )
            } else post
        }
        posts.value = updated
        savePosts(updated)
        return Result.success(Unit)
    }

    override suspend fun toggleFollow(
        currentUid: String,
        targetUid: String
    ): Result<Boolean> {
        if (currentUid == targetUid) return Result.failure(IllegalArgumentException("Cannot follow yourself"))
        val current = profiles.value[currentUid] ?: return Result.failure(IllegalStateException("User not found"))
        val alreadyFollowing = current.followingUserIds.contains(targetUid)
        val updatedFollowingIds = if (alreadyFollowing) {
            current.followingUserIds - targetUid
        } else {
            (current.followingUserIds + targetUid).distinct()
        }
        val updatedFollowingCount = if (alreadyFollowing) {
            (current.followingCount - 1).coerceAtLeast(0)
        } else {
            current.followingCount + 1
        }
        val updatedProfiles = profiles.value.toMutableMap()
        updatedProfiles[currentUid] = current.copy(
            followingUserIds = updatedFollowingIds,
            followingCount = updatedFollowingCount
        )
        profiles.value[targetUid]?.let { target ->
            val targetFollowers = if (alreadyFollowing) {
                (target.followersCount - 1).coerceAtLeast(0)
            } else {
                target.followersCount + 1
            }
            updatedProfiles[targetUid] = target.copy(followersCount = targetFollowers)
        }
        profiles.value = updatedProfiles
        saveUsers(updatedProfiles)
        return Result.success(!alreadyFollowing)
    }

    override suspend fun createStory(
        user: UserAccount,
        caption: String,
        mediaUriString: String?,
        themeIndex: Int
    ): Result<StoryItem> {
        val persistedMedia = mediaUriString?.let {
            persistLocalMedia(it, "story_${user.id}")
        }
        val now = System.currentTimeMillis()
        val story = StoryItem(
            id = "story_${UUID.randomUUID()}",
            creator = CreatorSummary(
                id = user.id,
                fullName = user.fullName,
                username = user.username,
                isVerified = user.isVerified,
                avatarUriString = user.avatarUriString
            ),
            caption = caption,
            mediaUriString = persistedMedia,
            themeIndex = themeIndex,
            createdAt = nowFormatted(),
            createdAtMillis = now,
            expiresAtMillis = now + 24L * 60L * 60L * 1000L,
            viewerIds = listOf(user.id),
            viewsCount = 1
        )
        val updated = listOf(story) + stories.value
        stories.value = updated
        saveStories(updated)
        return Result.success(story)
    }

    override suspend fun deleteStory(storyId: String): Result<Unit> {
        val updated = stories.value.filterNot { it.id == storyId }
        stories.value = updated
        saveStories(updated)
        return Result.success(Unit)
    }

    override suspend fun recordStoryView(storyId: String, viewerId: String): Result<Unit> {
        val updated = stories.value.map { story ->
            if (story.id == storyId) {
                story.copy(
                    viewerIds = (story.viewerIds + viewerId).distinct(),
                    viewsCount = story.viewsCount + 1
                )
            } else story
        }
        stories.value = updated
        saveStories(updated)
        return Result.success(Unit)
    }

    override suspend fun deletePost(postId: String): Result<Unit> {
        val updated = posts.value.filterNot { it.id == postId }
        posts.value = updated
        savePosts(updated)
        return Result.success(Unit)
    }

    override suspend fun toggleLike(postId: String, uid: String, currentlyLiked: Boolean): Result<Unit> {
        val updated = posts.value.map { post ->
            if (post.id == postId) {
                val likes = if (currentlyLiked) post.likedByUserIds - uid else (post.likedByUserIds + uid).distinct()
                post.copy(likedByUserIds = likes)
            } else post
        }
        posts.value = updated
        savePosts(updated)
        return Result.success(Unit)
    }

    override suspend fun sharePost(postId: String, currentShares: Int): Result<Unit> {
        val updated = posts.value.map { post ->
            if (post.id == postId) post.copy(sharesCount = currentShares + 1) else post
        }
        posts.value = updated
        savePosts(updated)
        return Result.success(Unit)
    }

    override suspend fun recordPostView(postId: String, currentViews: Int): Result<Unit> {
        val updated = posts.value.map { post ->
            if (post.id == postId) post.copy(viewsCount = currentViews + 1) else post
        }
        posts.value = updated
        savePosts(updated)
        return Result.success(Unit)
    }

    override suspend fun incrementPostViews(postId: String, delta: Int): Result<Unit> {
        if (delta <= 0) return Result.success(Unit)
        val updated = posts.value.map { post ->
            if (post.id == postId) post.copy(viewsCount = post.viewsCount + delta) else post
        }
        posts.value = updated
        savePosts(updated)
        return Result.success(Unit)
    }

    override suspend fun addSimulatedLike(postId: String, simUserId: String): Result<Unit> {
        val updated = posts.value.map { post ->
            if (post.id == postId && !post.likedByUserIds.contains(simUserId)) {
                post.copy(likedByUserIds = post.likedByUserIds + simUserId)
            } else post
        }
        posts.value = updated
        savePosts(updated)
        return Result.success(Unit)
    }

    override suspend fun incrementFollowers(uid: String, delta: Int): Result<Unit> {
        if (delta <= 0) return Result.success(Unit)
        val current = profiles.value[uid] ?: return Result.failure(IllegalStateException("User not found"))
        val updatedProfiles = profiles.value + (uid to current.copy(followersCount = current.followersCount + delta))
        profiles.value = updatedProfiles
        saveUsers(updatedProfiles)
        return Result.success(Unit)
    }

    override suspend fun addComment(postId: String, user: UserAccount, text: String): Result<Unit> {
        val comment = CommentItem(
            id = "cmt_${UUID.randomUUID()}",
            authorId = user.id,
            authorName = user.fullName,
            authorHandle = user.username,
            isVerified = user.isVerified,
            text = text,
            timestamp = nowFormatted()
        )
        val updated = posts.value.map { post ->
            if (post.id == postId) post.copy(comments = post.comments + comment) else post
        }
        posts.value = updated
        savePosts(updated)
        return Result.success(Unit)
    }

    override suspend fun submitPromotion(
        user: UserAccount,
        post: VibnessPost,
        durationDays: Int,
        budgetBdt: Int,
        estimatedReach: String,
        method: PaymentMethod,
        senderPhone: String,
        transactionId: String
    ): Result<PromotionInfo> {
        val promo = PromotionInfo(
            postId = post.id,
            durationDays = durationDays,
            budgetBdt = budgetBdt,
            estimatedReach = estimatedReach,
            paymentMethod = method,
            receiverNumber = VIBNESS_SEND_MONEY_NUMBER,
            senderPhoneNumber = senderPhone,
            transactionId = transactionId,
            statusLabel = "Promoted (Pending Verification / Active)",
            submittedAt = nowFormatted()
        )
        val updatedPromos = promotions.value.toMutableMap()
        updatedPromos[user.id] = listOf(promo) + updatedPromos[user.id].orEmpty()
        promotions.value = updatedPromos
        savePromotions(updatedPromos)

        val updatedPosts = posts.value.map { p ->
            if (p.id == post.id) p.copy(promotionInfo = promo) else p
        }
        posts.value = updatedPosts
        savePosts(updatedPosts)
        return Result.success(promo)
    }

    override suspend fun startOrOpenChat(
        currentUser: UserAccount,
        recipient: UserAccount?,
        fallbackQuery: String
    ): Result<String> {
        val targetId = recipient?.id ?: "ext_${fallbackQuery.lowercase().replace(Regex("[^a-z0-9_]"), "_")}"
        val targetName = recipient?.fullName ?: fallbackQuery.removePrefix("@")
        val targetHandle = recipient?.username ?: if (fallbackQuery.startsWith("@")) fallbackQuery else "@$fallbackQuery"

        val existing = chats.value.firstOrNull {
            it.participantIds.contains(currentUser.id) &&
                it.participantHandle.equals(targetHandle, ignoreCase = true)
        }
        if (existing != null) return Result.success(existing.id)

        val chatId = "chat_${UUID.randomUUID()}"
        val thread = ChatThread(
            id = chatId,
            participantIds = listOf(currentUser.id, targetId).distinct(),
            participantName = if (targetId == currentUser.id) "${currentUser.fullName} (Notes)" else targetName,
            participantHandle = targetHandle,
            participantVerified = recipient?.isVerified ?: false,
            participantAvatarUri = recipient?.avatarUriString,
            messages = emptyList()
        )
        val updated = listOf(thread) + chats.value
        chats.value = updated
        saveChats(updated)
        return Result.success(chatId)
    }

    override suspend fun sendMessage(
        chatId: String,
        senderId: String,
        memberUids: List<String>,
        text: String,
        messageType: ChatMessageType,
        voiceDurationSec: Int,
        voiceUriString: String?,
        attachmentUriString: String?,
        attachmentName: String?,
        attachmentMimeType: String?
    ): Result<Unit> {
        val persistedAttachment = attachmentUriString?.let {
            persistLocalMedia(it, "chat_${messageType.name.lowercase()}")
        }
        val msg = ChatMessage(
            id = "msg_${UUID.randomUUID()}",
            senderId = senderId,
            text = text,
            timestamp = nowFormatted(),
            createdAtMillis = System.currentTimeMillis(),
            messageType = messageType,
            voiceDurationSec = voiceDurationSec,
            voiceUriString = voiceUriString,
            attachmentUriString = persistedAttachment,
            attachmentName = attachmentName,
            attachmentMimeType = attachmentMimeType
        )
        val updatedMessages = chatMessages.value.toMutableMap()
        updatedMessages[chatId] = updatedMessages[chatId].orEmpty() + msg
        chatMessages.value = updatedMessages
        saveMessages(updatedMessages)

        val updatedChats = chats.value.map { thread ->
            if (thread.id == chatId) {
                thread.copy(lastMessagePreview = text, messages = thread.messages + msg)
            } else thread
        }
        chats.value = updatedChats
        saveChats(updatedChats)
        return Result.success(Unit)
    }

    override fun persistLocalMedia(uriString: String, prefix: String): String {
        return try {
            val uri = Uri.parse(uriString)
            if (uri.scheme == "file" || uri.scheme == "http" || uri.scheme == "https") return uriString
            val dir = File(context.filesDir, "vibness_media").apply { mkdirs() }
            val mime = context.contentResolver.getType(uri).orEmpty()
            val ext = when {
                mime.contains("video") -> "mp4"
                mime.contains("audio") -> "m4a"
                mime.contains("pdf") -> "pdf"
                mime.contains("image/png") -> "png"
                mime.contains("image/webp") -> "webp"
                mime.contains("image") -> "jpg"
                mime.contains("text") -> "txt"
                else -> "bin"
            }
            val outFile = File(dir, "${prefix}_${System.currentTimeMillis()}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output -> input.copyTo(output) }
            }
            if (outFile.exists() && outFile.length() > 0) Uri.fromFile(outFile).toString() else uriString
        } catch (_: Exception) {
            uriString
        }
    }

    private fun nowFormatted(): String =
        SimpleDateFormat("MMM d • h:mm a", Locale.getDefault()).format(Date())

    private fun loadActiveUid(): String? = prefs.getString("active_uid", null)

    private fun saveActiveUid(uid: String?) {
        prefs.edit().putString("active_uid", uid).apply()
    }

    private fun loadUsers(): Map<String, UserAccount> {
        val raw = prefs.getString("users_json", null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, UserAccount>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val u = obj.getJSONObject(id)
                result[id] = UserAccount(
                    id = id,
                    fullName = u.optString("fullName"),
                    username = u.optString("username"),
                    phoneNumber = u.optString("phoneNumber"),
                    email = u.optString("email"),
                    dateOfBirth = u.optString("dateOfBirth"),
                    gender = u.optString("gender"),
                    city = u.optString("city"),
                    hometown = u.optString("hometown"),
                    country = u.optString("country"),
                    bio = u.optString("bio"),
                    isVerified = u.optBoolean("isVerified", false),
                    isPhoneVerified = u.optBoolean("isPhoneVerified", true),
                    isPrivateAccount = u.optBoolean("isPrivateAccount", false),
                    autoEngagementEnabled = u.optBoolean("autoEngagementEnabled", true),
                    avatarUriString = u.optString("avatarUriString").ifBlank { null },
                    coverBannerUriString = u.optString("coverBannerUriString").ifBlank { null },
                    createdAt = u.optString("createdAt"),
                    followersCount = u.optInt("followersCount", 0),
                    followingCount = u.optInt("followingCount", 0),
                    followingUserIds = jsonArrayToStrings(u.optJSONArray("followingUserIds"))
                )
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun saveUsers(map: Map<String, UserAccount>) {
        val obj = JSONObject()
        map.forEach { (id, u) ->
            obj.put(
                id,
                JSONObject().apply {
                    put("id", u.id)
                    put("fullName", u.fullName)
                    put("username", u.username)
                    put("phoneNumber", u.phoneNumber)
                    put("email", u.email)
                    put("dateOfBirth", u.dateOfBirth)
                    put("gender", u.gender)
                    put("city", u.city)
                    put("hometown", u.hometown)
                    put("country", u.country)
                    put("bio", u.bio)
                    put("isVerified", u.isVerified)
                    put("isPhoneVerified", u.isPhoneVerified)
                    put("isPrivateAccount", u.isPrivateAccount)
                    put("autoEngagementEnabled", u.autoEngagementEnabled)
                    put("avatarUriString", u.avatarUriString ?: "")
                    put("coverBannerUriString", u.coverBannerUriString ?: "")
                    put("createdAt", u.createdAt)
                    put("followersCount", u.followersCount)
                    put("followingCount", u.followingCount)
                    put("followingUserIds", JSONArray(u.followingUserIds))
                }
            )
        }
        prefs.edit().putString("users_json", obj.toString()).apply()
    }

    private fun loadPosts(): List<VibnessPost> {
        val raw = prefs.getString("posts_json", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val c = o.getJSONObject("creator")
                    val promoObj = o.optJSONObject("promotionInfo")
                    val promo = promoObj?.let { p ->
                        PromotionInfo(
                            postId = p.optString("postId"),
                            durationDays = p.optInt("durationDays"),
                            budgetBdt = p.optInt("budgetBdt"),
                            estimatedReach = p.optString("estimatedReach"),
                            paymentMethod = runCatching {
                                PaymentMethod.valueOf(p.optString("paymentMethod"))
                            }.getOrDefault(PaymentMethod.BKASH),
                            receiverNumber = p.optString("receiverNumber", VIBNESS_SEND_MONEY_NUMBER),
                            senderPhoneNumber = p.optString("senderPhoneNumber"),
                            transactionId = p.optString("transactionId"),
                            statusLabel = p.optString("statusLabel"),
                            submittedAt = p.optString("submittedAt")
                        )
                    }
                    val cmtsArr = o.optJSONArray("comments") ?: JSONArray()
                    val comments = buildList {
                        for (j in 0 until cmtsArr.length()) {
                            val cm = cmtsArr.getJSONObject(j)
                            add(
                                CommentItem(
                                    id = cm.optString("id"),
                                    authorId = cm.optString("authorId"),
                                    authorName = cm.optString("authorName"),
                                    authorHandle = cm.optString("authorHandle"),
                                    isVerified = cm.optBoolean("isVerified", false),
                                    text = cm.optString("text"),
                                    timestamp = cm.optString("timestamp")
                                )
                            )
                        }
                    }
                    add(
                        VibnessPost(
                            id = o.getString("id"),
                            creator = CreatorSummary(
                                id = c.optString("id"),
                                fullName = c.optString("fullName"),
                                username = c.optString("username"),
                                isVerified = c.optBoolean("isVerified", false),
                                avatarUriString = c.optString("avatarUriString").ifBlank { null }
                            ),
                            type = runCatching { ContentType.valueOf(o.optString("type")) }
                                .getOrDefault(ContentType.TEXT),
                            title = o.optString("title"),
                            caption = o.optString("caption"),
                            keywords = jsonArrayToStrings(o.optJSONArray("keywords")),
                            hashtags = jsonArrayToStrings(o.optJSONArray("hashtags")),
                            durationText = o.optString("durationText"),
                            mediaUriString = o.optString("mediaUriString").ifBlank { null },
                            createdAt = o.optString("createdAt"),
                            createdAtMillis = o.optLong("createdAtMillis", 0L),
                            likedByUserIds = jsonArrayToStrings(o.optJSONArray("likedByUserIds")),
                            comments = comments,
                            sharesCount = o.optInt("sharesCount", 0),
                            viewsCount = o.optInt("viewsCount", 0),
                            promotionInfo = promo,
                            audience = runCatching {
                                PostAudience.valueOf(o.optString("audience", PostAudience.PUBLIC.name))
                            }.getOrDefault(PostAudience.PUBLIC)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun savePosts(list: List<VibnessPost>) {
        val arr = JSONArray()
        list.forEach { post ->
            val o = JSONObject().apply {
                put("id", post.id)
                put(
                    "creator",
                    JSONObject().apply {
                        put("id", post.creator.id)
                        put("fullName", post.creator.fullName)
                        put("username", post.creator.username)
                        put("isVerified", post.creator.isVerified)
                        put("avatarUriString", post.creator.avatarUriString ?: "")
                    }
                )
                put("type", post.type.name)
                put("title", post.title)
                put("caption", post.caption)
                put("keywords", JSONArray(post.keywords))
                put("hashtags", JSONArray(post.hashtags))
                put("durationText", post.durationText)
                put("mediaUriString", post.mediaUriString ?: "")
                put("createdAt", post.createdAt)
                put("createdAtMillis", post.createdAtMillis)
                put("likedByUserIds", JSONArray(post.likedByUserIds))
                put("sharesCount", post.sharesCount)
                put("viewsCount", post.viewsCount)
                put("audience", post.audience.name)
                val cmts = JSONArray()
                post.comments.forEach { cm ->
                    cmts.put(
                        JSONObject().apply {
                            put("id", cm.id)
                            put("authorId", cm.authorId)
                            put("authorName", cm.authorName)
                            put("authorHandle", cm.authorHandle)
                            put("isVerified", cm.isVerified)
                            put("text", cm.text)
                            put("timestamp", cm.timestamp)
                        }
                    )
                }
                put("comments", cmts)
                post.promotionInfo?.let { p ->
                    put(
                        "promotionInfo",
                        JSONObject().apply {
                            put("postId", p.postId)
                            put("durationDays", p.durationDays)
                            put("budgetBdt", p.budgetBdt)
                            put("estimatedReach", p.estimatedReach)
                            put("paymentMethod", p.paymentMethod.name)
                            put("receiverNumber", p.receiverNumber)
                            put("senderPhoneNumber", p.senderPhoneNumber)
                            put("transactionId", p.transactionId)
                            put("statusLabel", p.statusLabel)
                            put("submittedAt", p.submittedAt)
                        }
                    )
                }
            }
            arr.put(o)
        }
        prefs.edit().putString("posts_json", arr.toString()).apply()
    }

    private fun loadChats(): List<ChatThread> {
        val raw = prefs.getString("chats_json", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        ChatThread(
                            id = o.getString("id"),
                            participantIds = jsonArrayToStrings(o.optJSONArray("participantIds")),
                            participantName = o.optString("participantName"),
                            participantHandle = o.optString("participantHandle"),
                            participantVerified = o.optBoolean("participantVerified", false),
                            participantAvatarUri = o.optString("participantAvatarUri").ifBlank { null },
                            lastMessagePreview = o.optString("lastMessagePreview"),
                            messages = emptyList()
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveChats(list: List<ChatThread>) {
        val arr = JSONArray()
        list.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("participantIds", JSONArray(t.participantIds))
                    put("participantName", t.participantName)
                    put("participantHandle", t.participantHandle)
                    put("participantVerified", t.participantVerified)
                    put("participantAvatarUri", t.participantAvatarUri ?: "")
                    put("lastMessagePreview", t.lastMessagePreview)
                }
            )
        }
        prefs.edit().putString("chats_json", arr.toString()).apply()
    }

    private fun loadMessages(): Map<String, List<ChatMessage>> {
        val raw = prefs.getString("messages_json", null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, List<ChatMessage>>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val chatId = keys.next()
                val arr = obj.getJSONArray(chatId)
                result[chatId] = buildList {
                    for (i in 0 until arr.length()) {
                        val m = arr.getJSONObject(i)
                        add(
                            ChatMessage(
                                id = m.getString("id"),
                                senderId = m.optString("senderId"),
                                text = m.optString("text"),
                                timestamp = m.optString("timestamp"),
                                createdAtMillis = m.optLong("createdAtMillis", 0L),
                                messageType = runCatching {
                                    ChatMessageType.valueOf(m.optString("messageType", "TEXT"))
                                }.getOrDefault(ChatMessageType.TEXT),
                                voiceDurationSec = m.optInt("voiceDurationSec", 0),
                                voiceUriString = m.optString("voiceUriString").ifBlank { null },
                                attachmentUriString = m.optString("attachmentUriString").ifBlank { null },
                                attachmentName = m.optString("attachmentName").ifBlank { null },
                                attachmentMimeType = m.optString("attachmentMimeType").ifBlank { null }
                            )
                        )
                    }
                }
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun saveMessages(map: Map<String, List<ChatMessage>>) {
        val obj = JSONObject()
        map.forEach { (chatId, list) ->
            val arr = JSONArray()
            list.forEach { m ->
                arr.put(
                    JSONObject().apply {
                        put("id", m.id)
                        put("senderId", m.senderId)
                        put("text", m.text)
                        put("timestamp", m.timestamp)
                        put("createdAtMillis", m.createdAtMillis)
                        put("messageType", m.messageType.name)
                        put("voiceDurationSec", m.voiceDurationSec)
                        put("voiceUriString", m.voiceUriString ?: "")
                        put("attachmentUriString", m.attachmentUriString ?: "")
                        put("attachmentName", m.attachmentName ?: "")
                        put("attachmentMimeType", m.attachmentMimeType ?: "")
                    }
                )
            }
            obj.put(chatId, arr)
        }
        prefs.edit().putString("messages_json", obj.toString()).apply()
    }

    private fun loadPromotions(): Map<String, List<PromotionInfo>> {
        val raw = prefs.getString("promotions_json", null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, List<PromotionInfo>>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val uid = keys.next()
                val arr = obj.getJSONArray(uid)
                result[uid] = buildList {
                    for (i in 0 until arr.length()) {
                        val p = arr.getJSONObject(i)
                        add(
                            PromotionInfo(
                                postId = p.optString("postId"),
                                durationDays = p.optInt("durationDays"),
                                budgetBdt = p.optInt("budgetBdt"),
                                estimatedReach = p.optString("estimatedReach"),
                                paymentMethod = runCatching {
                                    PaymentMethod.valueOf(p.optString("paymentMethod"))
                                }.getOrDefault(PaymentMethod.BKASH),
                                receiverNumber = p.optString("receiverNumber", VIBNESS_SEND_MONEY_NUMBER),
                                senderPhoneNumber = p.optString("senderPhoneNumber"),
                                transactionId = p.optString("transactionId"),
                                statusLabel = p.optString("statusLabel"),
                                submittedAt = p.optString("submittedAt")
                            )
                        )
                    }
                }
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun savePromotions(map: Map<String, List<PromotionInfo>>) {
        val obj = JSONObject()
        map.forEach { (uid, list) ->
            val arr = JSONArray()
            list.forEach { p ->
                arr.put(
                    JSONObject().apply {
                        put("postId", p.postId)
                        put("durationDays", p.durationDays)
                        put("budgetBdt", p.budgetBdt)
                        put("estimatedReach", p.estimatedReach)
                        put("paymentMethod", p.paymentMethod.name)
                        put("receiverNumber", p.receiverNumber)
                        put("senderPhoneNumber", p.senderPhoneNumber)
                        put("transactionId", p.transactionId)
                        put("statusLabel", p.statusLabel)
                        put("submittedAt", p.submittedAt)
                    }
                )
            }
            obj.put(uid, arr)
        }
        prefs.edit().putString("promotions_json", obj.toString()).apply()
    }

    private fun loadVerificationPayments(): Map<String, VerificationPaymentInfo> {
        val raw = prefs.getString("verification_payments_json", null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, VerificationPaymentInfo>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val uid = keys.next()
                val v = obj.getJSONObject(uid)
                result[uid] = VerificationPaymentInfo(
                    userId = uid,
                    feeBdt = v.optInt("feeBdt", VERIFIED_BADGE_FEE_BDT),
                    paymentMethod = runCatching {
                        PaymentMethod.valueOf(v.optString("paymentMethod"))
                    }.getOrDefault(PaymentMethod.BKASH),
                    receiverNumber = v.optString("receiverNumber", VIBNESS_SEND_MONEY_NUMBER),
                    senderPhoneNumber = v.optString("senderPhoneNumber"),
                    transactionId = v.optString("transactionId"),
                    statusLabel = v.optString("statusLabel"),
                    submittedAt = v.optString("submittedAt")
                )
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun saveVerificationPayments(map: Map<String, VerificationPaymentInfo>) {
        val obj = JSONObject()
        map.forEach { (uid, v) ->
            obj.put(
                uid,
                JSONObject().apply {
                    put("feeBdt", v.feeBdt)
                    put("paymentMethod", v.paymentMethod.name)
                    put("receiverNumber", v.receiverNumber)
                    put("senderPhoneNumber", v.senderPhoneNumber)
                    put("transactionId", v.transactionId)
                    put("statusLabel", v.statusLabel)
                    put("submittedAt", v.submittedAt)
                }
            )
        }
        prefs.edit().putString("verification_payments_json", obj.toString()).apply()
    }

    private fun loadStories(): List<StoryItem> {
        val raw = prefs.getString("stories_json", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            val now = System.currentTimeMillis()
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val c = o.getJSONObject("creator")
                    val expires = o.optLong("expiresAtMillis", 0L)
                    if (expires > 0L && now > expires) continue
                    add(
                        StoryItem(
                            id = o.getString("id"),
                            creator = CreatorSummary(
                                id = c.optString("id"),
                                fullName = c.optString("fullName"),
                                username = c.optString("username"),
                                isVerified = c.optBoolean("isVerified", false),
                                avatarUriString = c.optString("avatarUriString").ifBlank { null }
                            ),
                            caption = o.optString("caption"),
                            mediaUriString = o.optString("mediaUriString").ifBlank { null },
                            themeIndex = o.optInt("themeIndex", 0),
                            createdAt = o.optString("createdAt"),
                            createdAtMillis = o.optLong("createdAtMillis", 0L),
                            expiresAtMillis = expires,
                            viewerIds = jsonArrayToStrings(o.optJSONArray("viewerIds")),
                            viewsCount = o.optInt("viewsCount", 1)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveStories(list: List<StoryItem>) {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put(
                        "creator",
                        JSONObject().apply {
                            put("id", s.creator.id)
                            put("fullName", s.creator.fullName)
                            put("username", s.creator.username)
                            put("isVerified", s.creator.isVerified)
                            put("avatarUriString", s.creator.avatarUriString ?: "")
                        }
                    )
                    put("caption", s.caption)
                    put("mediaUriString", s.mediaUriString ?: "")
                    put("themeIndex", s.themeIndex)
                    put("createdAt", s.createdAt)
                    put("createdAtMillis", s.createdAtMillis)
                    put("expiresAtMillis", s.expiresAtMillis)
                    put("viewerIds", JSONArray(s.viewerIds))
                    put("viewsCount", s.viewsCount)
                }
            )
        }
        prefs.edit().putString("stories_json", arr.toString()).apply()
    }

    private fun jsonArrayToStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val v = arr.optString(i)
                if (v.isNotEmpty()) add(v)
            }
        }
    }
}
