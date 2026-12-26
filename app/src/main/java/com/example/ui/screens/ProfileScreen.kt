package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.ContentType
import com.example.model.CreatorAnalyticsSummary
import com.example.model.UserAccount
import com.example.model.VIBNESS_APK_DOWNLOAD_URL
import com.example.model.VibnessPost
import com.example.model.computeProfileCompletion
import com.example.model.formatCompactCount
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.PromotedBadge
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IceBlueTint
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OceanCobalt
import com.example.ui.theme.RoseError
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedBlue

@Composable
fun ProfileScreen(
    user: UserAccount,
    allPosts: List<VibnessPost>,
    analyticsSummary: CreatorAnalyticsSummary,
    onEditProfileClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenVerification: () -> Unit,
    onCopyUsername: (String) -> Unit = {},
    onLogoutClick: () -> Unit,
    onToggleLike: (String) -> Unit,
    onOpenComments: (String) -> Unit,
    onSharePost: (String) -> Unit,
    onEditPost: (String) -> Unit = {},
    onDeletePost: (String) -> Unit,
    onPromotePost: (VibnessPost) -> Unit,
    onOpenReelTab: () -> Unit,
    onOpenVideoPlayer: (String) -> Unit
) {
    var selectedProfileTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Posts", "Reels", "Long Videos")

    val userPosts = remember(allPosts, user.id) {
        allPosts.filter { it.creator.id == user.id && (it.type == ContentType.PHOTO || it.type == ContentType.TEXT) }
    }
    val userReels = remember(allPosts, user.id) {
        allPosts.filter { it.creator.id == user.id && it.type == ContentType.REEL }
    }
    val userLongVideos = remember(allPosts, user.id) {
        allPosts.filter { it.creator.id == user.id && it.type == ContentType.LONG_VIDEO }
    }
    val totalUserPostsCount = remember(allPosts, user.id) {
        allPosts.count { it.creator.id == user.id }
    }

    val displayedItems = when (selectedProfileTab) {
        0 -> userPosts
        1 -> userReels
        else -> userLongVideos
    }

    val uriHandler = LocalUriHandler.current
    val clipboardManager = LocalClipboardManager.current
    val completion = remember(user) { computeProfileCompletion(user) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth().background(SlateSurface)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(AuroraCyan, OceanCobalt, IceBlueTint)
                            )
                        )
                ) {
                    if (user.coverBannerUriString != null) {
                        AsyncImage(
                            model = Uri.parse(user.coverBannerUriString),
                            contentDescription = "Cover banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.25f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.92f))
                                .testTag("profile_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Settings & Privacy",
                                tint = TextPrimary
                            )
                        }
                        IconButton(
                            onClick = onLogoutClick,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.92f))
                                .testTag("logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Log out",
                                tint = RoseError
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(y = (-36).dp)
                                .clip(CircleShape)
                                .background(SlateSurface)
                                .padding(4.dp)
                        ) {
                            CreatorAvatar(
                                fullName = user.fullName,
                                avatarUriString = user.avatarUriString,
                                size = 84.dp
                            )
                        }

                        OutlinedButton(
                            onClick = onEditProfileClick,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AuroraCyan),
                            modifier = Modifier
                                .padding(bottom = 14.dp)
                                .testTag("edit_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                tint = AuroraCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Profile", color = AuroraCyan, fontWeight = FontWeight.Bold)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .offset(y = (-20).dp)
                            .fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = user.fullName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("profile_display_name")
                            )
                            if (user.isVerified) {
                                VerifiedBadge(
                                    size = 20.dp,
                                    modifier = Modifier.testTag("profile_verified_badge")
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = user.username,
                                style = MaterialTheme.typography.titleSmall,
                                color = OceanCobalt,
                                modifier = Modifier.testTag("profile_username")
                            )
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(user.username))
                                    onCopyUsername(user.username)
                                },
                                modifier = Modifier.testTag("profile_copy_username_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy username ${user.username}",
                                    tint = OceanCobalt,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (user.isPhoneVerified) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = EmeraldSuccess.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "Phone Verified",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldSuccess,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = user.bio.ifBlank { "No bio yet. Tap Edit Profile to customize your Vibness profile." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (user.bio.isBlank()) TextMuted else TextSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            onClick = onOpenSettings,
                            shape = RoundedCornerShape(12.dp),
                            color = IceBlueTint,
                            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.3f)),
                            modifier = Modifier.testTag("profile_privacy_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (user.isPrivateAccount) Icons.Filled.Lock else Icons.Filled.Public,
                                    contentDescription = null,
                                    tint = OceanCobalt,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = (if (user.isPrivateAccount) "Private Account" else "Public Account") +
                                        " • Personal info hidden • Settings",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OceanCobalt,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProfileStatCard(
                                value = formatCompactCount(user.followersCount),
                                label = "Followers",
                                modifier = Modifier.weight(1f)
                            )
                            ProfileStatCard(
                                value = formatCompactCount(user.followingCount),
                                label = "Following",
                                modifier = Modifier.weight(1f)
                            )
                            ProfileStatCard(
                                value = formatCompactCount(totalUserPostsCount),
                                label = "Posts",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Facebook-style Creator Analytics Dashboard Entry Card
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(onClick = onOpenAnalytics)
                                .testTag("profile_analytics_card"),
                            shape = RoundedCornerShape(18.dp),
                            color = SlateCard,
                            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(AuroraCyan.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.BarChart,
                                            contentDescription = null,
                                            tint = AuroraCyan
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Creator Dashboard",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${formatCompactCount(analyticsSummary.totalViews + analyticsSummary.totalStoryViews)} views • ${String.format("%.1f%%", analyticsSummary.engagementRatePercent)} engagement",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OceanCobalt
                                        )
                                    }
                                }
                                Text(
                                    text = "See Insights",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AuroraCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Auto Blue Verified Badge / Profile Completion Progress Card
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (user.isVerified) IceBlueTint else SlateElevated,
                            border = BorderStroke(1.dp, VerifiedBlue.copy(alpha = 0.55f)),
                            modifier = Modifier.testTag("profile_completion_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (user.isVerified) Icons.Filled.Verified else Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = if (user.isVerified) VerifiedBlue else EmeraldSuccess,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Column {
                                            Text(
                                                text = if (user.isVerified) {
                                                    "Blue Verified Badge Active"
                                                } else {
                                                    "Profile Setup: ${completion.percent}% Complete"
                                                },
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (user.isVerified) {
                                                    "Full profile verified automatically"
                                                } else {
                                                    "Finish ${completion.totalCount - completion.completedCount} more field(s) to auto-unlock Blue Badge"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    if (!user.isVerified) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Button(
                                            onClick = onEditProfileClick,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = VerifiedBlue,
                                                contentColor = Color.White
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier.testTag("profile_complete_setup_button")
                                        ) {
                                            Text("Complete", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                if (!user.isVerified) {
                                    LinearProgressIndicator(
                                        progress = { completion.percent / 100f },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = VerifiedBlue,
                                        trackColor = SlateBorder
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Prominent Easy Download App (APK) Button
                        Button(
                            onClick = { runCatching { uriHandler.openUri(VIBNESS_APK_DOWNLOAD_URL) } },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AuroraCyan,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_download_apk_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = "Download Vibness App (APK)",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Download Vibness App (APK)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            TabRow(
                selectedTabIndex = selectedProfileTab,
                containerColor = SlateSurface,
                contentColor = AuroraCyan,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedProfileTab]),
                        color = AuroraCyan
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_tabs")
            ) {
                tabs.forEachIndexed { index, title ->
                    val count = when (index) {
                        0 -> userPosts.size
                        1 -> userReels.size
                        else -> userLongVideos.size
                    }
                    Tab(
                        selected = selectedProfileTab == index,
                        onClick = { selectedProfileTab = index },
                        text = {
                            Text(
                                text = "$title ($count)",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selectedProfileTab == index) TextPrimary else TextMuted
                            )
                        },
                        modifier = Modifier.testTag("profile_tab_${title.lowercase().replace(" ", "_")}")
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (displayedItems.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.VideoLibrary,
                        contentDescription = null,
                        tint = AuroraCyan,
                        modifier = Modifier.size(38.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No ${tabs[selectedProfileTab]} yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Create content from the Home tab to see it here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(displayedItems, key = { it.id }) { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (selectedProfileTab) {
                        0 -> VibnessFeedCard(
                            post = item,
                            currentUserId = user.id,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp),
                            onLikeClick = { onToggleLike(item.id) },
                            onCommentClick = { onOpenComments(item.id) },
                            onShareClick = { onSharePost(item.id) },
                            onEditClick = { onEditPost(item.id) },
                            onCopyLinkClick = {
                                val link = "https://sazidofficial15-eng.github.io/VIBNESS/#post-${item.id}"
                                clipboardManager.setText(AnnotatedString(link))
                                onCopyUsername("post link")
                            },
                            onDeleteClick = { onDeletePost(item.id) },
                            onPromoteClick = { onPromotePost(item) },
                            onOpenInsights = onOpenAnalytics,
                            onMediaClick = {}
                        )
                        1 -> ProfileCompactReelCard(
                            post = item,
                            onClick = onOpenReelTab,
                            onPromoteClick = { onPromotePost(item) }
                        )
                        else -> LongVideoCard(
                            video = item,
                            currentUserId = user.id,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp),
                            onClick = { onOpenVideoPlayer(item.id) },
                            onToggleLike = { onToggleLike(item.id) },
                            onDelete = { onDeletePost(item.id) },
                            onPromote = { onPromotePost(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun ProfileCompactReelCard(
    post: VibnessPost,
    onClick: () -> Unit,
    onPromoteClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 82.dp, height = 104.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0E1B33)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.72f)
                ) {
                    Text(
                        text = post.durationText.ifBlank { "0:30" },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (post.isPromoted && post.promotionInfo != null) {
                    PromotedBadge(promotionInfo = post.promotionInfo)
                }
                Text(
                    text = post.title.ifBlank { "Vibness Reel" },
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                if (post.caption.isNotBlank()) {
                    Text(
                        text = post.caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 2
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${formatCompactCount(post.viewsCount)} views • ${formatCompactCount(post.likesCount)} likes • ${post.comments.size} cmts",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        text = if (post.isPromoted) "Promoted" else "Promote Post",
                        style = MaterialTheme.typography.labelLarge,
                        color = OceanCobalt,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, OceanCobalt.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            .clickable(onClick = onPromoteClick)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
