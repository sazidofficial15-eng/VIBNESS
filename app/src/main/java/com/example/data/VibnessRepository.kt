package com.example.data

import android.content.Context
import com.example.model.ChatMessage
import com.example.model.ChatMessageType
import com.example.model.ChatThread
import com.example.model.CommentItem
import com.example.model.ContentType
import com.example.model.CreatorSummary
import com.example.model.NotificationItem
import com.example.model.PaymentMethod
import com.example.model.PostAudience
import com.example.model.PromotionInfo
import com.example.model.StoryItem
import com.example.model.UserAccount
import com.example.model.VERIFIED_BADGE_FEE_BDT
import com.example.model.VIBNESS_SEND_MONEY_NUMBER
import com.example.model.VerificationPaymentInfo
import com.example.model.VibnessPost
import com.example.model.ViewerSignals
import com.example.model.computeProfileCompletion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID

data class LocalCredentialRecord(
    val uid: String,
    val fullName: String,
    val username: String,
    val phoneNumber: String,
    val passwordHash: String
)

interface LocalPreferencesStore {
    fun loadSignals(uid: String): ViewerSignals
    fun saveSignals(uid: String, signals: ViewerSignals)
    fun loadNotifications(uid: String): List<NotificationItem>
    fun saveNotifications(uid: String, items: List<NotificationItem>)
    fun savePhoneCredential(record: LocalCredentialRecord)
    fun findPhoneCredential(phoneNumber: String): LocalCredentialRecord?
    fun updatePhonePassword(phoneNumber: String, newPasswordHash: String): Boolean
    fun isSessionLoggedIn(uid: String): Boolean
    fun setSessionLoggedIn(uid: String, loggedIn: Boolean)
}

class InMemoryLocalPreferencesStore : LocalPreferencesStore {
    private val signalsMap = mutableMapOf<String, ViewerSignals>()
    private val notificationsMap = mutableMapOf<String, List<NotificationItem>>()
    private val phoneCreds = mutableMapOf<String, LocalCredentialRecord>()
    private val loggedInSessions = mutableMapOf<String, Boolean>()

    override fun loadSignals(uid: String): ViewerSignals = signalsMap[uid] ?: ViewerSignals()
    override fun saveSignals(uid: String, signals: ViewerSignals) {
        signalsMap[uid] = signals
    }

    override fun loadNotifications(uid: String): List<NotificationItem> = notificationsMap[uid].orEmpty()
    override fun saveNotifications(uid: String, items: List<NotificationItem>) {
        notificationsMap[uid] = items
    }

    override fun savePhoneCredential(record: LocalCredentialRecord) {
        phoneCreds[record.phoneNumber] = record
    }

    override fun findPhoneCredential(phoneNumber: String): LocalCredentialRecord? = phoneCreds[phoneNumber]

    override fun updatePhonePassword(phoneNumber: String, newPasswordHash: String): Boolean {
        val current = phoneCreds[phoneNumber] ?: return false
        phoneCreds[phoneNumber] = current.copy(passwordHash = newPasswordHash)
        return true
    }

    override fun isSessionLoggedIn(uid: String): Boolean = loggedInSessions[uid] ?: false
    override fun setSessionLoggedIn(uid: String, loggedIn: Boolean) {
        loggedInSessions[uid] = loggedIn
    }
}

class SharedPrefsLocalPreferencesStore(context: Context) : LocalPreferencesStore {
    private val prefs = context.getSharedPreferences("vibness_local_state_v2", Context.MODE_PRIVATE)

    override fun loadSignals(uid: String): ViewerSignals {
        val raw = prefs.getString("signals_$uid", null) ?: return ViewerSignals()
        return runCatching {
            val obj = JSONObject(raw)
            ViewerSignals(
                likedTags = jsonToDoubleMap(obj.optJSONObject("likedTags")),
                watchedTags = jsonToDoubleMap(obj.optJSONObject("watchedTags")),
                searchedTags = jsonToDoubleMap(obj.optJSONObject("searchedTags")),
                preferredCreators = jsonToDoubleMap(obj.optJSONObject("preferredCreators")),
                viewedPostIds = jsonToStringSet(obj.optJSONArray("viewedPostIds"))
            )
        }.getOrDefault(ViewerSignals())
    }

