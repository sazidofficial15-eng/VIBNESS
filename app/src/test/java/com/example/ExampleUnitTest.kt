package com.example

import com.example.data.InMemoryVibnessRepository
import com.example.model.AuthMode
import com.example.model.ChatMessageType
import com.example.model.ContentType
import com.example.model.FeedSortMode
import com.example.model.PaymentMethod
import com.example.model.RecommendationEngine
import com.example.model.VIBNESS_SEND_MONEY_NUMBER
import com.example.viewmodel.VibnessViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {

  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun intro_3s_phone_otp_register_login_forgot_password_empty_state_edit_profile_voice_calls_and_promo() =
    runTest(testDispatcher) {
      val repo = InMemoryVibnessRepository()
      val vm = VibnessViewModel(repository = repo)

      // 1. Mandatory 3-second intro screen before Auth, defaulting to Login tab
      assertTrue(vm.uiState.value.showIntro)
      assertEquals(AuthMode.LOGIN, vm.uiState.value.authMode)
      advanceTimeBy(2000L)
      runCurrent()
      assertTrue(vm.uiState.value.showIntro)
      advanceTimeBy(1100L)
      runCurrent()
      assertFalse(vm.uiState.value.showIntro)

      // 2. Clean empty state before any user/posts exist
      assertNull(vm.uiState.value.activeUser)
      assertFalse(vm.uiState.value.isAuthenticated)
      assertEquals(0, vm.uiState.value.posts.size)
      assertEquals(0, vm.uiState.value.reels.size)
      assertEquals(0, vm.uiState.value.longVideos.size)
      assertEquals(0, vm.uiState.value.userChats.size)
      assertEquals(0, vm.uiState.value.notifications.size)

      // 3. Phone OTP Registration (Full Name, @username, Phone, OTP, Password, Confirm)
      vm.switchAuthMode(AuthMode.REGISTER)
      vm.sendOtpForRegister("01711223344")
      runCurrent()
      val regOtp = vm.uiState.value.simulatedSmsToast?.otpCode
      assertNotNull(regOtp)

      // Mismatched password fails
      vm.registerAccount("Rafiq Hasan", "rafiq.bd", "01711223344", regOtp!!, "secret123", "wrong123")
      runCurrent()
      assertFalse(vm.uiState.value.isAuthenticated)
      assertNotNull(vm.uiState.value.authError)

      // Valid registration enters app and produces a welcome notification
      vm.registerAccount("Rafiq Hasan", "rafiq.bd", "01711223344", regOtp, "secret123", "secret123")
      runCurrent()
      assertTrue(vm.uiState.value.isAuthenticated)
      assertEquals("@rafiq.bd", vm.uiState.value.activeUser?.username)
      assertTrue(vm.uiState.value.unreadNotificationsCount >= 1)

      // 4. Logout -> Login failure -> Forgot Password OTP recovery -> Login success
      vm.logoutSession()
      runCurrent()
      assertFalse(vm.uiState.value.isAuthenticated)
      assertEquals(AuthMode.LOGIN, vm.uiState.value.authMode)

      vm.loginWithPhone("01711223344", "badpass")
      runCurrent()
      assertFalse(vm.uiState.value.isAuthenticated)

      vm.switchAuthMode(AuthMode.FORGOT_PASSWORD)
      vm.sendOtpForPasswordReset("01711223344")
      runCurrent()
      val resetOtp = vm.uiState.value.simulatedSmsToast?.otpCode
      assertNotNull(resetOtp)

      vm.updatePasswordWithOtp("01711223344", resetOtp!!, "newpass456", "newpass456")
      runCurrent()
      assertEquals(AuthMode.LOGIN, vm.uiState.value.authMode)

      vm.loginWithPhone("01711223344", "newpass456")
      runCurrent()
      assertTrue(vm.uiState.value.isAuthenticated)

      // 5. Edit Profile toggles Verified Badge ON/OFF & updates bio
      vm.saveProfileEdits(
        fullName = "Rafiq H.",
        usernameInput = "rafiq.pulse",
        bio = "Crimson Pulse creator",
        isVerified = true,
        avatarUriString = null,
        coverBannerUriString = null
      )
      runCurrent()
      assertTrue(vm.uiState.value.activeUser?.isVerified == true)
      assertEquals("@rafiq.pulse", vm.uiState.value.activeUser?.username)

      // 6. Create posts with Keywords & Hashtags + Search & Notification bar + YouTube Recommendation ranking
      vm.createPost(
        type = ContentType.LONG_VIDEO,
        title = "Valorant Ranked Highlights",
        caption = "Insane clutch in Dhaka server",
        keywordsRaw = "gaming, esports, fps",
        hashtagsRaw = "#gaming #highlights",
        durationText = "10:15",
        mediaUriString = null
      )
      vm.createPost(
        type = ContentType.LONG_VIDEO,
        title = "Homemade Biryani Recipe",
        caption = "Easy weekend cooking guide",
        keywordsRaw = "cooking, food, kitchen",
        hashtagsRaw = "#cooking #food",
        durationText = "07:20",
        mediaUriString = null
      )
      runCurrent()
      assertEquals(2, vm.uiState.value.longVideos.size)

      val gamingVideo = vm.uiState.value.posts.first { it.title.contains("Valorant") }
      val cookingVideo = vm.uiState.value.posts.first { it.title.contains("Biryani") }

      // Engagement & viewer signals boost gaming video above cooking video
      vm.toggleLike(gamingVideo.id)
      vm.addComment(gamingVideo.id, "Insane clutch!")
      vm.sharePost(gamingVideo.id)
      vm.recordPostWatch(gamingVideo.id)
      runCurrent()

      val ranked = vm.uiState.value.rankedFeedPosts
      assertEquals(gamingVideo.id, ranked.first().post.id)
      assertTrue(
        RecommendationEngine.computeEngagementScore(vm.uiState.value.posts.first { it.id == gamingVideo.id }) >
          RecommendationEngine.computeEngagementScore(vm.uiState.value.posts.first { it.id == cookingVideo.id })
      )

      // Search filters by hashtag / keyword / user
      vm.updateSearchQuery("#cooking")
      runCurrent()
      assertEquals(1, vm.uiState.value.rankedFeedPosts.size)
      assertEquals(cookingVideo.id, vm.uiState.value.rankedFeedPosts.first().post.id)

      vm.updateSearchQuery("Rafiq")
      runCurrent()
      assertEquals(1, vm.uiState.value.matchingSearchUsers.size)
      vm.updateSearchQuery("")
      vm.selectFeedSortMode(FeedSortMode.TRENDING)
      runCurrent()
      assertEquals(gamingVideo.id, vm.uiState.value.rankedFeedPosts.first().post.id)

      // Mark all notifications read clears unread counter
      assertTrue(vm.uiState.value.unreadNotificationsCount > 0)
      vm.markAllNotificationsRead()
      assertEquals(0, vm.uiState.value.unreadNotificationsCount)

      // 7. Voice message + Audio & Video Call flow + Call log persistence
      vm.startOrOpenChat("@rafiq.pulse")
      runCurrent()
      val chatId = vm.uiState.value.activeChatId!!

      vm.sendVoiceMessage(chatId, durationSec = 6, voiceUriString = null)
      runCurrent()
      assertEquals(1, vm.uiState.value.activeChatMessages.size)
      assertEquals(ChatMessageType.VOICE, vm.uiState.value.activeChatMessages.first().messageType)
      assertEquals(6, vm.uiState.value.activeChatMessages.first().voiceDurationSec)

      val thread = vm.uiState.value.activeChat!!
      vm.startCall(thread, isVideoCall = true)
      runCurrent()
      assertNotNull(vm.uiState.value.activeCall)
      advanceTimeBy(3500L)
      runCurrent()
      assertTrue(vm.uiState.value.activeCall?.isConnected == true)
      assertTrue((vm.uiState.value.activeCall?.elapsedSeconds ?: 0) >= 2)
      vm.toggleCallMute()
      assertTrue(vm.uiState.value.activeCall?.isMuted == true)
      vm.endCall()
      runCurrent()

      assertNull(vm.uiState.value.activeCall)
      assertEquals(2, vm.uiState.value.activeChatMessages.size)
      assertEquals(ChatMessageType.CALL, vm.uiState.value.activeChatMessages.last().messageType)
      assertTrue(vm.uiState.value.activeChatMessages.last().text.startsWith("Video Call"))

      // 8. Post Promotion via bKash Send Money (01577036770)
      vm.openPromotionSetup(gamingVideo)
      vm.updatePromotionDuration(7)
      vm.updatePromotionBudget(1200)
      vm.selectPaymentMethod(PaymentMethod.BKASH)
      vm.submitSendMoneyPayment("01711223344", "BKH991827")
      runCurrent()

      val promotedPost = vm.uiState.value.posts.first { it.id == gamingVideo.id }
      assertTrue(promotedPost.isPromoted)
      assertEquals(VIBNESS_SEND_MONEY_NUMBER, promotedPost.promotionInfo?.receiverNumber)
      vm.dismissPromotionFlow()
    }
}
