package com.example.model

enum class MainTab(val label: String) {
    HOME("Home"),
    REELS("Reels"),
    ANALYTICS("Analytics"),
    MESSAGES("Messages"),
    PROFILE("Profile")
}

enum class AuthMode {
    REGISTER,
    LOGIN,
    FORGOT_PASSWORD
}

enum class ContentType(val label: String) {
    PHOTO("Photo"),
    TEXT("Text"),
    REEL("Reel"),
    LONG_VIDEO("Long Video")
}

enum class FeedSortMode(val label: String) {
    FOR_YOU("For You"),
    TRENDING("Trending"),
    LATEST("Latest")
}

enum class PostAudience(val label: String) {
    PUBLIC("Public"),
    FRIENDS("Friends")
}

enum class PaymentMethod(
    val displayName: String,
    val subtitle: String
) {
    BKASH("bKash", "Send Money • Personal"),
    NAGAD("Nagad", "Send Money • Personal"),
    ROCKET("Rocket", "Send Money • Personal"),
    UPAY("Upay", "Send Money • Personal")
}

enum class ChatMessageType {
    TEXT,
    VOICE,
    IMAGE,
    FILE,
    CALL
}

enum class NotificationType {
    LIKE,
    COMMENT,
    SHARE,
    PROMOTION,
    CALL,
    VOICE_MESSAGE,
    VERIFIED,
    SYSTEM
}

data class NotificationItem(
    val id: String,
    val type: NotificationType,
    val title: String,
    val message: String,
    val timestamp: String,
    val relatedPostId: String? = null,
    val relatedChatId: String? = null,
    val isRead: Boolean = false
)

data class UserAccount(
    val id: String,
    val fullName: String,
    val username: String,
    val phoneNumber: String = "",
    val email: String = "",
    val dateOfBirth: String = "",
    val gender: String = "",
    val city: String = "",
    val hometown: String = "",
    val country: String = "",
    val bio: String = "",
    val isVerified: Boolean = false,
    val isPhoneVerified: Boolean = false,
    val isPrivateAccount: Boolean = false,
    val autoEngagementEnabled: Boolean = true,
    val avatarUriString: String? = null,
    val coverBannerUriString: String? = null,
    val createdAt: String = "",
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val followingUserIds: List<String> = emptyList()
)

data class ProfileChecklistItem(
    val label: String,
    val completed: Boolean
)

data class ProfileCompletionStatus(
    val items: List<ProfileChecklistItem>,
    val completedCount: Int,
    val totalCount: Int
) {
    val percent: Int get() = if (totalCount == 0) 0 else ((completedCount * 100) / totalCount)
    val isComplete: Boolean get() = totalCount > 0 && completedCount == totalCount
}

fun computeProfileCompletion(user: UserAccount): ProfileCompletionStatus {
    val items = listOf(
        ProfileChecklistItem("Full Name", user.fullName.isNotBlank()),
        ProfileChecklistItem("@username", user.username.length >= 3),
        ProfileChecklistItem("Phone Verified", user.isPhoneVerified && user.phoneNumber.isNotBlank()),
        ProfileChecklistItem("Email", user.email.contains("@") && user.email.contains(".")),
        ProfileChecklistItem("Date of Birth", user.dateOfBirth.isNotBlank()),
        ProfileChecklistItem("Gender", user.gender.isNotBlank()),
        ProfileChecklistItem("City", user.city.isNotBlank()),
        ProfileChecklistItem("Country", user.country.isNotBlank()),
        ProfileChecklistItem("Bio", user.bio.isNotBlank()),
        ProfileChecklistItem("Profile Photo", !user.avatarUriString.isNullOrBlank()),
        ProfileChecklistItem("Cover Banner", !user.coverBannerUriString.isNullOrBlank())
    )
    return ProfileCompletionStatus(
        items = items,
        completedCount = items.count { it.completed },
        totalCount = items.size
    )
}

data class CreatorSummary(
    val id: String,
    val fullName: String,
    val username: String,
    val isVerified: Boolean,
    val avatarUriString: String? = null
)

data class CommentItem(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorHandle: String,
    val isVerified: Boolean,
    val text: String,
    val timestamp: String
)

data class PromotionInfo(
    val postId: String,
    val durationDays: Int,
    val budgetBdt: Int,
    val estimatedReach: String,
    val paymentMethod: PaymentMethod,
    val receiverNumber: String = VIBNESS_SEND_MONEY_NUMBER,
    val senderPhoneNumber: String,
    val transactionId: String,
    val statusLabel: String = "Promoted (Pending Verification / Active)",
    val submittedAt: String
)

data class VerificationPaymentInfo(
    val userId: String,
    val feeBdt: Int = VERIFIED_BADGE_FEE_BDT,
    val paymentMethod: PaymentMethod,
    val receiverNumber: String = VIBNESS_SEND_MONEY_NUMBER,
    val senderPhoneNumber: String,
    val transactionId: String,
    val statusLabel: String = "Verified Badge Active",
    val submittedAt: String
)

data class VibnessPost(
    val id: String,
    val creator: CreatorSummary,
    val type: ContentType,
    val title: String = "",
    val caption: String,
    val keywords: List<String> = emptyList(),
    val hashtags: List<String> = emptyList(),
    val durationText: String = "",
    val mediaUriString: String? = null,
    val createdAt: String,
    val createdAtMillis: Long = 0L,
    val likedByUserIds: List<String> = emptyList(),
    val comments: List<CommentItem> = emptyList(),
    val sharesCount: Int = 0,
    val viewsCount: Int = 1,
    val promotionInfo: PromotionInfo? = null,
    val audience: PostAudience = PostAudience.PUBLIC
) {
    val likesCount: Int get() = likedByUserIds.size
    fun isLikedBy(userId: String): Boolean = likedByUserIds.contains(userId)
    val isPromoted: Boolean get() = promotionInfo != null
    val totalEngagement: Int get() = likesCount + comments.size + sharesCount
}