    override fun saveSignals(uid: String, signals: ViewerSignals) {
        val obj = JSONObject().apply {
            put("likedTags", doubleMapToJson(signals.likedTags))
            put("watchedTags", doubleMapToJson(signals.watchedTags))
            put("searchedTags", doubleMapToJson(signals.searchedTags))
            put("preferredCreators", doubleMapToJson(signals.preferredCreators))
            put("viewedPostIds", JSONArray(signals.viewedPostIds.toList()))
        }
        prefs.edit().putString("signals_$uid", obj.toString()).apply()
    }

    override fun loadNotifications(uid: String): List<NotificationItem> {
        val raw = prefs.getString("notifs_$uid", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val type = runCatching {
                        com.example.model.NotificationType.valueOf(o.optString("type", "SYSTEM"))
                    }.getOrDefault(com.example.model.NotificationType.SYSTEM)
                    add(
                        NotificationItem(
                            id = o.getString("id"),
                            type = type,
                            title = o.getString("title"),
                            message = o.getString("message"),
                            timestamp = o.getString("timestamp"),
                            relatedPostId = o.optString("relatedPostId").ifBlank { null },
                            relatedChatId = o.optString("relatedChatId").ifBlank { null },
                            isRead = o.optBoolean("isRead", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    override fun saveNotifications(uid: String, items: List<NotificationItem>) {
        val arr = JSONArray()
        items.take(50).forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("type", n.type.name)
                    put("title", n.title)
                    put("message", n.message)
                    put("timestamp", n.timestamp)
                    put("relatedPostId", n.relatedPostId ?: "")
                    put("relatedChatId", n.relatedChatId ?: "")
                    put("isRead", n.isRead)
                }
            )
        }
        prefs.edit().putString("notifs_$uid", arr.toString()).apply()
    }

    override fun savePhoneCredential(record: LocalCredentialRecord) {
        val obj = loadCredsObject()
        obj.put(
            record.phoneNumber,
            JSONObject().apply {
                put("uid", record.uid)
                put("fullName", record.fullName)
                put("username", record.username)
                put("phoneNumber", record.phoneNumber)
                put("passwordHash", record.passwordHash)
            }
        )
        prefs.edit().putString("phone_credentials", obj.toString()).apply()
    }

    override fun findPhoneCredential(phoneNumber: String): LocalCredentialRecord? {
        val obj = loadCredsObject()
        val entry = obj.optJSONObject(phoneNumber) ?: return null
        return LocalCredentialRecord(
            uid = entry.optString("uid"),
            fullName = entry.optString("fullName"),
            username = entry.optString("username"),
            phoneNumber = entry.optString("phoneNumber"),
            passwordHash = entry.optString("passwordHash")
        )
    }

    override fun updatePhonePassword(phoneNumber: String, newPasswordHash: String): Boolean {
        val existing = findPhoneCredential(phoneNumber) ?: return false
        savePhoneCredential(existing.copy(passwordHash = newPasswordHash))
        return true
    }

    override fun isSessionLoggedIn(uid: String): Boolean =
        prefs.getBoolean("session_logged_in_$uid", false)

    override fun setSessionLoggedIn(uid: String, loggedIn: Boolean) {
        prefs.edit().putBoolean("session_logged_in_$uid", loggedIn).apply()
    }

    private fun loadCredsObject(): JSONObject {
        val raw = prefs.getString("phone_credentials", null) ?: return JSONObject()
        return runCatching { JSONObject(raw) }.getOrDefault(JSONObject())
    }

    private fun doubleMapToJson(map: Map<String, Double>): JSONObject {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj
    }

    private fun jsonToDoubleMap(obj: JSONObject?): Map<String, Double> {
        if (obj == null) return emptyMap()
        val result = mutableMapOf<String, Double>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            result[k] = obj.optDouble(k, 0.0)
        }
        return result
    }

    private fun jsonToStringSet(arr: JSONArray?): Set<String> {
        if (arr == null) return emptySet()
        return buildSet {
            for (i in 0 until arr.length()) {
                add(arr.optString(i))
            }
        }
    }
}

fun hashPasswordSha256(password: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(password.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
}

interface VibnessRepository {
    val preferencesStore: LocalPreferencesStore

    fun observeActiveSessionUser(): Flow<UserAccount?>
    fun observeAllUsers(): Flow<List<UserAccount>>
    fun observePosts(): Flow<List<VibnessPost>>
    fun observeStories(): Flow<List<StoryItem>>
    fun observeChats(uid: String): Flow<List<ChatThread>>
    fun observeActiveChatMessages(chatId: String): Flow<List<ChatMessage>>
    fun observePromotions(uid: String): Flow<List<PromotionInfo>>
    fun observeVerificationPayment(uid: String): Flow<VerificationPaymentInfo?>

    suspend fun getActiveSessionUser(): UserAccount?

    suspend fun sendPhoneOtp(
        phoneNumber: String,
        otpCode: String,
        purpose: String,
        requireExistingAccount: Boolean
    ): Result<Unit>

    suspend fun checkPhoneOtp(
        phoneNumber: String,
        otpInput: String
    ): Result<Unit>

    suspend fun registerPhoneAccount(
        fullName: String,
        username: String,
        phoneNumber: String,
        email: String,
        dateOfBirth: String,
        gender: String,
        city: String = "",
        hometown: String = "",
        country: String = "",
        otpInput: String,
        passwordHash: String
    ): Result<UserAccount>

    suspend fun loginWithPhonePassword(
        phoneNumber: String,
        passwordHash: String
    ): Result<UserAccount>

    suspend fun resetPasswordWithOtp(
        phoneNumber: String,
        otpInput: String,
        newPasswordHash: String
    ): Result<Unit>

    suspend fun changePassword(
        phoneNumber: String,
        currentPasswordHash: String,
        newPasswordHash: String
    ): Result<Unit>

    suspend fun setAccountPrivacy(
        uid: String,
        isPrivate: Boolean
    ): Result<UserAccount>

    suspend fun setAutoEngagement(
        uid: String,
        enabled: Boolean
    ): Result<UserAccount>

    suspend fun logoutActiveSession()

    suspend fun updateProfile(
        uid: String,
        fullName: String,
        username: String,
        email: String,
        dateOfBirth: String,
        gender: String,
        city: String = "",
        hometown: String = "",
        country: String = "",
        bio: String,
        avatarUriString: String?,
        coverBannerUriString: String?
    ): Result<UserAccount>

    suspend fun submitVerificationPayment(
        user: UserAccount,
        method: PaymentMethod,
        senderPhone: String,
        transactionId: String
    ): Result<VerificationPaymentInfo>

    suspend fun createPost(
        user: UserAccount,
        type: ContentType,
        title: String,
        caption: String,
        keywords: List<String>,
        hashtags: List<String>,
        durationText: String,
        mediaUriString: String?,
        audience: PostAudience = PostAudience.PUBLIC
    ): Result<Unit>

    suspend fun editPost(
        postId: String,
        title: String,
        caption: String,
        keywords: List<String>,
        hashtags: List<String>,
        audience: PostAudience
    ): Result<Unit>

    suspend fun toggleFollow(
        currentUid: String,
        targetUid: String
    ): Result<Boolean>

    suspend fun createStory(
        user: UserAccount,
        caption: String,
        mediaUriString: String?,
        themeIndex: Int
    ): Result<StoryItem>

    suspend fun deleteStory(storyId: String): Result<Unit>

    suspend fun recordStoryView(storyId: String, viewerId: String): Result<Unit>

    suspend fun deletePost(postId: String): Result<Unit>

    suspend fun toggleLike(postId: String, uid: String, currentlyLiked: Boolean): Result<Unit>

    suspend fun sharePost(postId: String, currentShares: Int): Result<Unit>

    suspend fun recordPostView(postId: String, currentViews: Int): Result<Unit>

    suspend fun incrementPostViews(postId: String, delta: Int): Result<Unit>

    suspend fun addSimulatedLike(postId: String, simUserId: String): Result<Unit>

    suspend fun incrementFollowers(uid: String, delta: Int): Result<Unit>

    suspend fun addComment(postId: String, user: UserAccount, text: String): Result<Unit>

    suspend fun submitPromotion(
        user: UserAccount,
        post: VibnessPost,
        durationDays: Int,
        budgetBdt: Int,
        estimatedReach: String,
        method: PaymentMethod,
        senderPhone: String,
        transactionId: String
    ): Result<PromotionInfo>

    suspend fun startOrOpenChat(
        currentUser: UserAccount,
        recipient: UserAccount?,
        fallbackQuery: String
    ): Result<String>

    suspend fun sendMessage(
        chatId: String,
        senderId: String,
        memberUids: List<String>,
        text: String,
        messageType: ChatMessageType = ChatMessageType.TEXT,
        voiceDurationSec: Int = 0,
        voiceUriString: String? = null,
        attachmentUriString: String? = null,
        attachmentName: String? = null,
        attachmentMimeType: String? = null
    ): Result<Unit>

    fun persistLocalMedia(uriString: String, prefix: String): String
}

class InMemoryVibnessRepository : VibnessRepository {
    override val preferencesStore: LocalPreferencesStore = InMemoryLocalPreferencesStore()

    private val activeUid = MutableStateFlow<String?>(null)
    private val profiles = MutableStateFlow<Map<String, UserAccount>>(emptyMap())
    private val pendingOtps = MutableStateFlow<Map<String, Pair<String, String>>>(emptyMap())
    private val posts = MutableStateFlow<List<VibnessPost>>(emptyList())
    private val stories = MutableStateFlow<List<StoryItem>>(emptyList())
    private val chats = MutableStateFlow<List<ChatThread>>(emptyList())
    private val chatMessages = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())
    private val promotions = MutableStateFlow<Map<String, List<PromotionInfo>>>(emptyMap())
    private val verificationPayments = MutableStateFlow<Map<String, VerificationPaymentInfo>>(emptyMap())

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
            return Result.failure(IllegalStateException("No registered account found for that phone number."))
        }
        pendingOtps.update { it + (phoneNumber to (otpCode to purpose)) }
        return Result.success(Unit)
    }

    override suspend fun checkPhoneOtp(
        phoneNumber: String,
        otpInput: String
    ): Result<Unit> {
        val expectedOtp = pendingOtps.value[phoneNumber]?.first
            ?: return Result.failure(IllegalStateException("Please tap Send OTP first."))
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
            return Result.failure(IllegalStateException("Phone number already registered. Please log in."))
        }
        val expectedOtp = pendingOtps.value[phoneNumber]?.first
            ?: return Result.failure(IllegalStateException("Please tap Send OTP first."))
        if (expectedOtp != otpInput.trim()) {
            return Result.failure(IllegalArgumentException("Invalid OTP code."))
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
            isVerified = false,
            isPhoneVerified = true,
            isPrivateAccount = false,
            createdAt = "Just now"
        )
        val account = draft.copy(isVerified = computeProfileCompletion(draft).isComplete)
        pendingOtps.update { it - phoneNumber }
        profiles.update { it + (uid to account) }
        preferencesStore.savePhoneCredential(
            LocalCredentialRecord(uid, fullName, username, phoneNumber, passwordHash)
        )
        preferencesStore.setSessionLoggedIn(uid, true)
        activeUid.value = uid
        return Result.success(account)
    }

    override suspend fun loginWithPhonePassword(
        phoneNumber: String,
        passwordHash: String
    ): Result<UserAccount> {
        val localCred = preferencesStore.findPhoneCredential(phoneNumber)
            ?: return Result.failure(IllegalArgumentException("No account found for this phone number."))
        if (localCred.passwordHash != passwordHash) {
            return Result.failure(IllegalArgumentException("Incorrect phone number or password."))
        }

        val account = profiles.value[localCred.uid] ?: UserAccount(
            id = localCred.uid,
            fullName = localCred.fullName,
            username = localCred.username,
            phoneNumber = phoneNumber,
            isPhoneVerified = true
        )
        profiles.update { it + (localCred.uid to account) }
        preferencesStore.setSessionLoggedIn(localCred.uid, true)
        activeUid.value = localCred.uid
        return Result.success(account)
    }

    override suspend fun resetPasswordWithOtp(
        phoneNumber: String,
        otpInput: String,
        newPasswordHash: String
    ): Result<Unit> {
        if (preferencesStore.findPhoneCredential(phoneNumber) == null) {
            return Result.failure(IllegalStateException("No account registered for that phone number."))
        }
        val expectedOtp = pendingOtps.value[phoneNumber]?.first
            ?: return Result.failure(IllegalStateException("Tap Send OTP for this phone number first."))
        if (expectedOtp != otpInput.trim()) {
            return Result.failure(IllegalArgumentException("Invalid OTP code."))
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
            ?: return Result.failure(IllegalStateException("No account found for this phone number."))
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
        val updated = current.copy(isPrivateAccount = isPrivate)
        profiles.update { it + (uid to updated) }
        return Result.success(updated)
    }

    override suspend fun setAutoEngagement(
        uid: String,
        enabled: Boolean
    ): Result<UserAccount> {
        val current = profiles.value[uid] ?: return Result.failure(IllegalStateException("User not found"))
        val updated = current.copy(autoEngagementEnabled = enabled)
        profiles.update { it + (uid to updated) }
        return Result.success(updated)
    }

    override suspend fun logoutActiveSession() {
        activeUid.value?.let { preferencesStore.setSessionLoggedIn(it, false) }
        activeUid.value = null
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
            avatarUriString = avatarUriString,
            coverBannerUriString = coverBannerUriString
        )
        val autoVerified = hasPaid || current.isVerified || computeProfileCompletion(draft).isComplete
        val updated = draft.copy(isVerified = autoVerified)
        profiles.update { map ->
            val existingCred = preferencesStore.findPhoneCredential(current.phoneNumber)
            if (existingCred != null) {
                preferencesStore.savePhoneCredential(
                    existingCred.copy(fullName = fullName, username = username)
                )
            }
            map + (uid to updated)
        }
        posts.update { list ->
            list.map { post ->
                if (post.creator.id == uid) {
                    post.copy(
                        creator = post.creator.copy(
                            fullName = fullName,
                            username = username,
                            isVerified = autoVerified,
                            avatarUriString = avatarUriString
                        )
                    )
                } else post
            }
        }
        stories.update { list ->
            list.map { story ->
                if (story.creator.id == uid) {
                    story.copy(
                        creator = story.creator.copy(
                            fullName = fullName,
                            username = username,
                            isVerified = autoVerified,
                            avatarUriString = avatarUriString
                        )
                    )
                } else story
            }
        }
        return Result.success(updated)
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
            submittedAt = "Just now"
        )
        verificationPayments.update { it + (user.id to info) }
        profiles.update { map ->
            val current = map[user.id] ?: user
            map + (user.id to current.copy(isVerified = true))
        }
        posts.update { list ->
            list.map { post ->
                if (post.creator.id == user.id) {
                    post.copy(creator = post.creator.copy(isVerified = true))
                } else post
            }
        }
        stories.update { list ->
            list.map { story ->
                if (story.creator.id == user.id) {
                    story.copy(creator = story.creator.copy(isVerified = true))
                } else story
            }
        }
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
            mediaUriString = mediaUriString,
            createdAt = "Just now",
            createdAtMillis = System.currentTimeMillis(),
            viewsCount = 1,
            audience = audience
        )
        posts.update { listOf(post) + it }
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
        posts.update { list ->
            list.map { post ->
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
        }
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
        profiles.update { map ->
            val updated = map.toMutableMap()
            updated[currentUid] = current.copy(
                followingUserIds = updatedFollowingIds,
                followingCount = updatedFollowingCount
            )
            map[targetUid]?.let { target ->
                val targetFollowers = if (alreadyFollowing) {
                    (target.followersCount - 1).coerceAtLeast(0)
                } else {
                    target.followersCount + 1
                }
                updated[targetUid] = target.copy(followersCount = targetFollowers)
            }
            updated
        }
        return Result.success(!alreadyFollowing)
    }

    override suspend fun createStory(
        user: UserAccount,
        caption: String,
        mediaUriString: String?,
        themeIndex: Int
    ): Result<StoryItem> {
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
            mediaUriString = mediaUriString,
            themeIndex = themeIndex,
            createdAt = "Just now",
            createdAtMillis = now,
            expiresAtMillis = now + 24L * 60L * 60L * 1000L,
            viewerIds = listOf(user.id),
            viewsCount = 1
        )
        stories.update { listOf(story) + it }
        return Result.success(story)
    }

    override suspend fun deleteStory(storyId: String): Result<Unit> {
        stories.update { it.filterNot { s -> s.id == storyId } }
        return Result.success(Unit)
    }

    override suspend fun recordStoryView(storyId: String, viewerId: String): Result<Unit> {
        stories.update { list ->
            list.map { s ->
                if (s.id == storyId) {
                    val viewers = (s.viewerIds + viewerId).distinct()
                    s.copy(viewerIds = viewers, viewsCount = s.viewsCount + 1)
                } else s
            }
        }
        return Result.success(Unit)
    }

    override suspend fun deletePost(postId: String): Result<Unit> {
        posts.update { it.filterNot { p -> p.id == postId } }
        return Result.success(Unit)
    }

    override suspend fun toggleLike(postId: String, uid: String, currentlyLiked: Boolean): Result<Unit> {
        posts.update { list ->
            list.map { post ->
                if (post.id == postId) {
                    val updated = if (currentlyLiked) post.likedByUserIds - uid else (post.likedByUserIds + uid).distinct()
                    post.copy(likedByUserIds = updated)
                } else post
            }
        }
        return Result.success(Unit)
    }

    override suspend fun sharePost(postId: String, currentShares: Int): Result<Unit> {
        posts.update { list ->
            list.map { post ->
                if (post.id == postId) post.copy(sharesCount = currentShares + 1) else post
            }
        }
        return Result.success(Unit)
    }

    override suspend fun recordPostView(postId: String, currentViews: Int): Result<Unit> {
        posts.update { list ->
            list.map { post ->
                if (post.id == postId) post.copy(viewsCount = currentViews + 1) else post
            }
        }
        return Result.success(Unit)
    }

    override suspend fun incrementPostViews(postId: String, delta: Int): Result<Unit> {
        if (delta <= 0) return Result.success(Unit)
        posts.update { list ->
            list.map { post ->
                if (post.id == postId) post.copy(viewsCount = post.viewsCount + delta) else post
            }
        }
        return Result.success(Unit)
    }

    override suspend fun addSimulatedLike(postId: String, simUserId: String): Result<Unit> {
        posts.update { list ->
            list.map { post ->
                if (post.id == postId && !post.likedByUserIds.contains(simUserId)) {
                    post.copy(likedByUserIds = post.likedByUserIds + simUserId)
                } else post
            }
        }
        return Result.success(Unit)
    }

    override suspend fun incrementFollowers(uid: String, delta: Int): Result<Unit> {
        if (delta <= 0) return Result.success(Unit)
        profiles.update { map ->
            val current = map[uid] ?: return@update map
            map + (uid to current.copy(followersCount = current.followersCount + delta))
        }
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
            timestamp = "Just now"
        )
        posts.update { list ->
            list.map { post ->
                if (post.id == postId) post.copy(comments = post.comments + comment) else post
            }
        }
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
            submittedAt = "Just now"
        )
        promotions.update { map ->
            val current = map[user.id].orEmpty()
            map + (user.id to (listOf(promo) + current))
        }
        posts.update { list ->
            list.map { p -> if (p.id == post.id) p.copy(promotionInfo = promo) else p }
        }
        return Result.success(promo)
    }

    override suspend fun startOrOpenChat(
        currentUser: UserAccount,
        recipient: UserAccount?,
        fallbackQuery: String
    ): Result<String> {
        val targetId = recipient?.id ?: "ext_${fallbackQuery.lowercase().replace(" ", "_")}"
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
        chats.update { listOf(thread) + it }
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
        val msg = ChatMessage(
            id = "msg_${UUID.randomUUID()}",
            senderId = senderId,
            text = text,
            timestamp = "Now",
            createdAtMillis = System.currentTimeMillis(),
            messageType = messageType,
            voiceDurationSec = voiceDurationSec,
            voiceUriString = voiceUriString,
            attachmentUriString = attachmentUriString,
            attachmentName = attachmentName,
            attachmentMimeType = attachmentMimeType
        )
        chatMessages.update { map ->
            map + (chatId to (map[chatId].orEmpty() + msg))
        }
        chats.update { list ->
            list.map { thread ->
                if (thread.id == chatId) {
                    thread.copy(lastMessagePreview = text, messages = thread.messages + msg)
                } else thread
            }
        }
        return Result.success(Unit)
    }

    override fun persistLocalMedia(uriString: String, prefix: String): String = uriString
}
