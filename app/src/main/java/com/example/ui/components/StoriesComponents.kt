package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.StoryItem
import com.example.model.UserAccount
import com.example.model.formatCompactCount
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
import com.example.ui.theme.UpayBlue
import kotlinx.coroutines.delay

val storyGradientPalettes: List<List<Color>> = listOf(
    listOf(AuroraCyan, CrimsonDeep, Color(0xFF321024)),
    listOf(OceanCobalt, Color(0xFFEA580C), Color(0xFF3B1506)),
    listOf(EmeraldSuccess, Color(0xFF047857), Color(0xFF072B24)),
    listOf(UpayBlue, Color(0xFF3B82F6), Color(0xFF111D42)),
    listOf(Color(0xFF8B5CF6), Color(0xFFEC4899), Color(0xFF1E132D))
)

val storyThemeLabels: List<String> = listOf(
    "Crimson",
    "Amber",
    "Emerald",
    "Cobalt",
    "Midnight"
)

fun storyPaletteFor(index: Int): List<Color> =
    storyGradientPalettes[index.coerceIn(0, storyGradientPalettes.lastIndex)]

@Composable
fun StoriesRow(
    currentUser: UserAccount,
    stories: List<StoryItem>,
    onAddStoryClick: () -> Unit,
    onStoryClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Stories",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (stories.isEmpty()) "Share a 24h update" else "${stories.size} active • 24h",
                style = MaterialTheme.typography.labelSmall,
                color = OceanCobalt
            )
        }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("stories_row"),
            contentPadding = PaddingValues(end = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                AddStoryCard(
                    currentUser = currentUser,
                    onClick = onAddStoryClick
                )
            }

            itemsIndexed(stories, key = { _, item -> item.id }) { index, story ->
                StoryPreviewCard(
                    story = story,
                    currentUserId = currentUser.id,
                    onClick = { onStoryClick(index) }
                )
            }
        }
    }
}

