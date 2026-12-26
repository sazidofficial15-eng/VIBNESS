package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.InMemoryVibnessRepository
import com.example.data.VibnessRepository
import com.example.data.hashPasswordSha256
import com.example.model.ActiveCallSession
import com.example.model.AuthMode
import com.example.model.ChatMessage
import com.example.model.ChatMessageType
import com.example.model.ChatThread
import com.example.model.ContentType
import com.example.model.ContentTypeBreakdown
import com.example.model.CreatorAnalyticsSummary
import com.example.model.FeedSortMode
import com.example.model.MainTab
import com.example.model.NotificationItem
import com.example.model.NotificationType
import com.example.model.PaymentMethod
import com.example.model.PostAudience
import com.example.model.PromotionDraft
import com.example.model.PromotionInfo
import com.example.model.RankedPost
import com.example.model.RecommendationEngine
import com.example.model.SimulatedSmsToast
import com.example.model.StoryItem
import com.example.model.UserAccount
import com.example.model.VerificationDraft
import com.example.model.VerificationPaymentInfo
import com.example.model.VibnessPost
import com.example.model.ViewerSignals
import com.example.model.formatDurationMmSs
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

data class VibnessUiState(
    val showIntro: Boolean = true,
    val authMode: AuthMode = AuthMode.LOGIN,
    val isAuthBusy: Boolean = false,
    val authError: String? = null,
    val simulatedSmsToast: SimulatedSmsToast? = null,
    val directoryUsers: List<UserAccount> = emptyList(),
    val activeUser: UserAccount? = null,
    val selectedTab: MainTab = MainTab.HOME,
    val selectedFeedFilter: ContentType? = null,
    val feedSortMode: FeedSortMode = FeedSortMode.FOR_YOU,
    val searchQuery: String = "",
    val posts: List<VibnessPost> = emptyList(),
    val stories: List<StoryItem> = emptyList(),
    val viewerSignals: ViewerSignals = ViewerSignals(),
    val notifications: List<NotificationItem> = emptyList(),
    val showNotificationsSheet: Boolean = false,
    val chats: List<ChatThread> = emptyList(),
    val activeChatMessages: List<ChatMessage> = emptyList(),
    val promotions: List<PromotionInfo> = emptyList(),
    val verificationPayment: VerificationPaymentInfo? = null,
    val activeChatId: String? = null,
    val activeCall: ActiveCallSession? = null,
    val commentSheetPostId: String? = null,
    val editPostTargetPostId: String? = null,
    val shareSheetPostId: String? = null,
    val videoPlayerPostId: String? = null,
    val showCreatePostSheet: Boolean = false,
    val showCreateStoryModal: Boolean = false,
    val activeStoryViewerIndex: Int? = null,
    val showAnalyticsDashboard: Boolean = false,
    val showEditProfileModal: Boolean = false,
    val showSettingsScreen: Boolean = false,
    val isRegisterOtpVerified: Boolean = false,
    val verifiedRegisterPhone: String = "",
    val promotionDraft: PromotionDraft? = null,
    val verificationDraft: VerificationDraft? = null,
    val toastMessage: String? = null
) {
    val isAuthenticated: Boolean
        get() = activeUser != null

    val hasPaidVerification: Boolean
        get() = verificationPayment != null

    val activeStories: List<StoryItem>
        get() {
            val now = System.currentTimeMillis()
            return stories.filterNot { it.isExpired(now) }
        }

    val userOwnPosts: List<VibnessPost>
        get() {
            val uid = activeUser?.id ?: return emptyList()
            return posts.filter { it.creator.id == uid }
        }

    val userOwnStories: List<StoryItem>
        get() {
            val uid = activeUser?.id ?: return emptyList()
            return activeStories.filter { it.creator.id == uid }
        }

    val analyticsSummary: CreatorAnalyticsSummary
        get() {
            val myPosts = userOwnPosts
            val myStories = userOwnStories
            val totalViews = myPosts.sumOf { it.viewsCount }
            val totalStoryViews = myStories.sumOf { it.viewsCount }
            val totalLikes = myPosts.sumOf { it.likesCount }
            val totalComments = myPosts.sumOf { it.comments.size }
            val totalShares = myPosts.sumOf { it.sharesCount }
            val totalInteractions = totalLikes + totalComments + totalShares
            val promotedCount = myPosts.count { it.isPromoted }
            val promoSpend = promotions.sumOf { it.budgetBdt }
            val estimatedReach = totalViews + totalStoryViews + promotions.sumOf { p ->
                (p.budgetBdt * 6 + p.durationDays * 400)
            }
            val denominator = (totalViews + totalStoryViews).coerceAtLeast(1)
            val engagementRate = if (totalViews + totalStoryViews == 0 && totalInteractions == 0) {
                0.0
            } else {
                (totalInteractions.toDouble() / denominator.toDouble()) * 100.0
            }

            val breakdown = ContentType.entries.map { type ->
                val filtered = myPosts.filter { it.type == type }
                ContentTypeBreakdown(
                    label = type.label,
                    count = filtered.size,
                    views = filtered.sumOf { it.viewsCount },
                    likes = filtered.sumOf { it.likesCount },
                    comments = filtered.sumOf { it.comments.size },
                    shares = filtered.sumOf { it.sharesCount }
                )
            } + ContentTypeBreakdown(
                label = "Stories",
                count = myStories.size,
                views = totalStoryViews,
                likes = 0,
                comments = 0,
                shares = 0
            )

            return CreatorAnalyticsSummary(
                totalPosts = myPosts.size,
                totalStories = myStories.size,
                totalViews = totalViews,
                totalStoryViews = totalStoryViews,
                totalLikes = totalLikes,
                totalComments = totalComments,
                totalShares = totalShares,
                promotedPostsCount = promotedCount,
                totalPromoSpendBdt = promoSpend,
                estimatedTotalReach = estimatedReach,
                engagementRatePercent = engagementRate,
                breakdown = breakdown
            )
        }

    val unreadNotificationsCount: Int
        get() = notifications.count { !it.isRead }

    val rankedFeedPosts: List<RankedPost>
        get() {
            val base = if (selectedFeedFilter == null) {
                posts
            } else {
                posts.filter { it.type == selectedFeedFilter }
            }
            return RecommendationEngine.rankPosts(
                posts = base,
                signals = viewerSignals,
                sortMode = feedSortMode,
                searchQuery = searchQuery
            )
        }

    val matchingSearchUsers: List<UserAccount>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isBlank()) return emptyList()
            return directoryUsers.filter { user ->
                user.fullName.lowercase().contains(q) ||
                    user.username.lowercase().contains(q)
            }
        }

    val homeFeedPosts: List<VibnessPost>
        get() = rankedFeedPosts.map { it.post }

    val reels: List<VibnessPost>
        get() = RecommendationEngine.rankPosts(
            posts = posts.filter { it.type == ContentType.REEL },
            signals = viewerSignals,
            sortMode = FeedSortMode.FOR_YOU,
            searchQuery = searchQuery
        ).map { it.post }

    val longVideos: List<VibnessPost>
        get() = RecommendationEngine.rankPosts(
            posts = posts.filter { it.type == ContentType.LONG_VIDEO },
            signals = viewerSignals,
            sortMode = FeedSortMode.FOR_YOU,
            searchQuery = searchQuery
        ).map { it.post }

    val userChats: List<ChatThread>
        get() {
            val uid = activeUser?.id ?: return emptyList()
            return chats.filter { it.participantIds.contains(uid) }
        }

    val activeChat: ChatThread?
        get() {
            val thread = userChats.firstOrNull { it.id == activeChatId } ?: return null
            return thread.copy(messages = activeChatMessages)
        }

    val commentTargetPost: VibnessPost?
        get() = posts.firstOrNull { it.id == commentSheetPostId }

    val editTargetPost: VibnessPost?
        get() = posts.firstOrNull { it.id == editPostTargetPostId }

    val shareTargetPost: VibnessPost?
        get() = posts.firstOrNull { it.id == shareSheetPostId }

    val videoPlayerPost: VibnessPost?
        get() = posts.firstOrNull { it.id == videoPlayerPostId }

    fun recommendedNextFor(videoId: String?): List<RankedPost> =
        RecommendationEngine.recommendedNextVideos(
            videos = posts.filter { it.type == ContentType.LONG_VIDEO || it.type == ContentType.REEL },
            excludePostId = videoId,
            signals = viewerSignals
        )
}

