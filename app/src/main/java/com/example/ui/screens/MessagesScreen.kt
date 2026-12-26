package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.model.ChatMessage
import com.example.model.ChatMessageType
import com.example.model.ChatThread
import com.example.model.UserAccount
import com.example.model.formatDurationMmSs
import com.example.ui.components.AudioVoiceRecorder
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.VoiceNotePlayer
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.CrimsonDeep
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
import kotlinx.coroutines.delay

@Composable
fun MessagesScreen(
    currentUser: UserAccount,
    directoryUsers: List<UserAccount> = emptyList(),
    chats: List<ChatThread>,
    activeChat: ChatThread?,
    onStartChat: (String) -> Unit,
    onOpenThread: (String) -> Unit,
    onCloseThread: () -> Unit,
    onSendMessage: (String, String) -> Unit,
    onSendVoiceMessage: (threadId: String, durationSec: Int, voiceUriString: String?) -> Unit,
    onSendAttachment: (
        threadId: String,
        messageType: ChatMessageType,
        uriString: String,
        displayName: String,
        mimeType: String?
    ) -> Unit = { _, _, _, _, _ -> },
    onCopyUsername: (String) -> Unit = {},
    onStartCall: (thread: ChatThread, isVideoCall: Boolean) -> Unit
) {
    var showNewChatDialog by remember { mutableStateOf(false) }

    if (activeChat != null) {
        ActiveConversationView(
            currentUserId = currentUser.id,
            thread = activeChat,
            onBack = onCloseThread,
            onCopyUsername = onCopyUsername,
            onSendMessage = { text -> onSendMessage(activeChat.id, text) },
            onSendVoiceMessage = { durationSec, uri ->
                onSendVoiceMessage(activeChat.id, durationSec, uri)
            },
            onSendAttachment = { type, uri, name, mime ->
                onSendAttachment(activeChat.id, type, uri, name, mime)
            },
            onStartAudioCall = { onStartCall(activeChat, false) },
            onStartVideoCall = { onStartCall(activeChat, true) }
        )
    } else {
        ChatListView(
            currentUser = currentUser,
            directoryUsers = directoryUsers,
            chats = chats,
            onNewChatClick = { showNewChatDialog = true },
            onStartChat = onStartChat,
            onCopyUsername = onCopyUsername,
            onOpenThread = onOpenThread
        )
    }

    if (showNewChatDialog) {
        NewChatDialog(
            currentUser = currentUser,
            onDismiss = { showNewChatDialog = false },
            onStart = { recipient ->
                showNewChatDialog = false
                onStartChat(recipient)
            }
        )
    }
}

