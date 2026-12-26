package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.LocalStorageVibnessRepository
import com.example.model.ContentType
import com.example.model.MainTab
import com.example.model.UserAccount
import com.example.ui.components.ActiveCallOverlay
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.CreatePostModal
import com.example.ui.components.CreateStoryModal
import com.example.ui.components.EditPostModal
import com.example.ui.components.EditProfileModal
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.PromotionFlowModal
import com.example.ui.components.SharePostBottomSheet
import com.example.ui.components.StoryViewerDialog
import com.example.ui.components.VerificationPaymentModal
import com.example.ui.components.VibnessLogoMark
import com.example.ui.screens.AnalyticsDashboardModal
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.IntroSplashScreen
import com.example.ui.screens.LongVideosScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VideoPlayerModal
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OceanCobalt
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VibnessTheme
import com.example.viewmodel.VibnessUiState
import com.example.viewmodel.VibnessViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        val repository = LocalStorageVibnessRepository(applicationContext)
        setContent {
            VibnessTheme {
                val viewModel: VibnessViewModel = viewModel(
                    factory = VibnessViewModel.Factory(repository = repository)
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                VibnessRoot(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun VibnessRoot(
    uiState: VibnessUiState,
    viewModel: VibnessViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val activityContext = LocalContext.current
    var createInitialType by remember { mutableStateOf(ContentType.TEXT) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                activityContext,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(uiState.activeCall?.threadId) {
        hasCameraPermission = ContextCompat.checkSelfPermission(
            activityContext,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    LaunchedEffect(uiState.toastMessage) {
        val message = uiState.toastMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearToast()
        }
    }

    val screenPhase = when {
        uiState.showIntro -> "INTRO"
        !uiState.isAuthenticated -> "AUTH"
        else -> "MAIN"
    }

    Crossfade(
        targetState = screenPhase,
        animationSpec = tween(durationMillis = 320),
        label = "vibness_root_phase"
    ) { phase ->
        when (phase) {
            "INTRO" -> {
                IntroSplashScreen(onEnterClick = viewModel::enterVibness)
            }
            "AUTH" -> {
                AuthScreen(
                    authMode = uiState.authMode,
                    isBusy = uiState.isAuthBusy,
                    authError = uiState.authError,
                    simulatedSmsToast = uiState.simulatedSmsToast,
                    isRegisterOtpVerified = uiState.isRegisterOtpVerified,
                    onSwitchAuthMode = viewModel::switchAuthMode,
                    onDismissSmsToast = viewModel::dismissSmsToast,
                    onSetAuthError = viewModel::setAuthError,
                    onClearAuthError = viewModel::clearAuthError,
                    onSendOtpForRegister = viewModel::sendOtpForRegister,
                    onVerifyRegisterOtp = viewModel::verifyRegisterOtp,
                    onResetRegisterOtp = viewModel::resetRegisterOtpVerification,
                    onSendOtpForReset = viewModel::sendOtpForPasswordReset,
                    onRegister = viewModel::registerAccount,
                    onLogin = viewModel::loginWithPhone,
                    onUpdatePassword = viewModel::updatePasswordWithOtp
                )
            }
            else -> {
                val activeUser = uiState.activeUser ?: return@Crossfade
                VibnessMainShell(
                    activeUser = activeUser,
                    uiState = uiState,
                    snackbarHostState = snackbarHostState,
                    viewModel = viewModel,
                    onOpenCreateWithType = { type ->
                        createInitialType = type
                        viewModel.openCreatePostSheet()
                    }
                )
            }
        }
    }

    val currentUser = uiState.activeUser
    if (!uiState.showIntro && uiState.isAuthenticated && currentUser != null) {
        if (uiState.showCreatePostSheet) {
            CreatePostModal(
                initialType = createInitialType,
                onDismiss = viewModel::closeCreatePostSheet,
                onPublish = viewModel::createPost
            )
        }

        if (uiState.showCreateStoryModal) {
            CreateStoryModal(
                onDismiss = viewModel::closeCreateStoryModal,
                onPublish = viewModel::createStory
            )
        }

        uiState.activeStoryViewerIndex?.let { startIndex ->
            StoryViewerDialog(
                stories = uiState.activeStories,
                initialIndex = startIndex,
                currentUserId = currentUser.id,
                onStoryViewed = viewModel::recordStoryView,
                onDeleteStory = viewModel::deleteStory,
                onDismiss = viewModel::closeStoryViewer
            )
        }

        if (uiState.showAnalyticsDashboard) {
            AnalyticsDashboardModal(
                user = currentUser,
                summary = uiState.analyticsSummary,
                ownPosts = uiState.userOwnPosts,
                ownStories = uiState.userOwnStories,
                onPromotePost = viewModel::openPromotionSetup,
                onOpenVerification = viewModel::openEditProfileModal,
                onDismiss = viewModel::closeAnalyticsDashboard
            )
        }

        if (uiState.showSettingsScreen) {
            SettingsScreen(
                user = currentUser,
                onBack = viewModel::closeSettings,
                onTogglePrivacy = viewModel::setAccountPrivacy,
                onToggleAutoEngagement = viewModel::toggleAutoEngagement,
                onChangePassword = viewModel::changeAccountPassword,
                onOpenEditProfile = viewModel::openEditProfileModal,
                onLogout = viewModel::logoutSession
            )
        }

        if (uiState.showEditProfileModal) {
            EditProfileModal(
                user = currentUser,
                onDismiss = viewModel::closeEditProfileModal,
                onSave = viewModel::saveProfileEdits
            )
        }

        if (uiState.showNotificationsSheet) {
            NotificationsSheet(
                notifications = uiState.notifications,
                onDismiss = viewModel::closeNotifications,
                onMarkAllRead = viewModel::markAllNotificationsRead,
                onNotificationClick = { notif ->
                    viewModel.markNotificationRead(notif.id)
                    viewModel.closeNotifications()
                    when {
                        notif.relatedChatId != null -> {
                            viewModel.selectTab(MainTab.MESSAGES)
                            viewModel.openChatThread(notif.relatedChatId)
                        }
                        notif.relatedPostId != null -> {
                            val target = uiState.posts.firstOrNull { it.id == notif.relatedPostId }
                            when (target?.type) {
                                ContentType.LONG_VIDEO -> viewModel.openVideoPlayer(target.id)
                                ContentType.REEL -> viewModel.selectTab(MainTab.REELS)
                                else -> viewModel.selectTab(MainTab.HOME)
                            }
                        }
                    }
                }
            )
        }

        uiState.verificationDraft?.let { vDraft ->
            VerificationPaymentModal(
                draft = vDraft,
                onDismiss = viewModel::dismissVerificationFlow,
                onSelectPaymentMethod = viewModel::selectVerificationPaymentMethod,
                onBackToPicker = viewModel::backToVerificationMethodPicker,
                onSubmitPayment = viewModel::submitVerificationPayment,
                onCopiedNumber = { viewModel.showToast("Copied 01577036770 to clipboard") }
            )
        }

        uiState.commentTargetPost?.let { post ->
            CommentsBottomSheet(
                post = post,
                onDismiss = viewModel::closeComments,
                onAddComment = { text -> viewModel.addComment(post.id, text) }
            )
        }

        uiState.editTargetPost?.let { post ->
            EditPostModal(
                post = post,
                onDismiss = viewModel::closeEditPost,
                onSave = { title, caption, keywordsRaw, hashtagsRaw, audience ->
                    viewModel.savePostEdits(post.id, title, caption, keywordsRaw, hashtagsRaw, audience)
                }
            )
        }

        uiState.shareTargetPost?.let { post ->
            SharePostBottomSheet(
                post = post,
                onDismiss = viewModel::closeShareSheet,
                onCopyLink = { viewModel.sharePost(post.id) },
                onSystemShare = { viewModel.sharePost(post.id) },
                onRepostToFeed = { viewModel.repostToFeed(post) }
            )
        }

        uiState.videoPlayerPost?.let { video ->
            VideoPlayerModal(
                video = video,
                recommendedNext = uiState.recommendedNextFor(video.id),
                currentUserId = currentUser.id,
                onDismiss = viewModel::closeVideoPlayer,
                onSelectRecommended = viewModel::openVideoPlayer,
                onToggleLike = { viewModel.toggleLike(video.id) },
                onOpenComments = { viewModel.openComments(video.id) },
                onShare = { viewModel.sharePost(video.id) },
                onPromote = { viewModel.openPromotionSetup(video) }
            )
        }

        uiState.promotionDraft?.let { draft ->
            PromotionFlowModal(
                draft = draft,
                onDismiss = viewModel::dismissPromotionFlow,
                onUpdateDuration = viewModel::updatePromotionDuration,
                onUpdateBudget = viewModel::updatePromotionBudget,
                onSelectPaymentMethod = viewModel::selectPaymentMethod,
                onBackToSetup = viewModel::backToPromotionSetup,
                onSubmitPayment = viewModel::submitSendMoneyPayment,
                onCopiedNumber = { viewModel.showToast("Copied 01577036770 to clipboard") }
            )
        }

        uiState.activeCall?.let { callSession ->
            ActiveCallOverlay(
                session = callSession,
                hasCameraPermission = hasCameraPermission,
                onRequestCameraPermission = {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                },
                onToggleMute = viewModel::toggleCallMute,
                onToggleSpeaker = viewModel::toggleCallSpeaker,
                onToggleCamera = viewModel::toggleCallCamera,
                onEndCall = viewModel::endCall
            )
        }
    }
}

@Composable
private fun VibnessMainShell(
    activeUser: UserAccount,
    uiState: VibnessUiState,
    snackbarHostState: SnackbarHostState,
    viewModel: VibnessViewModel,
    onOpenCreateWithType: (ContentType) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        val useNavigationRail = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianVoid,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SlateElevated,
                        contentColor = TextPrimary,
                        actionColor = EmeraldSuccess,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    VibnessBottomNavBar(
                        selectedTab = uiState.selectedTab,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    VibnessNavRail(
                        selectedTab = uiState.selectedTab,
                        onSelectTab = viewModel::selectTab
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = uiState.selectedTab,
                        label = "main_tab_switch"
                    ) { tab ->
                        when (tab) {
                            MainTab.HOME -> HomeFeedScreen(
                                currentUser = activeUser,
                                rankedPosts = uiState.rankedFeedPosts,
                                stories = uiState.activeStories,
                                matchingUsers = uiState.matchingSearchUsers,
                                selectedFilter = uiState.selectedFeedFilter,
                                sortMode = uiState.feedSortMode,
                                searchQuery = uiState.searchQuery,
                                unreadNotificationsCount = uiState.unreadNotificationsCount,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onTapTag = viewModel::tapKeywordOrHashtag,
                                onOpenNotifications = viewModel::openNotifications,
                                onOpenAnalytics = viewModel::openAnalyticsDashboard,
                                onOpenCreateStory = viewModel::openCreateStoryModal,
                                onOpenStoryViewer = viewModel::openStoryViewer,
                                onSelectSortMode = viewModel::selectFeedSortMode,
                                onSelectFilter = viewModel::selectFeedFilter,
                                onCreatePostClick = { onOpenCreateWithType(ContentType.TEXT) },
                                onMessageUserClick = viewModel::startOrOpenChat,
                                onCopyUsername = { handle -> viewModel.showToast("Copied $handle") },
                                onToggleLike = viewModel::toggleLike,
                                onOpenComments = viewModel::openComments,
                                onSharePost = viewModel::openShareSheet,
                                onEditPost = viewModel::openEditPost,
                                onToggleFollow = viewModel::toggleFollow,
                                onDeletePost = viewModel::deletePost,
                                onPromotePost = viewModel::openPromotionSetup,
                                onOpenReelTab = { reelId ->
                                    viewModel.recordPostWatch(reelId)
                                    viewModel.selectTab(MainTab.REELS)
                                },
                                onOpenVideoPlayer = viewModel::openVideoPlayer
                            )
                            MainTab.REELS -> ReelsScreen(
                                reels = uiState.reels,
                                currentUserId = activeUser.id,
                                onCreateReelClick = { onOpenCreateWithType(ContentType.REEL) },
                                onWatchReel = viewModel::recordPostWatch,
                                onTapTag = viewModel::tapKeywordOrHashtag,
                                onToggleLike = viewModel::toggleLike,
                                onOpenComments = viewModel::openComments,
                                onSharePost = viewModel::sharePost,
                                onDeletePost = viewModel::deletePost,
                                onPromotePost = viewModel::openPromotionSetup
                            )
                            MainTab.VIDEOS -> LongVideosScreen(
                                videos = uiState.longVideos,
                                currentUserId = activeUser.id,
                                onCreateVideoClick = { onOpenCreateWithType(ContentType.LONG_VIDEO) },
                                onOpenVideoPlayer = viewModel::openVideoPlayer,
                                onToggleLike = viewModel::toggleLike,
                                onDeletePost = viewModel::deletePost,
                                onPromotePost = viewModel::openPromotionSetup
                            )
                            MainTab.MESSAGES -> MessagesScreen(
                                currentUser = activeUser,
                                directoryUsers = uiState.directoryUsers,
                                chats = uiState.userChats,
                                activeChat = uiState.activeChat,
                                onStartChat = viewModel::startOrOpenChat,
                                onOpenThread = viewModel::openChatThread,
                                onCloseThread = viewModel::closeChatThread,
                                onSendMessage = viewModel::sendMessage,
                                onSendVoiceMessage = viewModel::sendVoiceMessage,
                                onSendAttachment = viewModel::sendAttachmentMessage,
                                onCopyUsername = { handle -> viewModel.showToast("Copied $handle") },
                                onStartCall = viewModel::startCall
                            )
                            MainTab.PROFILE -> ProfileScreen(
                                user = activeUser,
                                allPosts = uiState.posts,
                                analyticsSummary = uiState.analyticsSummary,
                                onEditProfileClick = viewModel::openEditProfileModal,
                                onOpenSettings = viewModel::openSettings,
                                onOpenAnalytics = viewModel::openAnalyticsDashboard,
                                onOpenVerification = viewModel::openVerificationFlow,
                                onCopyUsername = { handle -> viewModel.showToast("Copied $handle") },
                                onLogoutClick = viewModel::logoutSession,
                                onToggleLike = viewModel::toggleLike,
                                onOpenComments = viewModel::openComments,
                                onSharePost = viewModel::openShareSheet,
                                onEditPost = viewModel::openEditPost,
                                onDeletePost = viewModel::deletePost,
                                onPromotePost = viewModel::openPromotionSetup,
                                onOpenReelTab = { viewModel.selectTab(MainTab.REELS) },
                                onOpenVideoPlayer = viewModel::openVideoPlayer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VibnessBottomNavBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = SlateSurface,
        contentColor = TextPrimary,
        tonalElevation = 4.dp
    ) {
        MainTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = { TabIcon(tab = tab, selected = selected) },
                label = { Text(tab.label, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AuroraCyan,
                    selectedTextColor = OceanCobalt,
                    indicatorColor = AuroraCyan.copy(alpha = 0.18f),
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun VibnessNavRail(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationRail(
        containerColor = SlateSurface,
        contentColor = TextPrimary,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.padding(top = 12.dp))
        VibnessLogoMark(size = 40.dp)
        Spacer(modifier = Modifier.padding(top = 20.dp))
        MainTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = { TabIcon(tab = tab, selected = selected) },
                label = { Text(tab.label) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = AuroraCyan,
                    selectedTextColor = OceanCobalt,
                    indicatorColor = AuroraCyan.copy(alpha = 0.18f),
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted
                ),
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun TabIcon(
    tab: MainTab,
    selected: Boolean
) {
    val icon = when (tab) {
        MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        MainTab.REELS -> if (selected) Icons.Filled.PlayCircle else Icons.Outlined.PlayCircle
        MainTab.VIDEOS -> if (selected) Icons.Filled.OndemandVideo else Icons.Outlined.OndemandVideo
        MainTab.MESSAGES -> if (selected) Icons.AutoMirrored.Filled.Chat else Icons.AutoMirrored.Outlined.Chat
        MainTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
    }
    Icon(icon, contentDescription = tab.label)
}
