package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import android.content.Intent
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.ContentType
import com.example.model.PostAudience
import com.example.model.PromotionInfo
import com.example.model.UserAccount
import com.example.model.VERIFIED_BADGE_FEE_BDT
import com.example.model.VerificationPaymentInfo
import com.example.model.VibnessPost
import com.example.model.computeProfileCompletion
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.CrimsonDeep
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
import kotlin.math.abs

@Composable
fun VibnessLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(
                Brush.linearGradient(
                    colors = listOf(SlateElevated, SlateCard)
                )
            )
            .border(1.2.dp, AuroraCyan.copy(alpha = 0.75f), RoundedCornerShape(size * 0.3f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.68f)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * 0.12f, h * 0.22f)
                cubicTo(w * 0.28f, h * 0.22f, w * 0.40f, h * 0.64f, w * 0.50f, h * 0.86f)
                cubicTo(w * 0.62f, h * 0.58f, w * 0.74f, h * 0.22f, w * 0.88f, h * 0.16f)
            }
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(AuroraCyan, OceanCobalt),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                style = Stroke(width = w * 0.16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
fun CreatorAvatar(
    fullName: String,
    avatarUriString: String?,
    size: Dp = 42.dp
) {
    val gradients = listOf(
        listOf(AuroraCyan, OceanCobalt),
        listOf(CrimsonDeep, AuroraCyan),
        listOf(OceanCobalt, Color(0xFFFF6B35)),
        listOf(Color(0xFFE11D48), OceanCobalt)
    )
    val palette = gradients[abs(fullName.hashCode()) % gradients.size]
    val initials = fullName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifBlank { "V" }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(palette))
            .border(1.5.dp, IceBlueTint.copy(alpha = 0.45f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (avatarUriString != null) {
            AsyncImage(
                model = Uri.parse(avatarUriString),
                contentDescription = fullName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.36f).sp
            )
        }
    }
}

@Composable
fun VerifiedBadge(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp
) {
    Icon(
        imageVector = Icons.Filled.Verified,
        contentDescription = "Verified badge",
        tint = VerifiedBlue,
        modifier = modifier.size(size)
    )
}