@Composable
private fun AddStoryCard(
    currentUser: UserAccount,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(width = 96.dp, height = 144.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("add_story_card"),
        shape = RoundedCornerShape(18.dp),
        color = SlateCard,
        border = BorderStroke(1.2.dp, AuroraCyan.copy(alpha = 0.65f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(SlateElevated, SlateSurface)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                CreatorAvatar(
                    fullName = currentUser.fullName,
                    avatarUriString = currentUser.avatarUriString,
                    size = 48.dp
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 34.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(AuroraCyan)
                    .border(2.dp, SlateCard, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add story",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = "Add Story",
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 6.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun StoryPreviewCard(
    story: StoryItem,
    currentUserId: String,
    onClick: () -> Unit
) {
    val palette = storyPaletteFor(story.themeIndex)
    val isViewed = story.viewerIds.contains(currentUserId)
    val ringColor = if (isViewed) SlateBorder else AuroraCyan

    Surface(
        modifier = Modifier
            .size(width = 96.dp, height = 144.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("story_card_${story.id}"),
        shape = RoundedCornerShape(18.dp),
        color = SlateCard,
        border = BorderStroke(if (isViewed) 1.dp else 1.8.dp, ringColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(palette))
        ) {
            if (story.mediaUriString != null) {
                AsyncImage(
                    model = Uri.parse(story.mediaUriString),
                    contentDescription = story.caption.ifBlank { "${story.creator.fullName}'s story" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.35f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.78f)
                                )
                            )
                        )
                )
            } else if (story.caption.isNotBlank()) {
                Text(
                    text = story.caption,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 8.dp, vertical = 18.dp)
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, if (isViewed) TextMuted else OceanCobalt, CircleShape)
                ) {
                    CreatorAvatar(
                        fullName = story.creator.fullName,
                        avatarUriString = story.creator.avatarUriString,
                        size = 28.dp
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp),
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.62f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Visibility,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = formatCompactCount(story.viewsCount),
                        fontSize = 9.sp,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = story.creator.fullName.split(" ").firstOrNull() ?: story.creator.fullName,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStoryModal(
    onDismiss: () -> Unit,
    onPublish: (caption: String, mediaUriString: String?, themeIndex: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var caption by remember { mutableStateOf("") }
    var selectedThemeIndex by remember { mutableIntStateOf(0) }
    var mediaUri by remember { mutableStateOf<String?>(null) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) mediaUri = uri.toString()
    }

    val activePalette = storyPaletteFor(selectedThemeIndex)
    val canPublish = caption.isNotBlank() || mediaUri != null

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
                .testTag("create_story_modal"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Create Story",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Visible for 24 hours with live view count",
                        style = MaterialTheme.typography.labelSmall,
                        color = OceanCobalt
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            // Live Story Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(activePalette))
                    .border(1.dp, SlateBorder, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (mediaUri != null) {
                    AsyncImage(
                        model = Uri.parse(mediaUri),
                        contentDescription = "Story preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f))
                    )
                }
                Text(
                    text = caption.ifBlank { "Your story text appears here..." },
                    style = MaterialTheme.typography.titleLarge,
                    color = if (caption.isBlank()) Color.White.copy(alpha = 0.65f) else Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // Gradient Theme Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Background Theme",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    storyGradientPalettes.forEachIndexed { index, palette ->
                        val selected = selectedThemeIndex == index
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedThemeIndex = index }
                                .padding(4.dp)
                                .testTag("story_theme_$index")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(palette))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) Color.White else SlateBorder,
                                        shape = CircleShape
                                    )
                            )
                            Text(
                                text = storyThemeLabels[index],
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) TextPrimary else TextMuted
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = caption,
                onValueChange = { if (it.length <= 220) caption = it },
                label = { Text("Story Text / Caption") },
                placeholder = { Text("Write a vibe for your story...", color = TextMuted) },
                minLines = 2,
                maxLines = 4,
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
                    .testTag("create_story_caption_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        mediaPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AuroraCyan),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("story_pick_media_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddPhotoAlternate,
                        contentDescription = null,
                        tint = AuroraCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (mediaUri != null) "Change Photo/Video" else "Add Photo/Video",
                        color = AuroraCyan
                    )
                }
                if (mediaUri != null) {
                    TextButton(
                        onClick = { mediaUri = null },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Remove", color = RoseError)
                    }
                }
            }

            Button(
                onClick = { onPublish(caption, mediaUri, selectedThemeIndex) },
                enabled = canPublish,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraCyan,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("publish_story_button")
            ) {
                Text(
                    text = "Publish Story",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun StoryViewerDialog(
    stories: List<StoryItem>,
    initialIndex: Int,
    currentUserId: String,
    onStoryViewed: (String) -> Unit,
    onDeleteStory: (String) -> Unit,
    onDismiss: () -> Unit
) {
    if (stories.isEmpty()) {
        onDismiss()
        return
    }

    BackHandler(onBack = onDismiss)

    var currentIndex by remember(stories.size, initialIndex) {
        mutableIntStateOf(initialIndex.coerceIn(0, stories.lastIndex))
    }
    var progress by remember(currentIndex) { mutableFloatStateOf(0f) }

    val story = stories.getOrElse(currentIndex) { stories.first() }
    val isOwner = story.creator.id == currentUserId
    val palette = storyPaletteFor(story.themeIndex)

    LaunchedEffect(story.id) {
        onStoryViewed(story.id)
    }

    LaunchedEffect(currentIndex, stories.size) {
        progress = 0f
        while (progress < 1f) {
            delay(50L)
            progress = (progress + 0.01f).coerceAtMost(1f)
        }
        if (currentIndex < stories.lastIndex) {
            currentIndex += 1
        } else {
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(palette))
                .testTag("story_viewer_dialog")
        ) {
            if (story.mediaUriString != null) {
                AsyncImage(
                    model = Uri.parse(story.mediaUriString),
                    contentDescription = story.caption.ifBlank { "Story media" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.65f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.72f)
                                )
                            )
                        )
                )
            }

            // Tap zones for previous / next story
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxHeight()
                        .clickable {
                            if (currentIndex > 0) {
                                currentIndex -= 1
                            } else {
                                progress = 0f
                            }
                        }
                )
                Box(
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxHeight()
                        .clickable {
                            if (currentIndex < stories.lastIndex) {
                                currentIndex += 1
                            } else {
                                onDismiss()
                            }
                        }
                )
            }

            // Story caption centered if no media or positioned lower with media
            if (story.caption.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(if (story.mediaUriString == null) Alignment.Center else Alignment.BottomCenter)
                        .padding(
                            horizontal = 24.dp,
                            vertical = if (story.mediaUriString == null) 24.dp else 96.dp
                        )
                        .then(
                            if (story.mediaUriString != null) {
                                Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.Black.copy(alpha = 0.58f))
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            } else {
                                Modifier
                            }
                        )
                ) {
                    Text(
                        text = story.caption,
                        style = if (story.mediaUriString == null) {
                            MaterialTheme.typography.headlineMedium
                        } else {
                            MaterialTheme.typography.titleMedium
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Top progress bars + header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 14.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    stories.forEachIndexed { idx, _ ->
                        val barValue = when {
                            idx < currentIndex -> 1f
                            idx == currentIndex -> progress
                            else -> 0f
                        }
                        LinearProgressIndicator(
                            progress = { barValue },
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.30f)
                        )
                    }
                }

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
                            fullName = story.creator.fullName,
                            avatarUriString = story.creator.avatarUriString,
                            size = 40.dp
                        )
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = story.creator.fullName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                if (story.creator.isVerified) {
                                    VerifiedBadge(size = 15.dp)
                                }
                            }
                            Text(
                                text = "${story.creator.username} • ${story.createdAt}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isOwner) {
                            IconButton(
                                onClick = { onDeleteStory(story.id) },
                                modifier = Modifier.testTag("delete_story_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete story",
                                    tint = RoseError
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_story_viewer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close story",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Bottom views pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Black.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Visibility,
                            contentDescription = "Story views",
                            tint = OceanCobalt,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${formatCompactCount(story.viewsCount)} views",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "${currentIndex + 1} / ${stories.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}