data class StoryItem(
    val id: String,
    val creator: CreatorSummary,
    val caption: String = "",
    val mediaUriString: String? = null,
    val themeIndex: Int = 0,
    val createdAt: String,
    val createdAtMillis: Long = 0L,
    val expiresAtMillis: Long = 0L,
    val viewerIds: List<String> = emptyList(),
    val viewsCount: Int = 0
) {
    fun isExpired(nowMillis: Long = System.currentTimeMillis()): Boolean =
        expiresAtMillis > 0L && nowMillis > expiresAtMillis
}

data class ContentTypeBreakdown(
    val label: String,
    val count: Int,
    val views: Int,
    val likes: Int,
    val comments: Int,
    val shares: Int
)

data class CreatorAnalyticsSummary(
    val totalPosts: Int = 0,
    val totalStories: Int = 0,
    val totalViews: Int = 0,
    val totalStoryViews: Int = 0,
    val totalLikes: Int = 0,
    val totalComments: Int = 0,
    val totalShares: Int = 0,
    val promotedPostsCount: Int = 0,
    val totalPromoSpendBdt: Int = 0,
    val estimatedTotalReach: Int = 0,
    val engagementRatePercent: Double = 0.0,
    val breakdown: List<ContentTypeBreakdown> = emptyList()
)

data class RankedPost(
    val post: VibnessPost,
    val engagementScore: Double,
    val affinityScore: Double,
    val totalScore: Double,
    val reasonLabel: String
)

data class ViewerSignals(
    val likedTags: Map<String, Double> = emptyMap(),
    val watchedTags: Map<String, Double> = emptyMap(),
    val searchedTags: Map<String, Double> = emptyMap(),
    val preferredCreators: Map<String, Double> = emptyMap(),
    val viewedPostIds: Set<String> = emptySet()
)

data class ChatMessage(
    val id: String,
    val senderId: String,
    val text: String,
    val timestamp: String,
    val createdAtMillis: Long = 0L,
    val messageType: ChatMessageType = ChatMessageType.TEXT,
    val voiceDurationSec: Int = 0,
    val voiceUriString: String? = null,
    val attachmentUriString: String? = null,
    val attachmentName: String? = null,
    val attachmentMimeType: String? = null
)

data class ChatThread(
    val id: String,
    val participantIds: List<String>,
    val participantName: String,
    val participantHandle: String,
    val participantVerified: Boolean,
    val participantAvatarUri: String?,
    val lastMessagePreview: String = "",
    val messages: List<ChatMessage> = emptyList()
) {
    val lastMessage: ChatMessage? get() = messages.lastOrNull()
}

data class ActiveCallSession(
    val threadId: String,
    val participantName: String,
    val participantHandle: String,
    val participantVerified: Boolean,
    val participantAvatarUri: String?,
    val isVideoCall: Boolean,
    val isConnected: Boolean = false,
    val elapsedSeconds: Int = 0,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isCameraEnabled: Boolean = isVideoCall
)

data class SimulatedSmsToast(
    val id: Long,
    val phoneNumber: String,
    val otpCode: String,
    val purpose: String
)

data class PromotionDraft(
    val post: VibnessPost,
    val durationDays: Int = 5,
    val budgetBdt: Int = 500,
    val selectedMethod: PaymentMethod? = null,
    val submittedInfo: PromotionInfo? = null
) {
    val estimatedReachRange: String
        get() {
            val baseMin = (budgetBdt * 4.5 + durationDays * 320).toInt()
            val baseMax = (budgetBdt * 11.2 + durationDays * 780).toInt()
            return "${formatCompactCount(baseMin)} – ${formatCompactCount(baseMax)} people"
        }
}

data class VerificationDraft(
    val feeBdt: Int = VERIFIED_BADGE_FEE_BDT,
    val selectedMethod: PaymentMethod? = null,
    val submittedInfo: VerificationPaymentInfo? = null
)

const val VIBNESS_SEND_MONEY_NUMBER = "01577036770"
const val VERIFIED_BADGE_FEE_BDT = 499
const val VIBNESS_APK_DOWNLOAD_URL = "https://github.com/sazidofficial15-eng/VIBNESS/releases/latest/download/Vibness.apk"
const val VIBNESS_RELEASES_URL = "https://github.com/sazidofficial15-eng/VIBNESS/releases"

fun formatCompactCount(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0).replace(".0", "")
        count >= 1_000 -> String.format("%.1fK", count / 1_000.0).replace(".0", "")
        else -> count.toString()
    }
}

fun formatDurationMmSs(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format("%02d:%02d", mins, secs)
}

fun formatRelativeTime(createdAtMillis: Long, fallback: String): String {
    if (createdAtMillis <= 0L) return fallback.ifBlank { "Just now" }
    val diffMs = (System.currentTimeMillis() - createdAtMillis).coerceAtLeast(0L)
    val minutes = diffMs / 60_000L
    val hours = diffMs / 3_600_000L
    val days = diffMs / 86_400_000L
    return when {
        minutes < 1L -> "Just now"
        minutes < 60L -> "$minutes ${if (minutes == 1L) "min" else "mins"} ago"
        hours < 24L -> "$hours ${if (hours == 1L) "hour" else "hours"} ago"
        days < 7L -> "$days ${if (days == 1L) "day" else "days"} ago"
        else -> fallback.ifBlank { "$days days ago" }
    }
}
