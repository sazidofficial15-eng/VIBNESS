package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ContentType
import com.example.model.FeedSortMode
import com.example.model.PostAudience
import com.example.model.RankedPost
import com.example.model.StoryItem
import com.example.model.UserAccount
import com.example.model.VIBNESS_APK_DOWNLOAD_URL
import com.example.model.VibnessPost
import com.example.model.formatCompactCount
import com.example.model.formatRelativeTime
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.PostMediaBlock
import com.example.ui.components.PromotedBadge
import com.example.ui.components.StoriesRow
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.VibnessLogoMark
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IceBlueTint
import com.example.ui.theme.MintTeal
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

@Composable
fun HomeFeedScreen(
    currentUser: UserAccount,
    rankedPosts: List<RankedPost>,
    stories: List<StoryItem>,
    matchingUsers: List<UserAccount>,
    selectedFilter: ContentType?,
    sortMode: FeedSortMode,
    searchQuery: String,
    unreadNotificationsCount: Int,
    onSearchQueryChange: (String) -> Unit,
    onTapTag: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenCreateStory: () -> Unit,
    onOpenStoryViewer: (Int) -> Unit,
    onSelectSortMode: (FeedSortMode) -> Unit,
    onSelectFilter: (ContentType?) -> Unit,
    onCreatePostClick: () -> Unit,
    onMessageUserClick: (String) -> Unit,
    onCopyUsername: (String) -> Unit = {},
    onToggleLike: (String) -> Unit,
    onOpenComments: (String) -> Unit,
    onSharePost: (String) -> Unit,
    onEditPost: (String) -> Unit = {},
    onToggleFollow: (targetUserId: String, targetName: String) -> Unit = { _, _ -> },
    onDeletePost: (String) -> Unit,
    onPromotePost: (VibnessPost) -> Unit,
    onOpenReelTab: (String) -> Unit,
    onOpenVideoPlayer: (String) -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val clipboardManager = LocalClipboardManager.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        // Top Header with Brand + Download APK + Analytics + Bell + Create
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateSurface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                VibnessLogoMark(size = 36.dp)
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = "Vibness",
                        style = MaterialTheme.typography.titleMedium,
                        color = AuroraCyan,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Text(
                        text = currentUser.username,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = { runCatching { uriHandler.openUri(VIBNESS_APK_DOWNLOAD_URL) } },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(IceBlueTint)
                        .testTag("home_download_apk_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = "Download Vibness App (APK)",
                        tint = AuroraCyan
                    )
                }

                IconButton(
                    onClick = onOpenAnalytics,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SlateElevated)
                        .border(1.dp, SlateBorder, CircleShape)
                        .testTag("home_analytics_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.BarChart,
                        contentDescription = "Creator Analytics Dashboard",
                        tint = OceanCobalt
                    )
                }

                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SlateCard)
                        .border(1.dp, SlateBorder, CircleShape)
                        .testTag("notifications_bell_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotificationsCount > 0) {
                                Badge(
                                    containerColor = AuroraCyan,
                                    contentColor = Color.White,
                                    modifier = Modifier.testTag("notifications_unread_badge")
                                ) {
                                    Text(
                                        text = if (unreadNotificationsCount > 9) "9+" else "$unreadNotificationsCount",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Notifications",
                            tint = if (unreadNotificationsCount > 0) OceanCobalt else TextPrimary
                        )
                    }
                }

                Button(
                    onClick = onCreatePostClick,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AuroraCyan,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("home_create_post_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Create post",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Create",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Top Live Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(
                    text = "Search posts, videos, keywords, #hashtags, users...",
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, tint = AuroraCyan)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AuroraCyan,
                unfocusedBorderColor = SlateBorder,
                focusedContainerColor = SlateCard,
                unfocusedContainerColor = SlateCard,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp)
                .testTag("top_search_bar")
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (searchQuery.isNotBlank() && matchingUsers.isNotEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_users_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = SlateCard,
                        border = BorderStroke(1.dp, OceanCobalt.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Creators Matching \"$searchQuery\"",
                                style = MaterialTheme.typography.labelLarge,
                                color = OceanCobalt,
                                fontWeight = FontWeight.Bold
                            )
                            matchingUsers.take(4).forEach { matched ->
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
                                        CreatorAvatar(
                                            fullName = matched.fullName,
                                            avatarUriString = matched.avatarUriString,
                                            size = 36.dp
                                        )
                                        Column {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = matched.fullName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = TextPrimary
                                                )
                                                if (matched.isVerified) VerifiedBadge(size = 14.dp)
                                            }
                                            Text(
                                                text = matched.username,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                clipboardManager.setText(AnnotatedString(matched.username))
                                                onCopyUsername(matched.username)
                                            },
                                            modifier = Modifier.testTag("copy_user_${matched.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ContentCopy,
                                                contentDescription = "Copy ${matched.username}",
                                                tint = OceanCobalt,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onMessageUserClick(matched.username) },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, AuroraCyan)
                                        ) {
                                            Text("Message", color = AuroraCyan, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    StoriesRow(
                        currentUser = currentUser,
                        stories = stories,
                        onAddStoryClick = onOpenCreateStory,
                        onStoryClick = onOpenStoryViewer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                    )
                }
            }

            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onCreatePostClick)
                            .testTag("quick_composer_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = SlateCard,
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CreatorAvatar(
                                fullName = currentUser.fullName,
                                avatarUriString = currentUser.avatarUriString,
                                size = 40.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Share a post, reel, or video with #hashtags...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Keywords • Hashtags • Ranked For You",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AuroraCyan
                                )
                            }
                        }
                    }
                }
            }

            // Recommendation Sort Mode Row ("For You", "Trending", "Latest") + Content Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FeedSortMode.entries.forEach { mode ->
                            FilterChip(
                                selected = sortMode == mode,
                                onClick = { onSelectSortMode(mode) },
                                leadingIcon = if (mode == FeedSortMode.TRENDING) {
                                    {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                label = { Text(mode.label, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AuroraCyan,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White,
                                    containerColor = SlateSurface,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("sort_${mode.name.lowercase()}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilter == null,
                            onClick = { onSelectFilter(null) },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OceanCobalt,
                                selectedLabelColor = Color.White,
                                containerColor = SlateSurface,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("filter_all")
                        )
                        ContentType.entries.forEach { type ->
                            FilterChip(
                                selected = selectedFilter == type,
                                onClick = { onSelectFilter(if (selectedFilter == type) null else type) },
                                label = { Text(type.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = OceanCobalt,
                                    selectedLabelColor = Color.White,
                                    containerColor = SlateSurface,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("filter_${type.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (rankedPosts.isEmpty()) {
                item {
                    EmptyFeedPlaceholder(
                        title = if (searchQuery.isBlank()) {
                            "No posts yet. Be the first to share your vibe!"
                        } else {
                            "No results for \"$searchQuery\""
                        },
                        subtitle = if (searchQuery.isBlank()) {
                            "Upload a text post, photo, short reel, or long video with keywords & #hashtags."
                        } else {
                            "Try another keyword, #hashtag, or creator handle."
                        },
                        buttonLabel = if (searchQuery.isBlank()) "Create First Post" else "Clear Search",
                        onActionClick = {
                            if (searchQuery.isBlank()) onCreatePostClick() else onSearchQueryChange("")
                        }
                    )
                }
            } else {
                items(rankedPosts, key = { it.post.id }) { ranked ->
                    val post = ranked.post
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        VibnessFeedCard(
                            post = post,
                            currentUserId = currentUser.id,
                            isFollowingCreator = currentUser.followingUserIds.contains(post.creator.id),
                            recommendationReason = ranked.reasonLabel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp),
                            onTapTag = onTapTag,
                            onLikeClick = { onToggleLike(post.id) },
                            onCommentClick = { onOpenComments(post.id) },
                            onShareClick = { onSharePost(post.id) },
                            onEditClick = { onEditPost(post.id) },
                            onToggleFollowClick = { onToggleFollow(post.creator.id, post.creator.fullName) },
                            onMessageCreatorClick = { onMessageUserClick(post.creator.username) },
                            onCopyLinkClick = {
                                val link = "https://sazidofficial15-eng.github.io/VIBNESS/#post-${post.id}"
                                clipboardManager.setText(AnnotatedString(link))
                                onCopyUsername("post link")
                            },
                            onDeleteClick = { onDeletePost(post.id) },
                            onPromoteClick = { onPromotePost(post) },
                            onOpenInsights = onOpenAnalytics,
                            onMediaClick = {
                                when (post.type) {
                                    ContentType.REEL -> onOpenReelTab(post.id)
                                    ContentType.LONG_VIDEO -> onOpenVideoPlayer(post.id)
                                    else -> {}
                                }
                            }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun EmptyFeedPlaceholder(
    title: String,
    subtitle: String,
    buttonLabel: String,
    onActionClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .testTag("empty_state_card"),
            shape = RoundedCornerShape(24.dp),
            color = SlateCard,
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(AuroraCyan.copy(alpha = 0.2f))
                        .border(1.dp, OceanCobalt.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = OceanCobalt,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AuroraCyan,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("empty_state_cta")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(buttonLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VibnessFeedCard(
    post: VibnessPost,
    currentUserId: String,
    modifier: Modifier = Modifier,
    isFollowingCreator: Boolean = false,
    recommendationReason: String? = null,
    onTapTag: (String) -> Unit = {},
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onEditClick: () -> Unit = {},
    onToggleFollowClick: () -> Unit = {},
    onMessageCreatorClick: () -> Unit = {},
    onCopyLinkClick: () -> Unit = {},
    onDeleteClick: () -> Unit,
    onPromoteClick: () -> Unit,
    onOpenInsights: (() -> Unit)? = null,
    onMediaClick: () -> Unit
) {
    val isLiked = post.isLikedBy(currentUserId)
    val isOwner = post.creator.id == currentUserId
    var menuExpanded by remember { mutableStateOf(false) }
    val relativeTime = remember(post.createdAtMillis, post.createdAt) {
        formatRelativeTime(post.createdAtMillis, post.createdAt)
    }

    Surface(
        modifier = modifier.testTag("feed_card_${post.id}"),
        shape = RoundedCornerShape(16.dp),
        color = SlateCard,
        shadowElevation = 1.dp,
        border = BorderStroke(
            width = if (post.isPromoted) 1.3.dp else 1.dp,
            color = if (post.isPromoted) OceanCobalt.copy(alpha = 0.65f) else SlateBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Optional Recommendation chip row (compact Facebook-style context line)
            if (!recommendationReason.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.testTag("rank_reason_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            tint = OceanCobalt,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = recommendationReason,
                            style = MaterialTheme.typography.labelSmall,
                            color = OceanCobalt,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (post.isPromoted) {
                        Text(
                            text = "Sponsored",
                            style = MaterialTheme.typography.labelSmall,
                            color = AuroraCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 1-5: Facebook-style Post Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CreatorAvatar(
                    fullName = post.creator.fullName,
                    avatarUriString = post.creator.avatarUriString,
                    size = 42.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = post.creator.fullName,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        // Strict rule: Blue Verified Badge ONLY for genuinely verified accounts
                        if (post.creator.isVerified) {
                            VerifiedBadge(size = 15.dp)
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = relativeTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Icon(
                            imageVector = if (post.audience == PostAudience.PUBLIC) {
                                Icons.Filled.Public
                            } else {
                                Icons.Filled.Group
                            },
                            contentDescription = post.audience.label,
                            tint = TextMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = post.audience.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }

                // Inline Follow / Following pill ONLY for other people's posts
                if (!isOwner) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isFollowingCreator) SlateElevated else IceBlueTint,
                        border = BorderStroke(
                            1.dp,
                            if (isFollowingCreator) SlateBorder else AuroraCyan.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onToggleFollowClick)
                            .testTag("follow_button_${post.id}")
                    ) {
                        Text(
                            text = if (isFollowingCreator) "Following" else "Follow",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isFollowingCreator) TextSecondary else AuroraCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Top-right 3-dot Menu (48.dp touch target)
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("post_menu_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreHoriz,
                            contentDescription = "Post options",
                            tint = TextSecondary
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        if (isOwner) {
                            DropdownMenuItem(
                                text = { Text("Edit Post") },
                                leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null, tint = AuroraCyan) },
                                onClick = {
                                    menuExpanded = false
                                    onEditClick()
                                },
                                modifier = Modifier.testTag("menu_edit_post_${post.id}")
                            )
                            DropdownMenuItem(
                                text = { Text("Delete Post", color = RoseError) },
                                leadingIcon = { Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = RoseError) },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteClick()
                                },
                                modifier = Modifier.testTag("delete_post_${post.id}")
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text(if (isFollowingCreator) "Unfollow" else "Follow") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isFollowingCreator) Icons.Filled.HowToReg else Icons.Filled.PersonAdd,
                                        contentDescription = null,
                                        tint = AuroraCyan
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onToggleFollowClick()
                                },
                                modifier = Modifier.testTag("menu_follow_${post.id}")
                            )
                            DropdownMenuItem(
                                text = { Text("Message ${post.creator.fullName.split(" ").firstOrNull() ?: "Creator"}") },
                                leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Chat, contentDescription = null, tint = OceanCobalt) },
                                onClick = {
                                    menuExpanded = false
                                    onMessageCreatorClick()
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(if (post.isPromoted) "Promoted (View Boost)" else "Promote / Boost Post") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = if (post.isPromoted) EmeraldSuccess else OceanCobalt
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onPromoteClick()
                            },
                            modifier = Modifier.testTag("promote_button_${post.id}")
                        )
                        DropdownMenuItem(
                            text = { Text("Copy Post Link") },
                            leadingIcon = { Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = TextSecondary) },
                            onClick = {
                                menuExpanded = false
                                onCopyLinkClick()
                            }
                        )
                        if (isOwner && onOpenInsights != null) {
                            DropdownMenuItem(
                                text = { Text("View Post Insights") },
                                leadingIcon = { Icon(Icons.Filled.BarChart, contentDescription = null, tint = AuroraCyan) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenInsights()
                                },
                                modifier = Modifier.testTag("post_insights_${post.id}")
                            )
                        }
                    }
                }
            }

            if (post.isPromoted && post.promotionInfo != null) {
                Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                    PromotedBadge(promotionInfo = post.promotionInfo)
                }
            }

            // 6: Post Text / Media Body
            if (post.title.isNotBlank()) {
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }

            if (post.type == ContentType.TEXT && post.mediaUriString == null) {
                if (post.caption.isNotBlank()) {
                    Text(
                        text = post.caption,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 2.dp)
                    )
                }
            } else {
                if (post.caption.isNotBlank()) {
                    Text(
                        text = post.caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
                Box(modifier = Modifier.padding(horizontal = 10.dp)) {
                    PostMediaBlock(
                        post = post,
                        height = if (post.type == ContentType.REEL) 300.dp else 240.dp,
                        onClick = onMediaClick
                    )
                }
            }

            if (post.hashtags.isNotEmpty() || post.keywords.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    post.hashtags.forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = IceBlueTint,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onTapTag(tag) }
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = AuroraCyan,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    post.keywords.forEach { kw ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SlateElevated,
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onTapTag(kw) }
                        ) {
                            Text(
                                text = kw,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Reaction / Stats Summary Row (Facebook-style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(AuroraCyan),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ThumbUp,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                    Text(
                        text = formatCompactCount(post.likesCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.testTag("like_count_${post.id}")
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${post.comments.size} ${if (post.comments.size == 1) "comment" else "comments"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.clickable(onClick = onCommentClick)
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    Text(
                        text = "${formatCompactCount(post.sharesCount)} ${if (post.sharesCount == 1) "share" else "shares"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.clickable(onClick = onShareClick)
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Visibility,
                            contentDescription = "Views",
                            tint = TextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = formatCompactCount(post.viewsCount),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp),
                thickness = 1.dp,
                color = SlateBorder
            )

            // 7: Equal-width Facebook-style Like / Comment / Share Action Bar (48.dp height)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onLikeClick)
                        .testTag("like_button_${post.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = if (isLiked) "Unlike" else "Like",
                        tint = if (isLiked) AuroraCyan else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Like",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isLiked) AuroraCyan else TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onCommentClick)
                        .testTag("comment_button_${post.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Comment",
                        tint = TextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Comment",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onShareClick)
                        .testTag("share_button_${post.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share",
                        tint = TextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Share",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