class VibnessViewModel(
    private val repository: VibnessRepository = InMemoryVibnessRepository(),
    autoSkipIntroForSession: Boolean = false
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        VibnessUiState(showIntro = !autoSkipIntroForSession)
    )
    val uiState: StateFlow<VibnessUiState> = _uiState.asStateFlow()

    private var userScopedJobs: List<Job> = emptyList()
    private var activeMessagesJob: Job? = null
    private var activeCallJob: Job? = null
    private var autoEngagementJob: Job? = null
    private var subscribedUid: String? = null

    init {
        startAutoEngagementLoop()
        if (!autoSkipIntroForSession) {
            viewModelScope.launch {
                delay(3000L)
                _uiState.update { state ->
                    if (state.showIntro) state.copy(showIntro = false) else state
                }
            }
        }

        viewModelScope.launch {
            repository.observeAllUsers()
                .catch { /* non-fatal */ }
                .collect { users ->
                    _uiState.update { it.copy(directoryUsers = users) }
                }
        }

        viewModelScope.launch {
            repository.observePosts()
                .catch { err -> _uiState.update { it.copy(toastMessage = err.message) } }
                .collect { list ->
                    _uiState.update { it.copy(posts = list) }
                }
        }

        viewModelScope.launch {
            repository.observeStories()
                .catch { err -> _uiState.update { it.copy(toastMessage = err.message) } }
                .collect { list ->
                    _uiState.update { it.copy(stories = list) }
                }
        }

        viewModelScope.launch {
            repository.observeActiveSessionUser()
                .catch { err -> _uiState.update { it.copy(toastMessage = err.message) } }
                .collect { user ->
                    if (user != null) {
                        if (subscribedUid != user.id) {
                            attachUserStreams(user.id)
                        }
                        _uiState.update { it.copy(activeUser = user) }
                    } else {
                        clearUserStreams()
                        _uiState.update { it.copy(activeUser = null) }
                    }
                }
        }
    }

    private fun attachUserStreams(uid: String) {
        userScopedJobs.forEach { it.cancel() }
        subscribedUid = uid
        val savedSignals = repository.preferencesStore.loadSignals(uid)
        val savedNotifs = repository.preferencesStore.loadNotifications(uid)
        _uiState.update {
            it.copy(
                viewerSignals = savedSignals,
                notifications = savedNotifs
            )
        }

        userScopedJobs = listOf(
            viewModelScope.launch {
                repository.observeChats(uid)
                    .catch { err -> _uiState.update { it.copy(toastMessage = err.message) } }
                    .collect { list ->
                        _uiState.update { it.copy(chats = list) }
                    }
            },
            viewModelScope.launch {
                repository.observePromotions(uid)
                    .catch { /* non-fatal */ }
                    .collect { list ->
                        _uiState.update { it.copy(promotions = list) }
                    }
            },
            viewModelScope.launch {
                repository.observeVerificationPayment(uid)
                    .catch { /* non-fatal */ }
                    .collect { payment ->
                        _uiState.update { it.copy(verificationPayment = payment) }
                    }
            }
        )
    }

    private fun clearUserStreams() {
        userScopedJobs.forEach { it.cancel() }
        userScopedJobs = emptyList()
        activeMessagesJob?.cancel()
        activeCallJob?.cancel()
        subscribedUid = null
        _uiState.update {
            it.copy(
                chats = emptyList(),
                activeChatMessages = emptyList(),
                promotions = emptyList(),
                verificationPayment = null,
                activeChatId = null,
                activeCall = null,
                notifications = emptyList(),
                viewerSignals = ViewerSignals()
            )
        }
    }

    fun enterVibness() {
        _uiState.update { it.copy(showIntro = false) }
    }

    fun switchAuthMode(mode: AuthMode) {
        _uiState.update {
            it.copy(
                authMode = mode,
                authError = null,
                isRegisterOtpVerified = false,
                verifiedRegisterPhone = ""
            )
        }
    }

    fun dismissSmsToast() {
        _uiState.update { it.copy(simulatedSmsToast = null) }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun setAuthError(message: String) {
        _uiState.update { it.copy(authError = message) }
    }

    fun resetRegisterOtpVerification() {
        _uiState.update { it.copy(isRegisterOtpVerified = false, verifiedRegisterPhone = "") }
    }

    fun verifyRegisterOtp(rawPhone: String, otpInput: String, onVerified: () -> Unit = {}) {
        val phone = normalizePhone(rawPhone)
        val cleanOtp = otpInput.trim()
        if (!isValidPhone(phone)) {
            _uiState.update { it.copy(authError = "Enter a valid phone number (e.g. 017XXXXXXXX).") }
            return
        }
        if (cleanOtp.length != 6) {
            _uiState.update { it.copy(authError = "Enter the 6-digit OTP code from SMS.") }
            return
        }
        _uiState.update { it.copy(isAuthBusy = true, authError = null) }
        viewModelScope.launch {
            val result = repository.checkPhoneOtp(phone, cleanOtp)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        authError = null,
                        isRegisterOtpVerified = true,
                        verifiedRegisterPhone = phone
                    )
                }
                onVerified()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        isRegisterOtpVerified = false,
                        verifiedRegisterPhone = "",
                        authError = err.message ?: "Invalid OTP code."
                    )
                }
            }
        }
    }

    fun sendOtpForRegister(rawPhone: String) {
        _uiState.update { it.copy(isRegisterOtpVerified = false, verifiedRegisterPhone = "") }
        sendSmsOtp(rawPhone, "Registration", requireExistingAccount = false)
    }

    fun sendOtpForPasswordReset(rawPhone: String) =
        sendSmsOtp(rawPhone, "Password Reset", requireExistingAccount = true)

    private fun sendSmsOtp(
        rawPhone: String,
        purpose: String,
        requireExistingAccount: Boolean
    ) {
        val phone = normalizePhone(rawPhone)
        if (!isValidPhone(phone)) {
            _uiState.update {
                it.copy(authError = "Enter a valid phone number (e.g. 017XXXXXXXX).")
            }
            return
        }

        val otpCode = Random.nextInt(100000, 999999).toString()
        _uiState.update { it.copy(isAuthBusy = true, authError = null) }
        viewModelScope.launch {
            val result = repository.sendPhoneOtp(
                phoneNumber = phone,
                otpCode = otpCode,
                purpose = purpose,
                requireExistingAccount = requireExistingAccount
            )
            result.onSuccess {
                val sms = SimulatedSmsToast(
                    id = System.currentTimeMillis(),
                    phoneNumber = phone,
                    otpCode = otpCode,
                    purpose = purpose
                )
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        simulatedSmsToast = sms,
                        authError = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        authError = err.message ?: "Failed to generate OTP."
                    )
                }
            }
        }
    }

    fun registerAccount(
        fullName: String,
        usernameInput: String,
        rawPhone: String,
        emailInput: String,
        dateOfBirth: String,
        gender: String,
        city: String,
        hometown: String,
        country: String,
        otpInput: String,
        password: String,
        confirmPassword: String
    ) {
        val cleanName = fullName.trim()
        val cleanHandle = normalizeUsername(usernameInput)
        val phone = normalizePhone(rawPhone)
        val cleanEmail = emailInput.trim()
        val cleanDob = dateOfBirth.trim()
        val cleanGender = gender.trim()
        val cleanCity = city.trim()
        val cleanHometown = hometown.trim()
        val cleanCountry = country.trim()

        if (cleanName.isEmpty()) {
            _uiState.update { it.copy(authError = "Please enter your full name.") }
            return
        }
        if (cleanHandle.length < 3) {
            _uiState.update { it.copy(authError = "Please choose a valid @username.") }
            return
        }
        if (!isValidPhone(phone)) {
            _uiState.update { it.copy(authError = "Enter a valid phone number.") }
            return
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            _uiState.update { it.copy(authError = "Please enter a valid email address.") }
            return
        }
        if (cleanDob.length < 6) {
            _uiState.update { it.copy(authError = "Please enter your Date of Birth (e.g. DD/MM/YYYY).") }
            return
        }
        if (cleanGender.isEmpty()) {
            _uiState.update { it.copy(authError = "Please select your gender.") }
            return
        }
        if (otpInput.trim().length != 6) {
            _uiState.update { it.copy(authError = "Enter the 6-digit OTP code.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(authError = "Password must be at least 6 characters.") }
            return
        }
        if (password != confirmPassword) {
            _uiState.update { it.copy(authError = "Passwords do not match.") }
            return
        }

        _uiState.update { it.copy(isAuthBusy = true, authError = null) }
        viewModelScope.launch {
            val result = repository.registerPhoneAccount(
                fullName = cleanName,
                username = cleanHandle,
                phoneNumber = phone,
                email = cleanEmail,
                dateOfBirth = cleanDob,
                gender = cleanGender,
                city = cleanCity,
                hometown = cleanHometown,
                country = cleanCountry,
                otpInput = otpInput.trim(),
                passwordHash = hashPasswordSha256(password)
            )
            result.onSuccess { account ->
                attachUserStreams(account.id)
                _uiState.update {
                    it.copy(
                        activeUser = account,
                        isAuthBusy = false,
                        authError = null,
                        isRegisterOtpVerified = false,
                        verifiedRegisterPhone = "",
                        simulatedSmsToast = null,
                        selectedTab = MainTab.HOME,
                        toastMessage = "Welcome to Vibness, ${account.fullName}!"
                    )
                }
                pushNotification(
                    type = NotificationType.SYSTEM,
                    title = "Welcome to Vibness",
                    message = "Your personal details are kept private. Complete bio, photo & cover banner to auto-unlock the Blue Verified Badge!"
                )
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        authError = err.message ?: "Registration failed."
                    )
                }
            }
        }
    }

    fun loginWithPhone(rawPhone: String, password: String) {
        val phone = normalizePhone(rawPhone)
        if (!isValidPhone(phone) || password.isEmpty()) {
            _uiState.update { it.copy(authError = "Enter your registered phone number and password.") }
            return
        }

        _uiState.update { it.copy(isAuthBusy = true, authError = null) }
        viewModelScope.launch {
            val result = repository.loginWithPhonePassword(
                phoneNumber = phone,
                passwordHash = hashPasswordSha256(password)
            )
            result.onSuccess { account ->
                attachUserStreams(account.id)
                _uiState.update {
                    it.copy(
                        activeUser = account,
                        isAuthBusy = false,
                        authError = null,
                        simulatedSmsToast = null,
                        selectedTab = MainTab.HOME,
                        toastMessage = "Welcome back, ${account.fullName}!"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        authError = err.message ?: "Login failed."
                    )
                }
            }
        }
    }

    fun updatePasswordWithOtp(
        rawPhone: String,
        otpInput: String,
        newPassword: String,
        confirmNewPassword: String
    ) {
        val phone = normalizePhone(rawPhone)
        if (!isValidPhone(phone)) {
            _uiState.update { it.copy(authError = "Enter a valid phone number.") }
            return
        }
        if (otpInput.trim().length != 6) {
            _uiState.update { it.copy(authError = "Enter the 6-digit recovery OTP.") }
            return
        }
        if (newPassword.length < 6) {
            _uiState.update { it.copy(authError = "New password must be at least 6 characters.") }
            return
        }
        if (newPassword != confirmNewPassword) {
            _uiState.update { it.copy(authError = "New passwords do not match.") }
            return
        }

        _uiState.update { it.copy(isAuthBusy = true, authError = null) }
        viewModelScope.launch {
            val result = repository.resetPasswordWithOtp(
                phoneNumber = phone,
                otpInput = otpInput.trim(),
                newPasswordHash = hashPasswordSha256(newPassword)
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        authMode = AuthMode.LOGIN,
                        authError = null,
                        simulatedSmsToast = null,
                        toastMessage = "Password updated! Please log in."
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        authError = err.message ?: "Password reset failed."
                    )
                }
            }
        }
    }

    fun logoutSession() {
        viewModelScope.launch {
            repository.logoutActiveSession()
            clearUserStreams()
            _uiState.update {
                it.copy(
                    activeUser = null,
                    authMode = AuthMode.LOGIN,
                    authError = null,
                    simulatedSmsToast = null,
                    showNotificationsSheet = false,
                    showEditProfileModal = false,
                    showSettingsScreen = false,
                    isRegisterOtpVerified = false,
                    verifiedRegisterPhone = "",
                    showCreatePostSheet = false,
                    showCreateStoryModal = false,
                    activeStoryViewerIndex = null,
                    showAnalyticsDashboard = false,
                    toastMessage = "Logged out"
                )
            }
        }
    }

    // --- Search, Feed Ranking & Notifications ---

    fun updateSearchQuery(query: String) {
        val uid = _uiState.value.activeUser?.id
        val updatedSignals = if (query.trim().length >= 3) {
            RecommendationEngine.boostSearchedQuery(_uiState.value.viewerSignals, query).also {
                if (uid != null) repository.preferencesStore.saveSignals(uid, it)
            }
        } else {
            _uiState.value.viewerSignals
        }
        _uiState.update {
            it.copy(
                searchQuery = query,
                viewerSignals = updatedSignals
            )
        }
    }

    fun tapKeywordOrHashtag(tag: String) {
        val clean = tag.trim()
        if (clean.isBlank()) return
        val uid = _uiState.value.activeUser?.id
        val updatedSignals = RecommendationEngine.boostSearchedQuery(_uiState.value.viewerSignals, clean)
        if (uid != null) repository.preferencesStore.saveSignals(uid, updatedSignals)
        _uiState.update {
            it.copy(
                searchQuery = clean,
                viewerSignals = updatedSignals,
                selectedTab = MainTab.HOME
            )
        }
    }

    fun selectFeedSortMode(mode: FeedSortMode) {
        _uiState.update { it.copy(feedSortMode = mode) }
    }

    fun selectFeedFilter(type: ContentType?) {
        _uiState.update { it.copy(selectedFeedFilter = type) }
    }

    fun openNotifications() {
        _uiState.update { it.copy(showNotificationsSheet = true) }
    }

    fun closeNotifications() {
        _uiState.update { it.copy(showNotificationsSheet = false) }
    }

    fun markNotificationRead(id: String) {
        val uid = _uiState.value.activeUser?.id
        _uiState.update { state ->
            val updated = state.notifications.map { if (it.id == id) it.copy(isRead = true) else it }
            if (uid != null) repository.preferencesStore.saveNotifications(uid, updated)
            state.copy(notifications = updated)
        }
    }

    fun markAllNotificationsRead() {
        val uid = _uiState.value.activeUser?.id
        _uiState.update { state ->
            val updated = state.notifications.map { it.copy(isRead = true) }
            if (uid != null) repository.preferencesStore.saveNotifications(uid, updated)
            state.copy(notifications = updated)
        }
    }

    private fun pushNotification(
        type: NotificationType,
        title: String,
        message: String,
        relatedPostId: String? = null,
        relatedChatId: String? = null
    ) {
        val uid = _uiState.value.activeUser?.id
        val item = NotificationItem(
            id = "notif_${UUID.randomUUID()}",
            type = type,
            title = title,
            message = message,
            timestamp = "Just now",
            relatedPostId = relatedPostId,
            relatedChatId = relatedChatId,
            isRead = false
        )
        _uiState.update { state ->
            val updated = listOf(item) + state.notifications
            if (uid != null) repository.preferencesStore.saveNotifications(uid, updated)
            state.copy(notifications = updated)
        }
    }

    // --- Navigation & Profile ---

    fun selectTab(tab: MainTab) {
        if (tab != MainTab.MESSAGES) {
            activeMessagesJob?.cancel()
        }
        _uiState.update {
            it.copy(
                selectedTab = tab,
                activeChatId = if (tab != MainTab.MESSAGES) null else it.activeChatId
            )
        }
    }

    fun openSettings() {
        _uiState.update { it.copy(showSettingsScreen = true) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(showSettingsScreen = false) }
    }

    fun setAccountPrivacy(isPrivate: Boolean) {
        val current = _uiState.value.activeUser ?: return
        viewModelScope.launch {
            repository.setAccountPrivacy(current.id, isPrivate)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            activeUser = updated,
                            toastMessage = if (isPrivate) {
                                "Account switched to Private"
                            } else {
                                "Account switched to Public"
                            }
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Could not update privacy") }
                }
        }
    }

    fun toggleAutoEngagement(enabled: Boolean) {
        val current = _uiState.value.activeUser ?: return
        viewModelScope.launch {
            repository.setAutoEngagement(current.id, enabled)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            activeUser = updated,
                            toastMessage = if (enabled) {
                                "Auto Engagement (Demo) enabled"
                            } else {
                                "Auto Engagement (Demo) paused"
                            }
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Could not update setting") }
                }
        }
    }

    private fun startAutoEngagementLoop() {
        autoEngagementJob?.cancel()
        autoEngagementJob = viewModelScope.launch {
            val demoCommenters = listOf(
                Triple("Nusrat Jahan", "@nusrat_demo", "sim_cmt_nusrat"),
                Triple("Arif Hossain", "@arif_demo", "sim_cmt_arif"),
                Triple("Tanvir Ahmed", "@tanvir_demo", "sim_cmt_tanvir"),
                Triple("Mehedi Hasan", "@mehedi_demo", "sim_cmt_mehedi"),
                Triple("Farzana Akter", "@farzana_demo", "sim_cmt_farzana")
            )
            val demoComments = listOf(
                "Darun post! 👍",
                "Khob bhalo hoyeche!",
                "Love this vibe 🔥",
                "Nice share, keep posting!",
                "Awesome update ✨",
                "Really enjoyed seeing this!",
                "Great content!"
            )
            while (true) {
                delay(8000L)
                val state = _uiState.value
                val user = state.activeUser ?: continue
                if (!user.autoEngagementEnabled) continue
                val ownPosts = state.userOwnPosts
                if (ownPosts.isEmpty()) continue

                // Bias slightly toward the newest posts so freshly published posts gain views smoothly
                val targetPost = if (Random.nextFloat() < 0.6f) {
                    ownPosts.first()
                } else {
                    ownPosts[Random.nextInt(ownPosts.size)]
                }

                // 1. Slow organic view growth (+1 to +3 views per tick)
                val viewDelta = Random.nextInt(1, 4)
                repository.incrementPostViews(targetPost.id, viewDelta)

                // 2. Occasional simulated like (~30% chance)
                if (Random.nextFloat() < 0.30f) {
                    val simLikeId = "sim_viewer_${Random.nextInt(1000, 99999)}"
                    repository.addSimulatedLike(targetPost.id, simLikeId)
                }

                // 3. Occasional short simulated comment (~10% chance, max 8 demo comments per post)
                val existingDemoComments = targetPost.comments.count { it.authorId.startsWith("sim_cmt_") }
                if (Random.nextFloat() < 0.10f && existingDemoComments < 8) {
                    val (cName, cHandle, cId) = demoCommenters[Random.nextInt(demoCommenters.size)]
                    val cText = demoComments[Random.nextInt(demoComments.size)]
                    val simUser = UserAccount(
                        id = cId,
                        fullName = cName,
                        username = cHandle,
                        isVerified = false
                    )
                    repository.addComment(targetPost.id, simUser, cText)
                }

                // 4. Very slow follower growth (~6% chance, scaled gently by having more posts)
                val followerChance = (0.04f + (ownPosts.size.coerceAtMost(10) * 0.008f))
                if (Random.nextFloat() < followerChance) {
                    repository.incrementFollowers(user.id, 1)
                }
            }
        }
    }

    fun changeAccountPassword(
        currentPassword: String,
        newPassword: String,
        confirmNewPassword: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val current = _uiState.value.activeUser ?: return
        if (currentPassword.isEmpty()) {
            onResult(false, "Please enter your current password.")
            return
        }
        if (newPassword.length < 6) {
            onResult(false, "New password must be at least 6 characters.")
            return
        }
        if (newPassword != confirmNewPassword) {
            onResult(false, "New passwords do not match.")
            return
        }
        if (currentPassword == newPassword) {
            onResult(false, "Choose a different password than your current one.")
            return
        }

        viewModelScope.launch {
            repository.changePassword(
                phoneNumber = current.phoneNumber,
                currentPasswordHash = hashPasswordSha256(currentPassword),
                newPasswordHash = hashPasswordSha256(newPassword)
            ).onSuccess {
                _uiState.update { it.copy(toastMessage = "Password changed successfully!") }
                onResult(true, "Password updated successfully!")
            }.onFailure { err ->
                onResult(false, err.message ?: "Failed to change password.")
            }
        }
    }

    fun openEditProfileModal() {
        _uiState.update { it.copy(showEditProfileModal = true) }
    }

    fun closeEditProfileModal() {
        _uiState.update { it.copy(showEditProfileModal = false) }
    }

    fun saveProfileEdits(
        fullName: String,
        usernameInput: String,
        emailInput: String,
        dateOfBirth: String,
        gender: String,
        city: String,
        hometown: String,
        country: String,
        bio: String,
        avatarUriString: String?,
        coverBannerUriString: String?
    ) {
        val current = _uiState.value.activeUser ?: return
        val wasVerified = current.isVerified
        val cleanName = fullName.trim().ifEmpty { current.fullName }
        val cleanHandle = normalizeUsername(usernameInput.ifBlank { current.username })
        val cleanEmail = emailInput.trim()
        val cleanDob = dateOfBirth.trim()
        val cleanGender = gender.trim()

        viewModelScope.launch {
            val result = repository.updateProfile(
                uid = current.id,
                fullName = cleanName,
                username = cleanHandle,
                email = cleanEmail,
                dateOfBirth = cleanDob,
                gender = cleanGender,
                city = city.trim(),
                hometown = hometown.trim(),
                country = country.trim(),
                bio = bio.trim(),
                avatarUriString = avatarUriString,
                coverBannerUriString = coverBannerUriString
            )
            result.onSuccess { updatedUser ->
                val justVerified = !wasVerified && updatedUser.isVerified
                _uiState.update {
                    it.copy(
                        activeUser = updatedUser,
                        showEditProfileModal = false,
                        toastMessage = if (justVerified) {
                            "Blue Verified Badge Unlocked! Your profile is 100% complete."
                        } else {
                            "Profile updated!"
                        }
                    )
                }
                if (justVerified) {
                    pushNotification(
                        type = NotificationType.VERIFIED,
                        title = "Blue Verified Badge Unlocked!",
                        message = "Congratulations! Your profile is 100% complete so your official Blue Verified Badge is now active."
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(toastMessage = err.message ?: "Failed to update profile") }
            }
        }
    }

    // --- Stories & Creator Analytics Dashboard ---

    fun openCreateStoryModal() {
        _uiState.update { it.copy(showCreateStoryModal = true) }
    }

    fun closeCreateStoryModal() {
        _uiState.update { it.copy(showCreateStoryModal = false) }
    }

    fun createStory(caption: String, mediaUriString: String?, themeIndex: Int) {
        val user = _uiState.value.activeUser ?: return
        val cleanCaption = caption.trim()
        if (cleanCaption.isEmpty() && mediaUriString == null) return

        viewModelScope.launch {
            repository.createStory(
                user = user,
                caption = cleanCaption,
                mediaUriString = mediaUriString,
                themeIndex = themeIndex
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        showCreateStoryModal = false,
                        toastMessage = "Story published for 24h!"
                    )
                }
                pushNotification(
                    type = NotificationType.SYSTEM,
                    title = "Story Published",
                    message = "Your story is live with real-time view tracking."
                )
            }.onFailure { err ->
                _uiState.update { it.copy(toastMessage = err.message ?: "Failed to publish story") }
            }
        }
    }

    fun openStoryViewer(index: Int) {
        val list = _uiState.value.activeStories
        if (list.isEmpty()) return
        val safeIdx = index.coerceIn(0, list.lastIndex)
        _uiState.update { it.copy(activeStoryViewerIndex = safeIdx) }
        val user = _uiState.value.activeUser
        val story = list[safeIdx]
        if (user != null) {
            viewModelScope.launch {
                repository.recordStoryView(story.id, user.id)
            }
        }
    }

    fun recordStoryView(storyId: String) {
        val user = _uiState.value.activeUser ?: return
        viewModelScope.launch {
            repository.recordStoryView(storyId, user.id)
        }
    }

    fun deleteStory(storyId: String) {
        viewModelScope.launch {
            repository.deleteStory(storyId).onSuccess {
                _uiState.update {
                    it.copy(
                        activeStoryViewerIndex = null,
                        toastMessage = "Story deleted"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(toastMessage = err.message ?: "Could not delete story") }
            }
        }
    }

    fun closeStoryViewer() {
        _uiState.update { it.copy(activeStoryViewerIndex = null) }
    }

    fun openAnalyticsDashboard() {
        _uiState.update { it.copy(showAnalyticsDashboard = true) }
    }

    fun closeAnalyticsDashboard() {
        _uiState.update { it.copy(showAnalyticsDashboard = false) }
    }

    // --- Paid Verified Badge Flow (Required via Send Money 01577036770) ---

    fun openVerificationFlow() {
        _uiState.update {
            it.copy(
                showEditProfileModal = false,
                verificationDraft = VerificationDraft()
            )
        }
    }

    fun selectVerificationPaymentMethod(method: PaymentMethod) {
        _uiState.update { state ->
            state.copy(verificationDraft = state.verificationDraft?.copy(selectedMethod = method))
        }
    }

    fun backToVerificationMethodPicker() {
        _uiState.update { state ->
            state.copy(verificationDraft = state.verificationDraft?.copy(selectedMethod = null))
        }
    }

    fun submitVerificationPayment(senderPhone: String, transactionId: String) {
        val user = _uiState.value.activeUser ?: return
        val draft = _uiState.value.verificationDraft ?: return
        val method = draft.selectedMethod ?: return
        val cleanPhone = normalizePhone(senderPhone)
        val cleanTrx = transactionId.trim().uppercase()
        if (!isValidPhone(cleanPhone) || cleanTrx.length < 4) return

        viewModelScope.launch {
            val result = repository.submitVerificationPayment(
                user = user,
                method = method,
                senderPhone = cleanPhone,
                transactionId = cleanTrx
            )
            result.onSuccess { info ->
                _uiState.update { state ->
                    state.copy(
                        verificationDraft = draft.copy(submittedInfo = info),
                        toastMessage = "Verified Badge activated via ${method.displayName}!"
                    )
                }
                pushNotification(
                    type = NotificationType.VERIFIED,
                    title = "Verified Badge Unlocked",
                    message = "Payment verified via ${method.displayName} (TrxID: $cleanTrx)."
                )
            }.onFailure { err ->
                _uiState.update {
                    it.copy(toastMessage = err.message ?: "Verification payment failed.")
                }
            }
        }
    }

    fun dismissVerificationFlow() {
        _uiState.update { it.copy(verificationDraft = null) }
    }

    // --- Posts, Reels, Long Videos & Recommendation Tracking ---

    fun openCreatePostSheet() {
        _uiState.update { it.copy(showCreatePostSheet = true) }
    }

    fun closeCreatePostSheet() {
        _uiState.update { it.copy(showCreatePostSheet = false) }
    }

    fun createPost(
        type: ContentType,
        title: String,
        caption: String,
        keywordsRaw: String,
        hashtagsRaw: String,
        durationText: String,
        mediaUriString: String?,
        audience: PostAudience = PostAudience.PUBLIC
    ) {
        val user = _uiState.value.activeUser ?: return
        val cleanCaption = caption.trim()
        val cleanTitle = title.trim()
        if (cleanCaption.isEmpty() && cleanTitle.isEmpty() && mediaUriString == null) return

        val keywords = RecommendationEngine.parseKeywords(keywordsRaw)
        val hashtags = RecommendationEngine.parseHashtags(hashtagsRaw)
        val resolvedDuration = when (type) {
            ContentType.REEL -> durationText.trim().ifBlank { "0:30" }
            ContentType.LONG_VIDEO -> durationText.trim().ifBlank { "08:45" }
            else -> ""
        }

        viewModelScope.launch {
            val result = repository.createPost(
                user = user,
                type = type,
                title = cleanTitle,
                caption = cleanCaption,
                keywords = keywords,
                hashtags = hashtags,
                durationText = resolvedDuration,
                mediaUriString = mediaUriString,
                audience = audience
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        showCreatePostSheet = false,
                        toastMessage = "${type.label} published!"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(toastMessage = err.message ?: "Failed to publish post") }
            }
        }
    }

    fun openEditPost(postId: String) {
        _uiState.update { it.copy(editPostTargetPostId = postId) }
    }

    fun closeEditPost() {
        _uiState.update { it.copy(editPostTargetPostId = null) }
    }

    fun savePostEdits(
        postId: String,
        title: String,
        caption: String,
        keywordsRaw: String,
        hashtagsRaw: String,
        audience: PostAudience
    ) {
        val cleanTitle = title.trim()
        val cleanCaption = caption.trim()
        val keywords = RecommendationEngine.parseKeywords(keywordsRaw)
        val hashtags = RecommendationEngine.parseHashtags(hashtagsRaw)
        viewModelScope.launch {
            repository.editPost(
                postId = postId,
                title = cleanTitle,
                caption = cleanCaption,
                keywords = keywords,
                hashtags = hashtags,
                audience = audience
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        editPostTargetPostId = null,
                        toastMessage = "Post updated!"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(toastMessage = err.message ?: "Failed to update post") }
            }
        }
    }

    fun toggleFollow(targetUserId: String, targetName: String = "") {
        val current = _uiState.value.activeUser ?: return
        if (current.id == targetUserId) return
        viewModelScope.launch {
            repository.toggleFollow(current.id, targetUserId)
                .onSuccess { nowFollowing ->
                    val who = targetName.ifBlank { "creator" }
                    _uiState.update {
                        it.copy(
                            toastMessage = if (nowFollowing) "Following $who" else "Unfollowed $who"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message ?: "Could not update follow status") }
                }
        }
    }

    fun openShareSheet(postId: String) {
        _uiState.update { it.copy(shareSheetPostId = postId) }
    }

    fun closeShareSheet() {
        _uiState.update { it.copy(shareSheetPostId = null) }
    }

    fun repostToFeed(post: VibnessPost) {
        val user = _uiState.value.activeUser ?: return
        val repostCaption = buildString {
            append("Reposted from ${post.creator.fullName} (${post.creator.username})")
            if (post.caption.isNotBlank()) {
                append("\n\n")
                append(post.caption)
            }
        }
        viewModelScope.launch {
            repository.sharePost(post.id, post.sharesCount)
            repository.createPost(
                user = user,
                type = post.type,
                title = post.title,
                caption = repostCaption,
                keywords = post.keywords,
                hashtags = post.hashtags,
                durationText = post.durationText,
                mediaUriString = post.mediaUriString,
                audience = PostAudience.PUBLIC
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        shareSheetPostId = null,
                        toastMessage = "Shared to your Vibness feed!"
                    )
                }
                pushNotification(
                    type = NotificationType.SHARE,
                    title = "Post Reposted",
                    message = "Shared ${post.creator.fullName}'s post to your feed.",
                    relatedPostId = post.id
                )
            }.onFailure { err ->
                _uiState.update { it.copy(toastMessage = err.message ?: "Could not repost") }
            }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            val result = repository.deletePost(postId)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        videoPlayerPostId = if (it.videoPlayerPostId == postId) null else it.videoPlayerPostId,
                        commentSheetPostId = if (it.commentSheetPostId == postId) null else it.commentSheetPostId,
                        toastMessage = "Post deleted"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(toastMessage = err.message ?: "Could not delete post") }
            }
        }
    }

    fun toggleLike(postId: String) {
        val user = _uiState.value.activeUser ?: return
        val post = _uiState.value.posts.firstOrNull { it.id == postId } ?: return
        val currentlyLiked = post.isLikedBy(user.id)

        if (!currentlyLiked) {
            val updatedSignals = RecommendationEngine.boostSignals(
                current = _uiState.value.viewerSignals,
                post = post,
                fromLike = true
            )
            repository.preferencesStore.saveSignals(user.id, updatedSignals)
            _uiState.update { it.copy(viewerSignals = updatedSignals) }
            pushNotification(
                type = NotificationType.LIKE,
                title = "Post Liked",
                message = "Liked \"${post.title.ifBlank { post.caption }.take(36)}\" — your For You ranking updated.",
                relatedPostId = post.id
            )
        }

        viewModelScope.launch {
            repository.toggleLike(postId, user.id, currentlyLiked)
                .onFailure { err -> _uiState.update { it.copy(toastMessage = err.message) } }
        }
    }

    fun sharePost(postId: String) {
        val user = _uiState.value.activeUser ?: return
        val post = _uiState.value.posts.firstOrNull { it.id == postId } ?: return
        val updatedSignals = RecommendationEngine.boostSignals(
            current = _uiState.value.viewerSignals,
            post = post,
            fromShareOrComment = true
        )
        repository.preferencesStore.saveSignals(user.id, updatedSignals)
        _uiState.update { it.copy(viewerSignals = updatedSignals) }

        viewModelScope.launch {
            repository.sharePost(postId, post.sharesCount)
                .onSuccess {
                    _uiState.update { it.copy(toastMessage = "Post link copied & shared!") }
                    pushNotification(
                        type = NotificationType.SHARE,
                        title = "Post Shared",
                        message = "Shared \"${post.title.ifBlank { post.caption }.take(36)}\"",
                        relatedPostId = post.id
                    )
                }
                .onFailure { err ->
                    _uiState.update { it.copy(toastMessage = err.message) }
                }
        }
    }

    fun recordPostWatch(postId: String) {
        val user = _uiState.value.activeUser ?: return
        val post = _uiState.value.posts.firstOrNull { it.id == postId } ?: return
        val updatedSignals = RecommendationEngine.boostSignals(
            current = _uiState.value.viewerSignals,
            post = post,
            fromWatch = true
        )
        repository.preferencesStore.saveSignals(user.id, updatedSignals)
        _uiState.update { it.copy(viewerSignals = updatedSignals) }

        viewModelScope.launch {
            repository.recordPostView(postId, post.viewsCount)
        }
    }

    fun openComments(postId: String) {
        _uiState.update { it.copy(commentSheetPostId = postId) }
    }

    fun closeComments() {
        _uiState.update { it.copy(commentSheetPostId = null) }
    }

    fun addComment(postId: String, commentText: String) {
        val user = _uiState.value.activeUser ?: return
        val post = _uiState.value.posts.firstOrNull { it.id == postId }
        val clean = commentText.trim()
        if (clean.isEmpty()) return

        if (post != null) {
            val updatedSignals = RecommendationEngine.boostSignals(
                current = _uiState.value.viewerSignals,
                post = post,
                fromShareOrComment = true
            )
            repository.preferencesStore.saveSignals(user.id, updatedSignals)
            _uiState.update { it.copy(viewerSignals = updatedSignals) }
        }

        viewModelScope.launch {
            repository.addComment(postId, user, clean)
                .onSuccess {
                    pushNotification(
                        type = NotificationType.COMMENT,
                        title = "New Comment Posted",
                        message = "${user.fullName}: \"$clean\"",
                        relatedPostId = postId
                    )
                }
                .onFailure { err -> _uiState.update { it.copy(toastMessage = err.message) } }
        }
    }

    fun openVideoPlayer(postId: String) {
        recordPostWatch(postId)
        _uiState.update { it.copy(videoPlayerPostId = postId) }
    }

    fun closeVideoPlayer() {
        _uiState.update { it.copy(videoPlayerPostId = null) }
    }

    // --- Messaging, Voice Notes & Audio/Video Calls ---

    fun startOrOpenChat(recipientQuery: String) {
        val current = _uiState.value.activeUser ?: return
        val clean = recipientQuery.trim()
        if (clean.isEmpty()) return

        val normalizedHandle = normalizeUsername(clean)
        val matchedUser = _uiState.value.directoryUsers.firstOrNull { acc ->
            acc.username.equals(normalizedHandle, ignoreCase = true) ||
                acc.fullName.equals(clean, ignoreCase = true)
        }

        viewModelScope.launch {
            repository.startOrOpenChat(current, matchedUser, clean)
                .onSuccess { chatId ->
                    _uiState.update { it.copy(selectedTab = MainTab.MESSAGES) }
                    openChatThread(chatId)
                }
                .onFailure { err -> _uiState.update { it.copy(toastMessage = err.message) } }
        }
    }

    fun openChatThread(threadId: String) {
        activeMessagesJob?.cancel()
        _uiState.update { it.copy(activeChatId = threadId, activeChatMessages = emptyList()) }
        activeMessagesJob = viewModelScope.launch {
            repository.observeActiveChatMessages(threadId)
                .catch { err -> _uiState.update { it.copy(toastMessage = err.message) } }
                .collect { msgs ->
                    _uiState.update { it.copy(activeChatMessages = msgs) }
                }
        }
    }

    fun closeChatThread() {
        activeMessagesJob?.cancel()
        _uiState.update { it.copy(activeChatId = null, activeChatMessages = emptyList()) }
    }

    fun sendMessage(threadId: String, text: String) {
        val current = _uiState.value.activeUser ?: return
        val thread = _uiState.value.userChats.firstOrNull { it.id == threadId } ?: return
        val clean = text.trim()
        if (clean.isEmpty()) return

        viewModelScope.launch {
            repository.sendMessage(
                chatId = threadId,
                senderId = current.id,
                memberUids = thread.participantIds,
                text = clean,
                messageType = ChatMessageType.TEXT
            ).onFailure { err ->
                _uiState.update { it.copy(toastMessage = err.message) }
            }
        }
    }

    fun sendVoiceMessage(threadId: String, durationSec: Int, voiceUriString: String?) {
        val current = _uiState.value.activeUser ?: return
        val thread = _uiState.value.userChats.firstOrNull { it.id == threadId } ?: return
        val safeSec = durationSec.coerceAtLeast(1)
        val label = "Voice message (${formatDurationMmSs(safeSec)})"

        viewModelScope.launch {
            repository.sendMessage(
                chatId = threadId,
                senderId = current.id,
                memberUids = thread.participantIds,
                text = label,
                messageType = ChatMessageType.VOICE,
                voiceDurationSec = safeSec,
                voiceUriString = voiceUriString
            ).onSuccess {
                pushNotification(
                    type = NotificationType.VOICE_MESSAGE,
                    title = "Voice Message Sent",
                    message = "Sent $label to ${thread.participantName}",
                    relatedChatId = threadId
                )
            }.onFailure { err ->
                _uiState.update { it.copy(toastMessage = err.message) }
            }
        }
    }

    fun sendAttachmentMessage(
        threadId: String,
        messageType: ChatMessageType,
        uriString: String,
        displayName: String,
        mimeType: String?
    ) {
        val current = _uiState.value.activeUser ?: return
        val thread = _uiState.value.userChats.firstOrNull { it.id == threadId } ?: return
        val safeName = displayName.ifBlank {
            if (messageType == ChatMessageType.IMAGE) "photo.jpg" else "attachment"
        }
        val previewLabel = if (messageType == ChatMessageType.IMAGE) {
            "Photo: $safeName"
        } else {
            "File: $safeName"
        }

        viewModelScope.launch {
            repository.sendMessage(
                chatId = threadId,
                senderId = current.id,
                memberUids = thread.participantIds,
                text = previewLabel,
                messageType = messageType,
                attachmentUriString = uriString,
                attachmentName = safeName,
                attachmentMimeType = mimeType
            ).onSuccess {
                _uiState.update { it.copy(toastMessage = "$previewLabel sent") }
            }.onFailure { err ->
                _uiState.update { it.copy(toastMessage = err.message ?: "Could not send attachment") }
            }
        }
    }

    fun startCall(thread: ChatThread, isVideoCall: Boolean) {
        activeCallJob?.cancel()
        _uiState.update {
            it.copy(
                activeCall = ActiveCallSession(
                    threadId = thread.id,
                    participantName = thread.participantName,
                    participantHandle = thread.participantHandle,
                    participantVerified = thread.participantVerified,
                    participantAvatarUri = thread.participantAvatarUri,
                    isVideoCall = isVideoCall,
                    isConnected = false,
                    elapsedSeconds = 0,
                    isMuted = false,
                    isSpeakerOn = isVideoCall,
                    isCameraEnabled = isVideoCall
                )
            )
        }

        activeCallJob = viewModelScope.launch {
            delay(1400L)
            _uiState.update { state ->
                val call = state.activeCall ?: return@update state
                state.copy(activeCall = call.copy(isConnected = true))
            }
            while (true) {
                delay(1000L)
                val call = _uiState.value.activeCall ?: break
                _uiState.update { it.copy(activeCall = call.copy(elapsedSeconds = call.elapsedSeconds + 1)) }
            }
        }
    }

    fun toggleCallMute() {
        _uiState.update { state ->
            val call = state.activeCall ?: return@update state
            state.copy(activeCall = call.copy(isMuted = !call.isMuted))
        }
    }

    fun toggleCallSpeaker() {
        _uiState.update { state ->
            val call = state.activeCall ?: return@update state
            state.copy(activeCall = call.copy(isSpeakerOn = !call.isSpeakerOn))
        }
    }

    fun toggleCallCamera() {
        _uiState.update { state ->
            val call = state.activeCall ?: return@update state
            state.copy(activeCall = call.copy(isCameraEnabled = !call.isCameraEnabled))
        }
    }

    fun endCall() {
        activeCallJob?.cancel()
        val call = _uiState.value.activeCall ?: return
        val current = _uiState.value.activeUser
        val thread = _uiState.value.userChats.firstOrNull { it.id == call.threadId }
        val durationText = if (call.isConnected) formatDurationMmSs(call.elapsedSeconds) else "Cancelled"
        val summary = if (call.isVideoCall) {
            "Video Call • $durationText"
        } else {
            "Audio Call • $durationText"
        }

        _uiState.update { it.copy(activeCall = null) }

        if (current != null && thread != null) {
            viewModelScope.launch {
                repository.sendMessage(
                    chatId = thread.id,
                    senderId = current.id,
                    memberUids = thread.participantIds,
                    text = summary,
                    messageType = ChatMessageType.CALL,
                    voiceDurationSec = call.elapsedSeconds
                )
            }
            pushNotification(
                type = NotificationType.CALL,
                title = if (call.isVideoCall) "Video Call Summary" else "Audio Call Summary",
                message = "${call.participantName}: $summary",
                relatedChatId = thread.id
            )
        }
    }

    // --- Post Promotion (bKash, Nagad, Rocket, Upay Send Money to 01577036770) ---

    fun openPromotionSetup(post: VibnessPost) {
        _uiState.update { it.copy(promotionDraft = PromotionDraft(post = post)) }
    }

    fun updatePromotionDuration(days: Int) {
        _uiState.update { state ->
            state.copy(promotionDraft = state.promotionDraft?.copy(durationDays = days.coerceIn(1, 14)))
        }
    }

    fun updatePromotionBudget(budgetBdt: Int) {
        _uiState.update { state ->
            state.copy(promotionDraft = state.promotionDraft?.copy(budgetBdt = budgetBdt.coerceIn(200, 5000)))
        }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _uiState.update { state ->
            state.copy(promotionDraft = state.promotionDraft?.copy(selectedMethod = method))
        }
    }

    fun backToPromotionSetup() {
        _uiState.update { state ->
            state.copy(promotionDraft = state.promotionDraft?.copy(selectedMethod = null))
        }
    }

    fun submitSendMoneyPayment(senderPhone: String, transactionId: String) {
        val user = _uiState.value.activeUser ?: return
        val draft = _uiState.value.promotionDraft ?: return
        val method = draft.selectedMethod ?: return
        val cleanPhone = normalizePhone(senderPhone)
        val cleanTrx = transactionId.trim().uppercase()
        if (!isValidPhone(cleanPhone) || cleanTrx.length < 4) return

        viewModelScope.launch {
            val result = repository.submitPromotion(
                user = user,
                post = draft.post,
                durationDays = draft.durationDays,
                budgetBdt = draft.budgetBdt,
                estimatedReach = draft.estimatedReachRange,
                method = method,
                senderPhone = cleanPhone,
                transactionId = cleanTrx
            )
            result.onSuccess { info ->
                _uiState.update { state ->
                    state.copy(
                        promotionDraft = draft.copy(submittedInfo = info),
                        toastMessage = "Promotion submitted via ${method.displayName} (TrxID: $cleanTrx)"
                    )
                }
                pushNotification(
                    type = NotificationType.PROMOTION,
                    title = "Post Promotion Submitted",
                    message = "৳${draft.budgetBdt} via ${method.displayName} (TrxID: $cleanTrx) • Reach ${draft.estimatedReachRange}",
                    relatedPostId = draft.post.id
                )
            }.onFailure { err ->
                _uiState.update { it.copy(toastMessage = err.message ?: "Promotion failed") }
            }
        }
    }

    fun dismissPromotionFlow() {
        _uiState.update { it.copy(promotionDraft = null) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    override fun onCleared() {
        userScopedJobs.forEach { it.cancel() }
        activeMessagesJob?.cancel()
        activeCallJob?.cancel()
        autoEngagementJob?.cancel()
        super.onCleared()
    }

    private fun normalizePhone(raw: String): String = raw.filter { it.isDigit() }

    private fun isValidPhone(digits: String): Boolean = digits.length in 10..13

    private fun normalizeUsername(raw: String): String {
        val trimmed = raw.trim().replace(" ", "").lowercase()
        return if (trimmed.startsWith("@")) trimmed else "@$trimmed"
    }

    class Factory(
        private val repository: VibnessRepository,
        private val autoSkipIntroForSession: Boolean = false
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return VibnessViewModel(
                repository = repository,
                autoSkipIntroForSession = autoSkipIntroForSession
            ) as T
        }
    }
}
