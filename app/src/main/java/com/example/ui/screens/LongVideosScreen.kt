package com.example.ui.screens

import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.RankedPost
import com.example.model.VibnessPost
import com.example.model.formatCompactCount
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.PromotedBadge
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.CoralAccent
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
import kotlinx.coroutines.delay

@Composable
fun LongVideosScreen(
    videos: List<VibnessPost>,
    currentUserId: String,
    onCreateVideoClick: () -> Unit,
    onOpenVideoPlayer: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onPromotePost: (VibnessPost) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = "Long Videos",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Ranked by your watch history, keywords & engagement",
                style = MaterialTheme.typography.bodyMedium,
                color = OceanCobalt
            )
        }

        if (videos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyFeedPlaceholder(
                    title = "No long videos yet",
                    subtitle = "Upload a video with keywords & #hashtags to populate personalized recommendations.",
                    buttonLabel = "Upload Long Video",
                    onActionClick = onCreateVideoClick
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(videos, key = { it.id }) { video ->
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LongVideoCard(
                            video = video,
                            currentUserId = currentUserId,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp),
                            onClick = { onOpenVideoPlayer(video.id) },
                            onToggleLike = { onToggleLike(video.id) },
                            onDelete = { onDeletePost(video.id) },
                            onPromote = { onPromotePost(video) }
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
fun LongVideoCard(
    video: VibnessPost,
    currentUserId: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onToggleLike: () -> Unit,
    onDelete: () -> Unit,
    onPromote: () -> Unit
) {
    val isLiked = video.isLikedBy(currentUserId)
    val isOwner = video.creator.id == currentUserId

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("long_video_card_${video.id}"),
        shape = RoundedCornerShape(22.dp),
        color = SlateCard,
        border = BorderStroke(
            width = if (video.isPromoted) 1.3.dp else 1.dp,
            color = if (video.isPromoted) OceanCobalt.copy(alpha = 0.65f) else SlateBorder
        )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(SlateElevated, SlateSurface)
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.68f))
                        .border(1.5.dp, AuroraCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Play video",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Text(
                        text = video.durationText.ifBlank { "08:45" },
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                if (video.isPromoted && video.promotionInfo != null) {
                    PromotedBadge(
                        promotionInfo = video.promotionInfo,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = video.title.ifBlank { video.caption },
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (video.hashtags.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        video.hashtags.take(4).forEach { tag ->
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = OceanCobalt,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CreatorAvatar(
                        fullName = video.creator.fullName,
                        avatarUriString = video.creator.avatarUriString,
                        size = 38.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = video.creator.fullName,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            if (video.creator.isVerified) {
                                VerifiedBadge(size = 14.dp)
                            }
                        }
                        Text(
                            text = "${video.creator.username} • ${formatCompactCount(video.viewsCount)} views • ${video.comments.size} comments • ${video.createdAt}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onToggleLike)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like video",
                            tint = if (isLiked) CoralAccent else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = formatCompactCount(video.likesCount),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isLiked) CoralAccent else TextSecondary
                        )
                    }

                    if (isOwner) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete video",
                                tint = RoseError.copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onPromote,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        border = BorderStroke(
                            1.dp,
                            if (video.isPromoted) EmeraldSuccess.copy(alpha = 0.7f) else OceanCobalt.copy(alpha = 0.75f)
                        ),
                        modifier = Modifier.testTag("video_promote_${video.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = if (video.isPromoted) EmeraldSuccess else OceanCobalt,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (video.isPromoted) "Promoted" else "Promote",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (video.isPromoted) EmeraldSuccess else OceanCobalt,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VideoPlayerModal(
    video: VibnessPost,
    recommendedNext: List<RankedPost>,
    currentUserId: String,
    onDismiss: () -> Unit,
    onSelectRecommended: (String) -> Unit,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onPromote: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    var isPlaying by remember(video.id) { mutableStateOf(true) }
    var playbackFraction by remember(video.id) { mutableFloatStateOf(0.05f) }
    var videoError by remember(video.id) { mutableStateOf(false) }
    val isLiked = video.isLikedBy(currentUserId)

    LaunchedEffect(isPlaying, video.id) {
        if (isPlaying) {
            while (true) {
                delay(120L)
                playbackFraction = if (playbackFraction >= 1f) 0f else playbackFraction + 0.003f
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid)
                .testTag("video_player_modal"),
            color = ObsidianVoid
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Vibness Player",
                        style = MaterialTheme.typography.titleMedium,
                        color = OceanCobalt,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_video_player_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close player", tint = TextPrimary)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(Color.Black)
                        .clickable { isPlaying = !isPlaying }
                ) {
                    if (video.mediaUriString != null && !videoError) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(Uri.parse(video.mediaUriString))
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = true
                                        if (isPlaying) start()
                                    }
                                    setOnErrorListener { _, _, _ ->
                                        videoError = true
                                        true
                                    }
                                }
                            },
                            update = { view ->
                                if (isPlaying) {
                                    if (!view.isPlaying) view.start()
                                } else {
                                    if (view.isPlaying) view.pause()
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.72f))
                            .border(2.dp, AuroraCyan, CircleShape)
                            .clickable { isPlaying = !isPlaying }
                            .testTag("video_modal_play_pause"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.76f)
                    ) {
                        Text(
                            text = video.durationText.ifBlank { "08:45" },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateSurface)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Slider(
                        value = playbackFraction,
                        onValueChange = { playbackFraction = it },
                        colors = SliderDefaults.colors(
                            thumbColor = AuroraCyan,
                            activeTrackColor = AuroraCyan,
                            inactiveTrackColor = SlateBorder
                        )
                    )
                }

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (video.isPromoted && video.promotionInfo != null) {
                        PromotedBadge(promotionInfo = video.promotionInfo)
                    }

                    Text(
                        text = video.title.ifBlank { "Vibness Video" },
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CreatorAvatar(
                            fullName = video.creator.fullName,
                            avatarUriString = video.creator.avatarUriString,
                            size = 44.dp
                        )
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = video.creator.fullName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                if (video.creator.isVerified) {
                                    VerifiedBadge(size = 16.dp)
                                }
                            }
                            Text(
                                text = "${video.creator.username} • ${video.viewsCount} views • ${video.createdAt}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }

                    if (video.caption.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SlateCard,
                            border = BorderStroke(1.dp, SlateBorder)
                        ) {
                            Text(
                                text = video.caption,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onToggleLike,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (isLiked) CoralAccent else TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(formatCompactCount(video.likesCount), color = TextPrimary)
                        }

                        OutlinedButton(
                            onClick = onOpenComments,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = "Comments",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${video.comments.size}", color = TextPrimary)
                        }

                        OutlinedButton(
                            onClick = onShare,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share", color = TextPrimary)
                        }
                    }

                    Button(
                        onClick = onPromote,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AuroraCyan,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("video_player_promote_button")
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = OceanCobalt)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (video.isPromoted) "Promoted • View / Re-boost" else "Promote Video",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (recommendedNext.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Recommended Next",
                            style = MaterialTheme.typography.titleMedium,
                            color = OceanCobalt,
                            fontWeight = FontWeight.Bold
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            recommendedNext.take(4).forEach { rec ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onSelectRecommended(rec.post.id) }
                                        .testTag("recommended_next_${rec.post.id}"),
                                    shape = RoundedCornerShape(16.dp),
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
                                                .size(width = 88.dp, height = 56.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(SlateElevated),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Filled.PlayArrow,
                                                contentDescription = null,
                                                tint = AuroraCyan
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = rec.post.title.ifBlank { rec.post.caption },
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                                    contentDescription = null,
                                                    tint = OceanCobalt,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = rec.reasonLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OceanCobalt
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
