package com.example.ui.components

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.ActiveCallSession
import com.example.model.formatDurationMmSs
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OceanCobalt
import com.example.ui.theme.RoseError
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File

class AudioVoiceRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null

    fun startRecording(): Boolean {
        stopSilently()
        return try {
            val dir = File(context.filesDir, "vibness_voice").apply { mkdirs() }
            val file = File(dir, "voice_${System.currentTimeMillis()}.m4a")
            outputFile = file

            @Suppress("DEPRECATION")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioSamplingRate(44100)
            mr.setAudioEncodingBitRate(96000)
            mr.setOutputFile(file.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            true
        } catch (_: Exception) {
            outputFile?.delete()
            outputFile = null
            stopSilently()
            false
        }
    }

    fun stopAndSave(): String? {
        val file = outputFile
        return try {
            recorder?.stop()
            recorder?.release()
            recorder = null
            if (file != null && file.exists() && file.length() > 0L) {
                Uri.fromFile(file).toString()
            } else {
                null
            }
        } catch (_: Exception) {
            stopSilently()
            null
        } finally {
            outputFile = null
        }
    }

    fun cancelRecording() {
        val file = outputFile
        stopSilently()
        file?.delete()
        outputFile = null
    }

    fun stopSilently() {
        try {
            recorder?.reset()
            recorder?.release()
        } catch (_: Exception) {
            // ignore
        } finally {
            recorder = null
        }
    }
}

class VoiceNotePlayer(private val context: Context) {
    private var player: MediaPlayer? = null

    fun play(
        uriString: String?,
        onComplete: () -> Unit,
        onErrorFallback: () -> Unit
    ) {
        stop()
        if (uriString.isNullOrBlank()) {
            onErrorFallback()
            return
        }
        try {
            val mp = MediaPlayer().apply {
                setDataSource(context, Uri.parse(uriString))
                setOnCompletionListener {
                    stop()
                    onComplete()
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    onErrorFallback()
                    true
                }
                prepare()
                start()
            }
            player = mp
        } catch (_: Exception) {
            stop()
            onErrorFallback()
        }
    }

    fun stop() {
        try {
            player?.stop()
        } catch (_: Exception) {
            // ignore
        }
        try {
            player?.release()
        } catch (_: Exception) {
            // ignore
        }
        player = null
    }
}

@Composable
fun ActiveCallOverlay(
    session: ActiveCallSession,
    hasCameraPermission: Boolean,
    onRequestCameraPermission: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleCamera: () -> Unit,
    onEndCall: () -> Unit
) {
    BackHandler(onBack = onEndCall)

    val pulseTransition = rememberInfiniteTransition(label = "call_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "avatar_pulse"
    )

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF28101A), ObsidianVoid, Color(0xFF141016))
                    )
                )
                .safeDrawingPadding()
                .testTag("active_call_overlay")
        ) {
            // Live CameraX preview when video call & camera enabled & permission granted
            if (session.isVideoCall && session.isCameraEnabled && hasCameraPermission) {
                FrontCameraPreview(
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianVoid.copy(alpha = 0.72f),
                                    Color.Transparent,
                                    ObsidianVoid.copy(alpha = 0.86f)
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Call Status Pill
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SlateCard.copy(alpha = 0.85f),
                    border = BorderStroke(
                        1.dp,
                        if (session.isConnected) EmeraldSuccess.copy(alpha = 0.65f) else OceanCobalt.copy(alpha = 0.65f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(if (session.isConnected) EmeraldSuccess else OceanCobalt)
                        )
                        Text(
                            text = if (session.isConnected) {
                                "${if (session.isVideoCall) "Video" else "Audio"} Call • ${formatDurationMmSs(session.elapsedSeconds)}"
                            } else {
                                if (session.isVideoCall) "Connecting Video Call..." else "Ringing Audio Call..."
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("call_status_text")
                        )
                    }
                }

                // Center Participant Identity / Camera Prompt
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!session.isVideoCall || !session.isCameraEnabled || !hasCameraPermission) {
                        Box(
                            modifier = Modifier
                                .scale(if (session.isConnected) 1f else pulseScale)
                                .clip(CircleShape)
                                .border(2.5.dp, AuroraCyan.copy(alpha = 0.7f), CircleShape)
                                .padding(6.dp)
                        ) {
                            CreatorAvatar(
                                fullName = session.participantName,
                                avatarUriString = session.participantAvatarUri,
                                size = 104.dp
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = session.participantName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        if (session.participantVerified) {
                            VerifiedBadge(size = 20.dp)
                        }
                    }

                    Text(
                        text = session.participantHandle,
                        style = MaterialTheme.typography.titleSmall,
                        color = OceanCobalt
                    )

                    if (session.isVideoCall && session.isCameraEnabled && !hasCameraPermission) {
                        OutlinedButton(
                            onClick = onRequestCameraPermission,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AuroraCyan)
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null, tint = AuroraCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Enable Camera Preview", color = TextPrimary)
                        }
                    } else if (session.isVideoCall && !session.isCameraEnabled) {
                        Text(
                            text = "Camera is turned off",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                // Bottom Call Controls
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = SlateElevated.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CallControlButton(
                            icon = if (session.isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            label = if (session.isMuted) "Unmute" else "Mute",
                            isActive = session.isMuted,
                            activeColor = OceanCobalt,
                            testTag = "call_mute_button",
                            onClick = onToggleMute
                        )

                        CallControlButton(
                            icon = if (session.isSpeakerOn) {
                                Icons.AutoMirrored.Filled.VolumeUp
                            } else {
                                Icons.AutoMirrored.Filled.VolumeOff
                            },
                            label = "Speaker",
                            isActive = session.isSpeakerOn,
                            activeColor = AuroraCyan,
                            testTag = "call_speaker_button",
                            onClick = onToggleSpeaker
                        )

                        if (session.isVideoCall) {
                            CallControlButton(
                                icon = if (session.isCameraEnabled) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                                label = "Camera",
                                isActive = session.isCameraEnabled,
                                activeColor = AuroraCyan,
                                testTag = "call_camera_button",
                                onClick = onToggleCamera
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(AuroraCyan, CrimsonDeep)))
                                    .clickable(onClick = onEndCall)
                                    .testTag("end_call_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CallEnd,
                                    contentDescription = "End call",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Text(
                                text = "End",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoseError,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CallControlButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (isActive) activeColor.copy(alpha = 0.25f) else SlateCard)
                .border(
                    width = 1.dp,
                    color = if (isActive) activeColor else SlateBorder,
                    shape = CircleShape
                )
                .clickable(onClick = onClick)
                .testTag(testTag),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) activeColor else TextPrimary,
                modifier = Modifier.size(23.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isActive) activeColor else TextSecondary
        )
    }
}

@Composable
private fun FrontCameraPreview(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner, previewView) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        val listener = Runnable {
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
            } catch (_: Exception) {
                // Gracefully keep avatar backdrop if device/emulator camera is unavailable
            }
        }
        cameraProviderFuture.addListener(listener, executor)

        onDispose {
            runCatching {
                cameraProviderFuture.get().unbindAll()
            }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
