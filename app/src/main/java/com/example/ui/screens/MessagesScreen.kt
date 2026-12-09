package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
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
    chats: List<ChatThread>,
    activeChat: ChatThread?,
    onStartChat: (String) -> Unit,
    onOpenThread: (String) -> Unit,
    onCloseThread: () -> Unit,
    onSendMessage: (String, String) -> Unit,
    onSendVoiceMessage: (threadId: String, durationSec: Int, voiceUriString: String?) -> Unit,
    onStartCall: (thread: ChatThread, isVideoCall: Boolean) -> Unit
) {
    var showNewChatDialog by remember { mutableStateOf(false) }

    if (activeChat != null) {
        ActiveConversationView(
            currentUserId = currentUser.id,
            thread = activeChat,
            onBack = onCloseThread,
            onSendMessage = { text -> onSendMessage(activeChat.id, text) },
            onSendVoiceMessage = { durationSec, uri ->
                onSendVoiceMessage(activeChat.id, durationSec, uri)
            },
            onStartAudioCall = { onStartCall(activeChat, false) },
            onStartVideoCall = { onStartCall(activeChat, true) }
        )
    } else {
        ChatListView(
            currentUser = currentUser,
            chats = chats,
            onNewChatClick = { showNewChatDialog = true },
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
    chats: List<ChatThread>,
    onNewChatClick: () -> Unit,
    onOpenThread: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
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
                    text = "Text, Voice Notes, Audio & Video Calls",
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

        if (chats.isEmpty()) {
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
                            text = "No conversations yet",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Start a conversation by @username to send text, record voice messages, or make audio/video calls.",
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
                items(chats, key = { it.id }) { thread ->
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
    onSendMessage: (String) -> Unit,
    onSendVoiceMessage: (durationSec: Int, voiceUriString: String?) -> Unit,
    onStartAudioCall: () -> Unit,
    onStartVideoCall: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var messageText by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var isRealRecorderActive by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var playingMessageId by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()
    val recorder = remember(context) { AudioVoiceRecorder(context) }
    val player = remember(context) { VoiceNotePlayer(context) }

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
                    Text(
                        text = thread.participantHandle,
                        style = MaterialTheme.typography.labelSmall,
                        color = OceanCobalt
                    )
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
                        .size(44.dp)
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
                        .size(44.dp)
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
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SlateCard)
                            .border(1.dp, OceanCobalt.copy(alpha = 0.55f), CircleShape)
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
                        placeholder = { Text("Write a message...", color = TextMuted) },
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
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AuroraCyan,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(52.dp)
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
                    color = Color.White
                )
                Text(
                    text = message.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isFromMe) IceBlueTint.copy(alpha = 0.90f) else TextMuted,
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
                                    .background(if (isPlaying) OceanCobalt else IceBlueTint)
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
