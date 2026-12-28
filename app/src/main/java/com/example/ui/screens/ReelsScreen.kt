package com.example.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.widget.VideoView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.VibnessPost
import com.example.model.formatCompactCount
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.PromotedBadge
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IceBlueTint
import com.example.ui.theme.MintTeal
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OceanCobalt
import com.example.ui.theme.RoseError
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay

@Composable
fun ReelsScreen(
    reels: List<VibnessPost>,
    currentUserId: String,
    onCreateReelClick: () -> Unit,
    onWatchReel: (String) -> Unit,
    onTapTag: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onOpenComments: (String) -> Unit,
    onSharePost: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onPromotePost: (VibnessPost) -> Unit
) {
    if (reels.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            EmptyFeedPlaceholder(
                title = "No reels yet",
                subtitle = "Upload a short vertical video with #hashtags to start the Vibness Reels feed.",
                buttonLabel = "Create Reel",
                onActionClick = onCreateReelClick
            )
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { reels.size })
    var isMuted by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState.currentPage, reels.size) {
        reels.getOrNull(pagerState.currentPage)?.let { active ->
            onWatchReel(active.id)
        }
    }

    VerticalPager(
        state = pagerState,
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("reels_vertical_pager")
    ) { page ->
        val reel = reels[page]
        ReelPageItem(
            reel = reel,
            currentUserId = currentUserId,
            isActivePage = pagerState.currentPage == page,
            isMuted = isMuted,
            onToggleMute = { isMuted = !isMuted },
            onTapTag = onTapTag,
            onToggleLike = { onToggleLike(reel.id) },
            onOpenComments = { onOpenComments(reel.id) },
            onShare = { onSharePost(reel.id) },
            onDelete = { onDeletePost(reel.id) },
            onPromote = { onPromotePost(reel) }
        )
    }
}