@Composable
fun PromotedBadge(
    promotionInfo: PromotionInfo,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = OceanCobalt.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, OceanCobalt.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = "Promoted",
                tint = OceanCobalt,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = promotionInfo.statusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = OceanCobalt,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PostMediaBlock(
    post: VibnessPost,
    modifier: Modifier = Modifier,
    height: Dp = 220.dp,
    onClick: (() -> Unit)? = null
) {
    val isVideoType = post.type == ContentType.REEL || post.type == ContentType.LONG_VIDEO
    if (post.mediaUriString == null && !isVideoType) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(SlateElevated, SlateSurface)
                )
            )
            .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        if (post.mediaUriString != null) {
            AsyncImage(
                model = Uri.parse(post.mediaUriString),
                contentDescription = post.title.ifBlank { post.caption },
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (isVideoType) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(48.dp))
                Text(
                    text = post.title.ifBlank { post.type.label },
                    style = MaterialTheme.typography.labelLarge,
                    color = OceanCobalt
                )
            }
        }

        if (isVideoType) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.62f))
                    .border(1.5.dp, AuroraCyan.copy(alpha = 0.9f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Play video",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        if (post.durationText.isNotBlank()) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.72f)
            ) {
                Text(
                    text = post.durationText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    post: VibnessPost,
    onDismiss: () -> Unit,
    onAddComment: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draftComment by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Comments (${post.comments.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close comments", tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (post.comments.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = AuroraCyan,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No comments yet",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "Be the first to comment on this post.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(post.comments, key = { it.id }) { comment ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SlateCard,
                            border = BorderStroke(1.dp, SlateBorder.copy(alpha = 0.6f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = comment.authorName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    if (comment.isVerified) {
                                        VerifiedBadge(size = 14.dp)
                                    }
                                    Text(
                                        text = comment.authorHandle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = comment.timestamp,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = comment.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = draftComment,
                    onValueChange = { draftComment = it },
                    placeholder = { Text("Add a comment...", color = TextMuted) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AuroraCyan,
                        unfocusedBorderColor = SlateBorder,
                        focusedContainerColor = SlateCard,
                        unfocusedContainerColor = SlateCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Button(
                    onClick = {
                        if (draftComment.isNotBlank()) {
                            onAddComment(draftComment)
                            draftComment = ""
                        }
                    },
                    enabled = draftComment.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan, contentColor = Color.White),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("send_comment_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Post comment")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostModal(
    initialType: ContentType = ContentType.TEXT,
    onDismiss: () -> Unit,
    onPublish: (
        type: ContentType,
        title: String,
        caption: String,
        keywordsRaw: String,
        hashtagsRaw: String,
        duration: String,
        mediaUriString: String?,
        audience: PostAudience
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedType by remember { mutableStateOf(initialType) }
    var selectedAudience by remember { mutableStateOf(PostAudience.PUBLIC) }
    var title by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var keywordsRaw by remember { mutableStateOf("") }
    var hashtagsRaw by remember { mutableStateOf("") }
    var duration by remember {
        mutableStateOf(
            when (initialType) {
                ContentType.REEL -> "0:30"
                ContentType.LONG_VIDEO -> "08:45"
                else -> ""
            }
        )
    }
    var pickedMediaUri by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedMediaUri = uri.toString()
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedMediaUri = uri.toString()
    }

    val suggestedTags = listOf("#gaming", "#comedy", "#facts", "#vlog", "#music", "#tech")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Create ${selectedType.label}",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ContentType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = {
                            selectedType = type
                            pickedMediaUri = null
                            duration = when (type) {
                                ContentType.REEL -> "0:30"
                                ContentType.LONG_VIDEO -> "08:45"
                                else -> ""
                            }
                        },
                        label = { Text(type.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AuroraCyan,
                            selectedLabelColor = Color.White,
                            containerColor = SlateCard,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("create_type_${type.name.lowercase()}")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Audience:",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                PostAudience.entries.forEach { aud ->
                    FilterChip(
                        selected = selectedAudience == aud,
                        onClick = { selectedAudience = aud },
                        leadingIcon = {
                            Icon(
                                imageVector = if (aud == PostAudience.PUBLIC) Icons.Filled.Public else Icons.Filled.Group,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(aud.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IceBlueTint,
                            selectedLabelColor = AuroraCyan,
                            selectedLeadingIconColor = AuroraCyan,
                            containerColor = SlateCard,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("create_audience_${aud.name.lowercase()}")
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = {
                    Text(
                        if (selectedType == ContentType.REEL || selectedType == ContentType.LONG_VIDEO) {
                            "${selectedType.label} Title"
                        } else {
                            "Title / Headline (Optional)"
                        }
                    )
                },
                placeholder = { Text("Catchy headline for discovery...", color = TextMuted) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_post_title_input"),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = SlateCard,
                    unfocusedContainerColor = SlateCard,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text(if (selectedType == ContentType.TEXT) "Your Vibe / Caption" else "Caption / Description") },
                placeholder = { Text("Share what's on your mind...", color = TextMuted) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_post_caption_input"),
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = SlateCard,
                    unfocusedContainerColor = SlateCard,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            OutlinedTextField(
                value = keywordsRaw,
                onValueChange = { keywordsRaw = it },
                label = { Text("Keywords (comma-separated topics)") },
                placeholder = { Text("e.g. gaming, valorant, dhaka vlog", color = TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OceanCobalt,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = SlateCard,
                    unfocusedContainerColor = SlateCard,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_post_keywords_input")
            )

            OutlinedTextField(
                value = hashtagsRaw,
                onValueChange = { hashtagsRaw = it },
                label = { Text("Hashtags (e.g. #gaming, #comedy, #facts)") },
                placeholder = { Text("#gaming #comedy #vlog", color = TextMuted) },
                leadingIcon = { Icon(Icons.Filled.Tag, contentDescription = null, tint = OceanCobalt) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OceanCobalt,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = SlateCard,
                    unfocusedContainerColor = SlateCard,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_post_hashtags_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                suggestedTags.forEach { tag ->
                    FilterChip(
                        selected = hashtagsRaw.contains(tag, ignoreCase = true),
                        onClick = {
                            hashtagsRaw = if (hashtagsRaw.contains(tag, ignoreCase = true)) {
                                hashtagsRaw.replace(tag, "", ignoreCase = true).trim()
                            } else {
                                if (hashtagsRaw.isBlank()) tag else "$hashtagsRaw $tag"
                            }
                        },
                        label = { Text(tag, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OceanCobalt.copy(alpha = 0.25f),
                            selectedLabelColor = OceanCobalt,
                            containerColor = SlateCard,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            if (selectedType != ContentType.TEXT) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (selectedType == ContentType.PHOTO) {
                        OutlinedButton(
                            onClick = {
                                imagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AuroraCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pick_photo_button")
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = AuroraCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (pickedMediaUri != null) "Change Photo" else "Upload Photo from Device",
                                color = AuroraCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                videoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AuroraCyan),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_video_button")
                        ) {
                            Icon(Icons.Filled.VideoFile, contentDescription = null, tint = AuroraCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload Video", color = AuroraCyan, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (pickedMediaUri != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SlateCard,
                        border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AsyncImage(
                                model = Uri.parse(pickedMediaUri),
                                contentDescription = "Selected media preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Media attached & ready",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EmeraldSuccess,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { pickedMediaUri = null }) {
                                Text("Remove", color = TextMuted)
                            }
                        }
                    }
                }
            }

            if (selectedType == ContentType.REEL || selectedType == ContentType.LONG_VIDEO) {
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duration (e.g. 0:30 or 08:45)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AuroraCyan,
                        unfocusedBorderColor = SlateBorder,
                        focusedContainerColor = SlateCard,
                        unfocusedContainerColor = SlateCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }

            val canPublish = caption.isNotBlank() || title.isNotBlank() || pickedMediaUri != null
            Button(
                onClick = {
                    onPublish(
                        selectedType,
                        title,
                        caption,
                        keywordsRaw,
                        hashtagsRaw,
                        duration,
                        pickedMediaUri,
                        selectedAudience
                    )
                },
                enabled = canPublish,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraCyan,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("publish_post_button")
            ) {
                Text(
                    text = "Publish ${selectedType.label}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileModal(
    user: UserAccount,
    onDismiss: () -> Unit,
    onSave: (
        fullName: String,
        username: String,
        email: String,
        dateOfBirth: String,
        gender: String,
        city: String,
        hometown: String,
        country: String,
        bio: String,
        avatarUriString: String?,
        coverBannerUriString: String?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fullName by remember { mutableStateOf(user.fullName) }
    var username by remember { mutableStateOf(user.username) }
    var email by remember { mutableStateOf(user.email) }
    var dateOfBirth by remember { mutableStateOf(user.dateOfBirth) }
    var gender by remember { mutableStateOf(user.gender.ifBlank { "Male" }) }
    var city by remember { mutableStateOf(user.city) }
    var hometown by remember { mutableStateOf(user.hometown) }
    var country by remember { mutableStateOf(user.country) }
    var bio by remember { mutableStateOf(user.bio) }
    var avatarUri by remember { mutableStateOf(user.avatarUriString) }
    var bannerUri by remember { mutableStateOf(user.coverBannerUriString) }

    val draftUser = user.copy(
        fullName = fullName,
        username = username,
        email = email,
        dateOfBirth = dateOfBirth,
        gender = gender,
        city = city,
        hometown = hometown,
        country = country,
        bio = bio,
        avatarUriString = avatarUri,
        coverBannerUriString = bannerUri
    )
    val completion = computeProfileCompletion(draftUser)

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) avatarUri = uri.toString()
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) bannerUri = uri.toString()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("edit_profile_modal"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Edit Profile",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Cover Banner", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(AuroraCyan.copy(alpha = 0.25f), IceBlueTint)
                            )
                        )
                        .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
                        .clickable {
                            bannerPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("edit_banner_picker"),
                    contentAlignment = Alignment.Center
                ) {
                    if (bannerUri != null) {
                        AsyncImage(
                            model = Uri.parse(bannerUri),
                            contentDescription = "Cover banner preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.58f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text("Upload Cover Banner", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CreatorAvatar(fullName = fullName.ifBlank { user.fullName }, avatarUriString = avatarUri, size = 64.dp)
                OutlinedButton(
                    onClick = {
                        avatarPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AuroraCyan),
                    modifier = Modifier.testTag("edit_avatar_picker")
                ) {
                    Text("Change Profile Photo", color = AuroraCyan, fontWeight = FontWeight.SemiBold)
                }
                if (avatarUri != null) {
                    TextButton(onClick = { avatarUri = null }) {
                        Text("Reset", color = TextMuted)
                    }
                }
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = SlateElevated,
                    unfocusedContainerColor = SlateElevated,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_fullname_input")
            )

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("@username") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = SlateElevated,
                    unfocusedContainerColor = SlateElevated,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_username_input")
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                placeholder = { Text("you@example.com", color = TextMuted) },
                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = AuroraCyan) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = SlateElevated,
                    unfocusedContainerColor = SlateElevated,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_email_input")
            )

            OutlinedTextField(
                value = dateOfBirth,
                onValueChange = { dateOfBirth = it },
                label = { Text("Date of Birth") },
                placeholder = { Text("DD/MM/YYYY", color = TextMuted) },
                leadingIcon = { Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = AuroraCyan) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = SlateElevated,
                    unfocusedContainerColor = SlateElevated,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_dob_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Gender",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Male", "Female", "Custom").forEach { option ->
                        FilterChip(
                            selected = gender == option,
                            onClick = { gender = option },
                            label = { Text(option, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AuroraCyan,
                                selectedLabelColor = Color.White,
                                containerColor = SlateElevated,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_gender_${option.lowercase()}")
                        )
                    }
                }
            }

            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("Current City (Private)") },
                placeholder = { Text("e.g. Dhaka", color = TextMuted) },
                leadingIcon = { Icon(Icons.Filled.LocationCity, contentDescription = null, tint = AuroraCyan) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = SlateElevated,
                    unfocusedContainerColor = SlateElevated,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_city_input")
            )

            OutlinedTextField(
                value = hometown,
                onValueChange = { hometown = it },
                label = { Text("Hometown (Private)") },
                placeholder = { Text("e.g. Chattogram", color = TextMuted) },
                leadingIcon = { Icon(Icons.Filled.Home, contentDescription = null, tint = AuroraCyan) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = SlateElevated,
                    unfocusedContainerColor = SlateElevated,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_hometown_input")
            )

            OutlinedTextField(
                value = country,
                onValueChange = { country = it },
                label = { Text("Country (Private)") },
                placeholder = { Text("e.g. Bangladesh", color = TextMuted) },
                leadingIcon = { Icon(Icons.Filled.Public, contentDescription = null, tint = AuroraCyan) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = SlateElevated,
                    unfocusedContainerColor = SlateElevated,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_country_input")
            )

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio") },
                placeholder = { Text("Tell Vibness about yourself...", color = TextMuted) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuroraCyan,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = SlateElevated,
                    unfocusedContainerColor = SlateElevated,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_bio_input")
            )

            // Live 100% Profile Completion -> Auto Blue Verified Badge Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (completion.isComplete) IceBlueTint else SlateElevated,
                border = BorderStroke(
                    1.2.dp,
                    if (completion.isComplete) VerifiedBlue else SlateBorder
                ),
                modifier = Modifier.testTag("edit_profile_completion_card")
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VerifiedBadge(size = 20.dp)
                            Column {
                                Text(
                                    text = if (completion.isComplete) {
                                        "Blue Verified Badge Ready!"
                                    } else {
                                        "Auto Blue Verified Badge"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${completion.completedCount}/${completion.totalCount} complete • Auto-unlocks at 100%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (completion.isComplete) VerifiedBlue else TextMuted
                                )
                            }
                        }
                        Text(
                            text = "${completion.percent}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = VerifiedBlue,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    LinearProgressIndicator(
                        progress = { completion.percent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = VerifiedBlue,
                        trackColor = SlateBorder
                    )

                    completion.items.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowItems.forEach { item ->
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (item.completed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (item.completed) EmeraldSuccess else TextMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (item.completed) TextPrimary else TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onSave(
                        fullName,
                        username,
                        email,
                        dateOfBirth,
                        gender,
                        city,
                        hometown,
                        country,
                        bio,
                        avatarUri,
                        bannerUri
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraCyan,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_profile_button")
            ) {
                Text(
                    text = if (completion.isComplete) "Save & Unlock Blue Badge" else "Save Profile",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPostModal(
    post: VibnessPost,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        caption: String,
        keywordsRaw: String,
        hashtagsRaw: String,
        audience: PostAudience
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(post.id) { mutableStateOf(post.title) }
    var caption by remember(post.id) { mutableStateOf(post.caption) }
    var keywordsRaw by remember(post.id) { mutableStateOf(post.keywords.joinToString(", ")) }
    var hashtagsRaw by remember(post.id) { mutableStateOf(post.hashtags.joinToString(" ")) }
    var audience by remember(post.id) { mutableStateOf(post.audience) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("edit_post_modal"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Edit Post",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close edit post", tint = TextSecondary)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Audience:",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                PostAudience.entries.forEach { aud ->
                    FilterChip(
                        selected = audience == aud,
                        onClick = { audience = aud },
                        leadingIcon = {
                            Icon(
                                imageVector = if (aud == PostAudience.PUBLIC) Icons.Filled.Public else Icons.Filled.Group,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(aud.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IceBlueTint,
                            selectedLabelColor = AuroraCyan,
                            selectedLeadingIconColor = AuroraCyan,
                            containerColor = SlateCard,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("edit_audience_${aud.name.lowercase()}")
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title (Optional)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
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
                    .testTag("edit_post_title_input")
            )

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("Post Text / Caption") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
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
                    .testTag("edit_post_caption_input")
            )

            OutlinedTextField(
                value = keywordsRaw,
                onValueChange = { keywordsRaw = it },
                label = { Text("Keywords (comma-separated)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OceanCobalt,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = SlateCard,
                    unfocusedContainerColor = SlateCard,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_post_keywords_input")
            )

            OutlinedTextField(
                value = hashtagsRaw,
                onValueChange = { hashtagsRaw = it },
                label = { Text("Hashtags") },
                leadingIcon = { Icon(Icons.Filled.Tag, contentDescription = null, tint = OceanCobalt) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OceanCobalt,
                    unfocusedBorderColor = SlateBorder,
                    focusedContainerColor = SlateCard,
                    unfocusedContainerColor = SlateCard,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_post_hashtags_input")
            )

            val canSave = caption.isNotBlank() || title.isNotBlank() || post.mediaUriString != null
            Button(
                onClick = { onSave(title, caption, keywordsRaw, hashtagsRaw, audience) },
                enabled = canSave,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraCyan,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_edit_post_button")
            ) {
                Text("Save Changes", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharePostBottomSheet(
    post: VibnessPost,
    onDismiss: () -> Unit,
    onCopyLink: () -> Unit,
    onSystemShare: () -> Unit,
    onRepostToFeed: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val shareLink = "https://sazidofficial15-eng.github.io/VIBNESS/#post-${post.id}"
    val shareText = buildString {
        append(post.creator.fullName)
        if (post.title.isNotBlank()) append(" — ${post.title}")
        if (post.caption.isNotBlank()) append("\n${post.caption}")
        append("\n\n$shareLink")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("share_post_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Share Post",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close share sheet", tint = TextSecondary)
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SlateElevated,
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = post.creator.fullName,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        if (post.creator.isVerified) VerifiedBadge(size = 14.dp)
                    }
                    Text(
                        text = post.caption.ifBlank { post.title.ifBlank { post.type.label } },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(color = SlateBorder)

            ShareOptionRow(
                icon = Icons.Filled.Repeat,
                title = "Share to Vibness Feed",
                subtitle = "Repost this to your profile and home feed",
                tag = "share_option_repost",
                onClick = onRepostToFeed
            )

            ShareOptionRow(
                icon = Icons.Filled.ContentCopy,
                title = "Copy Link",
                subtitle = "Copy direct link to clipboard",
                tag = "share_option_copy_link",
                onClick = {
                    clipboardManager.setText(AnnotatedString(shareLink))
                    onCopyLink()
                    onDismiss()
                }
            )

            ShareOptionRow(
                icon = Icons.Filled.Share,
                title = "Share via Apps",
                subtitle = "Send to Messenger, WhatsApp, or other apps",
                tag = "share_option_system",
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(intent, "Share VIBNESS post"))
                    }
                    onSystemShare()
                    onDismiss()
                }
            )
        }
    }
}

@Composable
private fun ShareOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(IceBlueTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
        }
    }
}