@Composable
private fun ChatListView(
    currentUser: UserAccount,
    directoryUsers: List<UserAccount>,
    chats: List<ChatThread>,
    onNewChatClick: () -> Unit,
    onStartChat: (String) -> Unit,
    onCopyUsername: (String) -> Unit,
    onOpenThread: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val trimmed = searchQuery.trim()
    val queryLower = trimmed.lowercase().removePrefix("@")

    val filteredChats = remember(chats, queryLower) {
        if (queryLower.isBlank()) chats
        else chats.filter {
            it.participantName.lowercase().contains(queryLower) ||
                it.participantHandle.lowercase().contains(queryLower) ||
                it.lastMessagePreview.lowercase().contains(queryLower)
        }
    }

    val matchingUsers = remember(directoryUsers, queryLower) {
        if (queryLower.isBlank()) emptyList()
        else directoryUsers.filter {
            it.fullName.lowercase().contains(queryLower) ||
                it.username.lowercase().removePrefix("@").contains(queryLower)
        }.take(5)
    }

    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Messages",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Text, Photos, Files, Voice & Calls",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OceanCobalt
                )
            }
            Button(
                onClick = onNewChatClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraCyan,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("new_chat_button")
            ) {
                Icon(Icons.Filled.AddComment, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Chat", fontWeight = FontWeight.Bold)
            }
        }

        // Direct @username Search Bar — opens chat immediately on search/tap
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = "Search @username to open chat directly...",
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = "Search username", tint = AuroraCyan)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = TextMuted)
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
                .padding(bottom = 10.dp)
                .testTag("messages_search_input")
        )

        if (trimmed.isNotEmpty()) {
            val normalizedHandle = if (trimmed.startsWith("@")) trimmed else "@$trimmed"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = IceBlueTint,
                    border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            onStartChat(normalizedHandle)
                            searchQuery = ""
                        }
                        .testTag("messages_direct_open_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                tint = AuroraCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Open chat with $normalizedHandle",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AuroraCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Send real messages, photos, files, voice or calls",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Text(
                            text = "Open",
                            style = MaterialTheme.typography.labelLarge,
                            color = AuroraCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                matchingUsers.forEach { matched ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SlateCard,
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onStartChat(matched.username)
                                searchQuery = ""
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
                                    size = 38.dp
                                )
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = matched.fullName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (matched.isVerified) VerifiedBadge(size = 14.dp)
                                    }
                                    Text(
                                        text = matched.username,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OceanCobalt
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(matched.username))
                                        onCopyUsername(matched.username)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = "Copy ${matched.username}",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = "Chat",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AuroraCyan,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(end = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (filteredChats.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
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
                                .background(AuroraCyan.copy(alpha = 0.22f))
                                .border(1.dp, OceanCobalt.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                tint = OceanCobalt,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(
                            text = if (trimmed.isEmpty()) "No conversations yet" else "No matching threads",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (trimmed.isEmpty()) {
                                "Paste or search a @username above to send text, photos, files, voice notes, or audio/video calls."
                            } else {
                                "Tap \"Open chat with\" above to start chatting immediately."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onNewChatClick,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AuroraCyan,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Start Messaging", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredChats, key = { it.id }) { thread ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenThread(thread.id) }
                            .testTag("chat_thread_${thread.id}"),
                        shape = RoundedCornerShape(18.dp),
                        color = SlateCard,
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CreatorAvatar(
                                fullName = thread.participantName,
                                avatarUriString = thread.participantAvatarUri,
                                size = 48.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = thread.participantName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (thread.participantVerified) {
                                        VerifiedBadge(size = 15.dp)
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = thread.lastMessage?.timestamp ?: "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = thread.lastMessagePreview.ifBlank { "Tap to chat, send voice note, or call" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NewChatDialog(
    currentUser: UserAccount,
    onDismiss: () -> Unit,
    onStart: (String) -> Unit
) {
    var recipient by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("New Message") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Enter a creator @username or name to start chatting.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = recipient,
                    onValueChange = { recipient = it },
                    placeholder = { Text("@username", color = TextMuted) },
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
                        .testTag("new_chat_recipient_input")
                )
                OutlinedButton(
                    onClick = { onStart(currentUser.username) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OceanCobalt),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Message Myself (${currentUser.username})", color = OceanCobalt)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (recipient.isNotBlank()) onStart(recipient) },
                enabled = recipient.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AuroraCyan, contentColor = Color.White),
                modifier = Modifier.testTag("start_chat_confirm_button")
            ) {
                Text("Start Chat", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

@Composable
private fun ActiveConversationView(
    currentUserId: String,
    thread: ChatThread,
    onBack: () -> Unit,
    onCopyUsername: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onSendVoiceMessage: (durationSec: Int, voiceUriString: String?) -> Unit,
    onSendAttachment: (
        messageType: ChatMessageType,
        uriString: String,
        displayName: String,
        mimeType: String?
    ) -> Unit,
    onStartAudioCall: () -> Unit,
    onStartVideoCall: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var messageText by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var isRealRecorderActive by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var playingMessageId by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()
    val recorder = remember(context) { AudioVoiceRecorder(context) }
    val player = remember(context) { VoiceNotePlayer(context) }

    // Zero-permission Photo Picker for sending images in chat
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val name = queryDisplayName(context, uri) ?: "photo_${System.currentTimeMillis()}.jpg"
            val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
            onSendAttachment(ChatMessageType.IMAGE, uri.toString(), name, mime)
        }
    }

    // Zero-permission Document Picker for sending files in chat
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val name = queryDisplayName(context, uri) ?: "document_${System.currentTimeMillis()}"
            val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
            onSendAttachment(ChatMessageType.FILE, uri.toString(), name, mime)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            recorder.cancelRecording()
            player.stop()
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSeconds = 0
            while (isRecording) {
                delay(1000L)
                recordingSeconds += 1
            }
        }
    }

    // Fallback playback timer when playing a voice note without real audio hardware/file
    LaunchedEffect(playingMessageId) {
        val targetId = playingMessageId ?: return@LaunchedEffect
        val msg = thread.messages.firstOrNull { it.id == targetId } ?: return@LaunchedEffect
        if (msg.voiceUriString.isNullOrBlank()) {
            delay((msg.voiceDurationSec.coerceAtLeast(1) * 1000L).coerceAtMost(8000L))
            if (playingMessageId == targetId) {
                playingMessageId = null
            }
        }
    }

    val beginVoiceCapture = {
        val started = recorder.startRecording()
        isRealRecorderActive = started
        isRecording = true
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Start real recorder if granted, or simulated voice clip capture if denied/no mic
        beginVoiceCapture()
    }

    val audioCallPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onStartAudioCall()
    }

    val videoCallPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        onStartVideoCall()
    }

    LaunchedEffect(thread.messages.size) {
        if (thread.messages.isNotEmpty()) {
            listState.animateScrollToItem(thread.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("active_conversation_${thread.id}")
    ) {
        Surface(color = SlateSurface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("chat_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to messages",
                        tint = TextPrimary
                    )
                }
                CreatorAvatar(
                    fullName = thread.participantName,
                    avatarUriString = thread.participantAvatarUri,
                    size = 40.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = thread.participantName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (thread.participantVerified) {
                            VerifiedBadge(size = 15.dp)
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = thread.participantHandle,
                            style = MaterialTheme.typography.labelSmall,
                            color = OceanCobalt,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy ${thread.participantHandle}",
                            tint = OceanCobalt,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable {
                                    clipboardManager.setText(AnnotatedString(thread.participantHandle))
                                    onCopyUsername(thread.participantHandle)
                                }
                                .testTag("chat_header_copy_username")
                        )
                    }
                }

                // Audio Call Button
                IconButton(
                    onClick = {
                        val hasMic = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasMic) {
                            onStartAudioCall()
                        } else {
                            audioCallPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SlateCard)
                        .testTag("chat_audio_call_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = "Start Audio Call",
                        tint = OceanCobalt
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Video Call Button
                IconButton(
                    onClick = {
                        val hasCam = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        val hasMic = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasCam && hasMic) {
                            onStartVideoCall()
                        } else {
                            videoCallPermissionsLauncher.launch(
                                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                            )
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(AuroraCyan.copy(alpha = 0.22f))
                        .testTag("chat_video_call_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Videocam,
                        contentDescription = "Start Video Call",
                        tint = AuroraCyan
                    )
                }
            }
        }

        if (thread.messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Say hello to ${thread.participantName}, send a voice note, or start an audio/video call.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(thread.messages, key = { it.id }) { msg ->
                    when (msg.messageType) {
                        ChatMessageType.CALL -> CallLogBubble(message = msg)
                        ChatMessageType.VOICE -> VoiceMessageBubble(
                            message = msg,
                            isFromMe = msg.senderId == currentUserId,
                            isPlaying = playingMessageId == msg.id,
                            onTogglePlay = {
                                if (playingMessageId == msg.id) {
                                    player.stop()
                                    playingMessageId = null
                                } else {
                                    playingMessageId = msg.id
                                    player.play(
                                        uriString = msg.voiceUriString,
                                        onComplete = {
                                            if (playingMessageId == msg.id) playingMessageId = null
                                        },
                                        onErrorFallback = {
                                            // Keep visual playback running briefly via LaunchedEffect or reset
                                        }
                                    )
                                }
                            }
                        )
                        ChatMessageType.IMAGE -> ImageMessageBubble(
                            message = msg,
                            isFromMe = msg.senderId == currentUserId
                        )
                        ChatMessageType.FILE -> FileMessageBubble(
                            message = msg,
                            isFromMe = msg.senderId == currentUserId
                        )
                        ChatMessageType.TEXT -> TextMessageBubble(
                            message = msg,
                            isFromMe = msg.senderId == currentUserId
                        )
                    }
                }
            }
        }

        Surface(color = SlateSurface) {
            if (isRecording) {
                VoiceRecordingBar(
                    elapsedSeconds = recordingSeconds,
                    isHardwareMic = isRealRecorderActive,
                    onCancel = {
                        recorder.cancelRecording()
                        isRecording = false
                        isRealRecorderActive = false
                    },
                    onStopAndSend = {
                        val savedUri = if (isRealRecorderActive) recorder.stopAndSave() else null
                        val duration = recordingSeconds.coerceAtLeast(1)
                        isRecording = false
                        isRealRecorderActive = false
                        onSendVoiceMessage(duration, savedUri)
                    }
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Send Photo (zero-permission Photo Picker)
                    IconButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SlateCard)
                            .testTag("chat_attach_photo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Image,
                            contentDescription = "Send photo",
                            tint = AuroraCyan
                        )
                    }

                    // Send File / Document (zero-permission OpenDocument)
                    IconButton(
                        onClick = { filePickerLauncher.launch(arrayOf("*/*")) },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SlateCard)
                            .testTag("chat_attach_file_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AttachFile,
                            contentDescription = "Send file",
                            tint = OceanCobalt
                        )
                    }

                    IconButton(
                        onClick = {
                            val hasMic = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasMic) {
                                beginVoiceCapture()
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SlateCard)
                            .border(1.dp, OceanCobalt.copy(alpha = 0.4f), CircleShape)
                            .testTag("voice_record_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = "Record voice message",
                            tint = OceanCobalt
                        )
                    }

                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = { Text("Message...", color = TextMuted) },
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
                            .weight(1f)
                            .testTag("chat_message_input")
                    )

                    Button(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                onSendMessage(messageText)
                                messageText = ""
                            }
                        },
                        enabled = messageText.isNotBlank(),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AuroraCyan,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("chat_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message")
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceRecordingBar(
    elapsedSeconds: Int,
    isHardwareMic: Boolean,
    onCancel: () -> Unit,
    onStopAndSend: () -> Unit
) {
    val blinkTransition = rememberInfiniteTransition(label = "rec_dot")
    val dotAlpha by blinkTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "rec_alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("voice_recording_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconButton(
            onClick = onCancel,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(SlateCard)
                .testTag("cancel_voice_button")
        ) {
            Icon(Icons.Filled.Close, contentDescription = "Cancel recording", tint = TextMuted)
        }

        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            color = SlateCard,
            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .alpha(dotAlpha)
                        .clip(CircleShape)
                        .background(AuroraCyan)
                )
                Text(
                    text = if (isHardwareMic) {
                        "Recording ${formatDurationMmSs(elapsedSeconds)}"
                    } else {
                        "Voice Clip ${formatDurationMmSs(elapsedSeconds)}"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Button(
            onClick = onStopAndSend,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AuroraCyan,
                contentColor = Color.White
            ),
            modifier = Modifier
                .height(48.dp)
                .testTag("stop_send_voice_button")
        ) {
            Icon(Icons.Filled.Stop, contentDescription = "Send voice message", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Send", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TextMessageBubble(
    message: ChatMessage,
    isFromMe: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isFromMe) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isFromMe) 18.dp else 4.dp,
                        bottomEnd = if (isFromMe) 4.dp else 18.dp
                    )
                )
                .background(
                    if (isFromMe) {
                        Brush.linearGradient(listOf(AuroraCyan, CrimsonDeep))
                    } else {
                        Brush.linearGradient(listOf(SlateCard, SlateElevated))
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (isFromMe) OceanCobalt.copy(alpha = 0.45f) else SlateBorder,
                    shape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isFromMe) 18.dp else 4.dp,
                        bottomEnd = if (isFromMe) 4.dp else 18.dp
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isFromMe) Color.White else TextPrimary
                )
                Text(
                    text = message.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isFromMe) Color.White.copy(alpha = 0.85f) else TextMuted,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
