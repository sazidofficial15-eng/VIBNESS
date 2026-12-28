package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ContentType
import com.example.model.CreatorAnalyticsSummary
import com.example.model.StoryItem
import com.example.model.UserAccount
import com.example.model.VibnessPost
import com.example.model.formatCompactCount
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IceBlueTint
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OceanCobalt
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedBlue

@Composable
fun AnalyticsDashboardScreen(
    user: UserAccount,
    summary: CreatorAnalyticsSummary,
    ownPosts: List<VibnessPost>,
    ownStories: List<StoryItem>,
    onPromotePost: (VibnessPost) -> Unit,
    onOpenVerification: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("analytics_dashboard_screen"),
        color = ObsidianVoid
    ) {
        AnalyticsDashboardContent(
            user = user,
            summary = summary,
            ownPosts = ownPosts,
            ownStories = ownStories,
            onPromotePost = onPromotePost,
            onOpenVerification = onOpenVerification,
            showCloseButton = false,
            onDismiss = {}
        )
    }
}

@Composable
fun AnalyticsDashboardModal(
    user: UserAccount,
    summary: CreatorAnalyticsSummary,
    ownPosts: List<VibnessPost>,
    ownStories: List<StoryItem>,
    onPromotePost: (VibnessPost) -> Unit,
    onOpenVerification: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("analytics_dashboard_modal"),
            color = ObsidianVoid
        ) {
            AnalyticsDashboardContent(
                user = user,
                summary = summary,
                ownPosts = ownPosts,
                ownStories = ownStories,
                onPromotePost = onPromotePost,
                onOpenVerification = onOpenVerification,
                showCloseButton = true,
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
private fun AnalyticsDashboardContent(
    user: UserAccount,
    summary: CreatorAnalyticsSummary,
    ownPosts: List<VibnessPost>,
    ownStories: List<StoryItem>,
    onPromotePost: (VibnessPost) -> Unit,
    onOpenVerification: () -> Unit,
    showCloseButton: Boolean,
    onDismiss: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Photo", "Text", "Reel", "Long Video", "Stories")

    val filteredPosts = remember(ownPosts, selectedFilter) {
        when (selectedFilter) {
            "All" -> ownPosts
            "Photo" -> ownPosts.filter { it.type == ContentType.PHOTO }
            "Text" -> ownPosts.filter { it.type == ContentType.TEXT }
            "Reel" -> ownPosts.filter { it.type == ContentType.REEL }
            "Long Video" -> ownPosts.filter { it.type == ContentType.LONG_VIDEO }
            else -> emptyList()
        }
    }

    val maxBreakdownViews = remember(summary.breakdown) {
        summary.breakdown.maxOfOrNull { it.views }?.coerceAtLeast(1) ?: 1
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateSurface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AuroraCyan.copy(alpha = 0.2f)),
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
                        text = "Analytics Dashboard",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Insights & Reach for ${user.username}",
                        style = MaterialTheme.typography.labelSmall,
                        color = OceanCobalt
                    )
                }
            }

            if (showCloseButton) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_analytics_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close dashboard",
                        tint = TextPrimary
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
                    // Verified Badge Status Upsell if unpaid
                    if (!user.isVerified) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SlateCard,
                                border = BorderStroke(1.dp, VerifiedBlue.copy(alpha = 0.55f))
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
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = null,
                                            tint = VerifiedBlue,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Auto Blue Verified Badge",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Complete 100% of your profile setup to unlock automatically",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            onDismiss()
                                            onOpenVerification()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = VerifiedBlue,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.testTag("dashboard_verify_cta")
                                    ) {
                                        Text("Complete", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // 2x3 KPI Overview Grid
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Overview",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                if (user.autoEngagementEnabled) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = IceBlueTint
                                    ) {
                                        Text(
                                            text = "Includes Demo Auto-Growth",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OceanCobalt,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                KpiCard(
                                    label = "Post Views",
                                    value = formatCompactCount(summary.totalViews),
                                    icon = Icons.Filled.Visibility,
                                    accent = AuroraCyan,
                                    modifier = Modifier.weight(1f)
                                )
                                KpiCard(
                                    label = "Story Views",
                                    value = formatCompactCount(summary.totalStoryViews),
                                    icon = Icons.Filled.TrendingUp,
                                    accent = OceanCobalt,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                KpiCard(
                                    label = "Total Likes",
                                    value = formatCompactCount(summary.totalLikes),
                                    icon = Icons.Filled.Favorite,
                                    accent = CoralAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                KpiCard(
                                    label = "Comments",
                                    value = formatCompactCount(summary.totalComments),
                                    icon = Icons.Outlined.ChatBubbleOutline,
                                    accent = VerifiedBlue,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                KpiCard(
                                    label = "Shares",
                                    value = formatCompactCount(summary.totalShares),
                                    icon = Icons.Filled.Share,
                                    accent = EmeraldSuccess,
                                    modifier = Modifier.weight(1f)
                                )
                                KpiCard(
                                    label = "Promoted",
                                    value = "${summary.promotedPostsCount}",
                                    icon = Icons.Filled.Bolt,
                                    accent = OceanCobalt,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Engagement Rate & Reach Card
                    item {
                        val engagementFraction = (summary.engagementRatePercent / 100.0)
                            .coerceIn(0.0, 1.0)
                            .toFloat()
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = SlateCard,
                            border = BorderStroke(1.dp, SlateBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Engagement Rate",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = String.format("%.1f%%", summary.engagementRatePercent),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = EmeraldSuccess,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { engagementFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = EmeraldSuccess,
                                    trackColor = SlateElevated
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Est. Total Reach: ${formatCompactCount(summary.estimatedTotalReach)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "Promo Spend: ৳${summary.totalPromoSpendBdt}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OceanCobalt
                                    )
                                }
                            }
                        }
                    }

                    // Breakdown Bar Chart by Content Type
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = SlateCard,
                            border = BorderStroke(1.dp, SlateBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Reach by Content Type",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                summary.breakdown.forEach { row ->
                                    val ratio = (row.views.toFloat() / maxBreakdownViews.toFloat()).coerceIn(0f, 1f)
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${row.label} (${row.count})",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = "${formatCompactCount(row.views)} views",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OceanCobalt,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(SlateElevated)
                                        ) {
                                            if (ratio > 0f) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(ratio.coerceAtLeast(0.04f))
                                                        .fillMaxHeight()
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .background(
                                                            Brush.horizontalGradient(
                                                                colors = listOf(AuroraCyan, OceanCobalt)
                                                            )
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Filter Chips
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Content Performance",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                filters.forEach { filter ->
                                    FilterChip(
                                        selected = selectedFilter == filter,
                                        onClick = { selectedFilter = filter },
                                        label = { Text(filter) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AuroraCyan,
                                            selectedLabelColor = Color.White,
                                            containerColor = SlateSurface,
                                            labelColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag("analytics_filter_${filter.lowercase().replace(" ", "_")}")
                                    )
                                }
                            }
                        }
                    }

                    if (selectedFilter == "Stories") {
                        if (ownStories.isEmpty()) {
                            item {
                                AnalyticsEmptyCard("No active stories yet. Publish a story to track live viewers!")
                            }
                        } else {
                            items(ownStories, key = { it.id }) { story ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SlateCard,
                                    border = BorderStroke(1.dp, SlateBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = story.caption.ifBlank { "Photo/Video Story" },
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextPrimary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Active • ${story.createdAt}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = OceanCobalt.copy(alpha = 0.16f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Visibility,
                                                    contentDescription = null,
                                                    tint = OceanCobalt,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "${formatCompactCount(story.viewsCount)} views",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OceanCobalt,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        if (filteredPosts.isEmpty()) {
                            item {
                                AnalyticsEmptyCard("No posts in this category yet. Publish content to see live views, likes, and comments!")
                            }
                        } else {
                            items(filteredPosts, key = { it.id }) { post ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = SlateCard,
                                    border = BorderStroke(
                                        1.dp,
                                        if (post.isPromoted) EmeraldSuccess.copy(alpha = 0.5f) else SlateBorder
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = post.title.ifBlank { post.caption }.ifBlank { post.type.label },
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${post.type.label} • ${post.createdAt}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextMuted
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            OutlinedButton(
                                                onClick = { onPromotePost(post) },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (post.isPromoted) EmeraldSuccess else OceanCobalt
                                                )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Bolt,
                                                    contentDescription = null,
                                                    tint = if (post.isPromoted) EmeraldSuccess else OceanCobalt,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = if (post.isPromoted) "Promoted" else "Boost",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (post.isPromoted) EmeraldSuccess else OceanCobalt,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(SlateElevated)
                                                .padding(horizontal = 12.dp, vertical = 9.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            MiniMetric("Views", formatCompactCount(post.viewsCount), OceanCobalt)
                                            MiniMetric("Likes", formatCompactCount(post.likesCount), CoralAccent)
                                            MiniMetric("Comments", "${post.comments.size}", VerifiedBlue)
                                            MiniMetric("Shares", formatCompactCount(post.sharesCount), EmeraldSuccess)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(18.dp)) }
                }
            }
        }

@Composable
private fun KpiCard(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column {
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
}

@Composable
private fun MiniMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
    }
}

@Composable
private fun AnalyticsEmptyCard(message: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        )
    }
}
