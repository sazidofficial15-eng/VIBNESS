package com.example.model

enum class MainTab(val label: String) {
    HOME("Home"),
    REELS("Reels"),
    VIDEOS("Videos"),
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
    val bio: String = "",
    val isVerified: Boolean = false,
    val isPhoneVerified: Boolean = false,
    val avatarUriString: String? = null,
    val coverBannerUriString: String? = null,
    val followersCount: Int = 0,
    val followingCount: Int = 0
)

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
    val viewsCount: Int = 0,
    val promotionInfo: PromotionInfo? = null
) {
    val likesCount: Int get() = likedByUserIds.size
    fun isLikedBy(userId: String): Boolean = likedByUserIds.contains(userId)
    val isPromoted: Boolean get() = promotionInfo != null
}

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
    val voiceUriString: String? = null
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