@Composable
private fun ReelPageItem(
    reel: VibnessPost,
    currentUserId: String,
    isActivePage: Boolean,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onTapTag: (String) -> Unit,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onPromote: () -> Unit
) {
    var isPlaying by remember(reel.id) { mutableStateOf(true) }
    var progress by remember(reel.id) { mutableFloatStateOf(0.12f) }
    var videoError by remember(reel.id) { mutableStateOf(false) }
    var mediaPlayerRef by remember(reel.id) { mutableStateOf<MediaPlayer?>(null) }

    LaunchedEffect(isMuted, isActivePage, mediaPlayerRef) {
        val vol = if (isMuted || !isActivePage) 0f else 1f
        runCatching { mediaPlayerRef?.setVolume(vol, vol) }
    }

    DisposableEffect(reel.id) {
        onDispose { mediaPlayerRef = null }
    }

    val isLiked = reel.isLikedBy(currentUserId)
    val isOwner = reel.creator.id == currentUserId

    LaunchedEffect(isActivePage, isPlaying) {
        if (isActivePage && isPlaying) {
            while (true) {
                delay(80L)
                progress = if (progress >= 1f) 0f else progress + 0.004f
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "reel_eq")
    val eqHeight1 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq1"
    )
    val eqHeight2 by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq2"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0E1B33), Color(0xFF0A101D))
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { isPlaying = !isPlaying }
            .testTag("reel_canvas_${reel.id}")
    ) {
        if (reel.mediaUriString != null && !videoError) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                    .build()
                            )
                        }
                        setVideoURI(Uri.parse(reel.mediaUriString))
                        setOnPreparedListener { mp ->
                            mediaPlayerRef = mp
                            mp.isLooping = true
                            val vol = if (isMuted || !isActivePage) 0f else 1f
                            runCatching { mp.setVolume(vol, vol) }
                            if (isPlaying && isActivePage) start()
                        }
                        setOnErrorListener { _, _, _ ->
                            videoError = true
                            true
                        }
                    }
                },
                update = { view ->
                    val vol = if (isMuted || !isActivePage) 0f else 1f
                    runCatching { mediaPlayerRef?.setVolume(vol, vol) }
                    if (isPlaying && isActivePage) {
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
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.48f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.45f),
                            Color.Black.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.62f),
                border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Reels",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    if (reel.durationText.isNotBlank()) {
                        Text(
                            text = "• ${reel.durationText}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OceanCobalt
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Black.copy(alpha = 0.62f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onToggleMute)
                        .testTag("reel_mute_toggle_${reel.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            contentDescription = if (isMuted) "Unmute reel sound" else "Mute reel sound",
                            tint = if (isMuted) Color(0xFFFCA5A5) else AuroraCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isMuted) "Muted" else "Sound",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Black.copy(alpha = 0.62f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { isPlaying = !isPlaying }
                        .testTag("reel_play_toggle_${reel.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause reel" else "Play reel",
                            tint = AuroraCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isPlaying) "Playing" else "Paused",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = !isPlaying,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.68f))
                    .border(2.dp, AuroraCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Resume reel",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 14.dp, bottom = 22.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (reel.isPromoted && reel.promotionInfo != null) {
                    PromotedBadge(promotionInfo = reel.promotionInfo)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CreatorAvatar(
                        fullName = reel.creator.fullName,
                        avatarUriString = reel.creator.avatarUriString,
                        size = 40.dp
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = reel.creator.fullName,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            if (reel.creator.isVerified) {
                                VerifiedBadge(size = 15.dp)
                            }
                        }
                        Text(
                            text = reel.creator.username,
                            style = MaterialTheme.typography.labelSmall,
                            color = OceanCobalt
                        )
                    }
                }

                if (reel.title.isNotBlank()) {
                    Text(
                        text = reel.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                if (reel.caption.isNotBlank()) {
                    Text(
                        text = reel.caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.94f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (reel.hashtags.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        reel.hashtags.take(3).forEach { tag ->
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = OceanCobalt,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { onTapTag(tag) }
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SlateElevated.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = MintTeal,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${reel.creator.fullName} • Original Audio",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isPlaying) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.Bottom,
                                modifier = Modifier.height(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .fillMaxHeight(eqHeight1)
                                        .background(CoralAccent, RoundedCornerShape(2.dp))
                                )
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .fillMaxHeight(eqHeight2)
                                        .background(OceanCobalt, RoundedCornerShape(2.dp))
                                )
                            }
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ReelActionIcon(
                    icon = Icons.Filled.Visibility,
                    label = "${formatCompactCount(reel.viewsCount)}",
                    tint = OceanCobalt,
                    testTag = "reel_views_${reel.id}",
                    onClick = {}
                )
                ReelActionIcon(
                    icon = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    label = formatCompactCount(reel.likesCount),
                    tint = if (isLiked) CoralAccent else Color.White,
                    testTag = "reel_like_${reel.id}",
                    onClick = onToggleLike
                )
                ReelActionIcon(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    label = "${reel.comments.size}",
                    tint = Color.White,
                    testTag = "reel_comment_${reel.id}",
                    onClick = onOpenComments
                )
                ReelActionIcon(
                    icon = Icons.Outlined.Share,
                    label = formatCompactCount(reel.sharesCount),
                    tint = Color.White,
                    testTag = "reel_share_${reel.id}",
                    onClick = onShare
                )
                ReelActionIcon(
                    icon = Icons.Filled.Bolt,
                    label = if (reel.isPromoted) "Promoted" else "Promote",
                    tint = if (reel.isPromoted) EmeraldSuccess else OceanCobalt,
                    containerColor = if (reel.isPromoted) EmeraldSuccess.copy(alpha = 0.22f) else AuroraCyan.copy(alpha = 0.35f),
                    testTag = "reel_promote_${reel.id}",
                    onClick = onPromote
                )
                if (isOwner) {
                    ReelActionIcon(
                        icon = Icons.Filled.DeleteOutline,
                        label = "Delete",
                        tint = RoseError,
                        testTag = "reel_delete_${reel.id}",
                        onClick = onDelete
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .align(Alignment.BottomCenter),
            color = AuroraCyan,
            trackColor = Color.White.copy(alpha = 0.18f)
        )
    }
}

@Composable
private fun ReelActionIcon(
    icon: ImageVector,
    label: String,
    tint: Color,
    containerColor: Color = Color.Black.copy(alpha = 0.56f),
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(containerColor)
                .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}