private fun VoiceMessageBubble(
    message: ChatMessage,
    isFromMe: Boolean,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isFromMe) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier
                .widthIn(min = 210.dp, max = 280.dp)
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onTogglePlay)
                .testTag("voice_bubble_${message.id}"),
            shape = RoundedCornerShape(18.dp),
            color = if (isFromMe) SlateElevated else SlateCard,
            border = BorderStroke(
                1.2.dp,
                if (isPlaying) OceanCobalt else AuroraCyan.copy(alpha = 0.6f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isPlaying) OceanCobalt else AuroraCyan),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause voice note" else "Play voice note",
                        tint = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.height(20.dp)
                    ) {
                        val bars = listOf(0.45f, 0.85f, 0.6f, 1f, 0.7f, 0.4f, 0.9f, 0.55f, 0.8f, 0.5f)
                        bars.forEach { frac ->
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height((18 * frac).dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (isPlaying) OceanCobalt else AuroraCyan.copy(alpha = 0.55f))
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatDurationMmSs(message.voiceDurationSec.coerceAtLeast(1)),
                            style = MaterialTheme.typography.labelSmall,
                            color = OceanCobalt,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = message.timestamp,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CallLogBubble(message: ChatMessage) {
    val isVideo = message.text.contains("Video", ignoreCase = true)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = SlateCard,
            border = BorderStroke(1.dp, OceanCobalt.copy(alpha = 0.45f)),
            modifier = Modifier.testTag("call_log_${message.id}")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isVideo) Icons.Filled.Videocam else Icons.Filled.Call,
                    contentDescription = null,
                    tint = OceanCobalt,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${message.text} • ${message.timestamp}",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun ImageMessageBubble(
    message: ChatMessage,
    isFromMe: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isFromMe) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isFromMe) AuroraCyan else SlateCard,
            border = BorderStroke(1.dp, if (isFromMe) OceanCobalt.copy(alpha = 0.5f) else SlateBorder),
            modifier = Modifier
                .widthIn(max = 260.dp)
                .testTag("image_bubble_${message.id}")
        ) {
            Column(modifier = Modifier.padding(6.dp)) {
                if (!message.attachmentUriString.isNullOrBlank()) {
                    AsyncImage(
                        model = Uri.parse(message.attachmentUriString),
                        contentDescription = message.attachmentName ?: "Photo attachment",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(IceBlueTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(36.dp))
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message.attachmentName ?: "Photo",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isFromMe) Color.White else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = message.timestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isFromMe) Color.White.copy(alpha = 0.85f) else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun FileMessageBubble(
    message: ChatMessage,
    isFromMe: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isFromMe) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isFromMe) SlateElevated else SlateCard,
            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.45f)),
            modifier = Modifier
                .widthIn(min = 190.dp, max = 280.dp)
                .testTag("file_bubble_${message.id}")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(IceBlueTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.InsertDriveFile,
                        contentDescription = "File attachment",
                        tint = AuroraCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = message.attachmentName ?: message.text.removePrefix("File: "),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Document • ${message.timestamp}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

private fun queryDisplayName(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) cursor.getString(idx) else null
            } else null
        }
    }.getOrNull()
}
