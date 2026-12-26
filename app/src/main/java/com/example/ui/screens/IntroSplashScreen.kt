package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import com.example.model.VIBNESS_APK_DOWNLOAD_URL
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.IceBlueTint
import com.example.ui.theme.MintTeal
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OceanCobalt
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun IntroSplashScreen(
    onEnterClick: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }

    val entryAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "intro_alpha"
    )
    val entryScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.72f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "intro_scale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "vibness_blue_pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 0.84f,
        targetValue = 1.34f,
        animationSpec = infiniteRepeatable(
            animation = tween(920, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_radius"
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        AuroraCyan.copy(alpha = 0.18f),
                        IceBlueTint,
                        ObsidianVoid
                    ),
                    radius = 1200f
                )
            )
            .safeDrawingPadding()
            .testTag("intro_splash_screen")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.40f)
            val baseRadius = size.minDimension * 0.22f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AuroraCyan.copy(alpha = 0.34f),
                        OceanCobalt.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * pulseRadius * 1.95f
                ),
                radius = baseRadius * pulseRadius * 1.95f,
                center = center
            )

            drawCircle(
                color = AuroraCyan.copy(alpha = 0.30f),
                radius = baseRadius * pulseRadius * 1.24f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = MintTeal.copy(alpha = 0.22f),
                radius = baseRadius * pulseRadius * 1.58f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            val wavePath = Path()
            val waveY = size.height * 0.40f
            var x = 0f
            while (x <= size.width) {
                val normalized = x / size.width
                val envelope = sin(normalized * PI).toFloat()
                val yOffset = sin(normalized * 12f + wavePhase) * 24f * envelope
                if (x == 0f) wavePath.moveTo(x, waveY + yOffset)
                else wavePath.lineTo(x, waveY + yOffset)
                x += 10f
            }
            drawPath(
                path = wavePath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        OceanCobalt.copy(alpha = 0.55f),
                        AuroraCyan.copy(alpha = 0.80f),
                        MintTeal.copy(alpha = 0.55f),
                        Color.Transparent
                    )
                ),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 32.dp)
                .alpha(entryAlpha)
                .scale(entryScale),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(0.75f))

            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(SlateElevated, SlateCard)
                        )
                    )
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(AuroraCyan, OceanCobalt)
                        ),
                        shape = RoundedCornerShape(32.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(64.dp)) {
                    val w = size.width
                    val h = size.height
                    val vPath = Path().apply {
                        moveTo(w * 0.12f, h * 0.22f)
                        cubicTo(w * 0.28f, h * 0.22f, w * 0.40f, h * 0.65f, w * 0.50f, h * 0.86f)
                        cubicTo(w * 0.62f, h * 0.58f, w * 0.74f, h * 0.22f, w * 0.88f, h * 0.16f)
                    }
                    drawPath(
                        path = vPath,
                        color = AuroraCyan.copy(alpha = 0.30f),
                        style = Stroke(width = w * 0.26f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = vPath,
                        brush = Brush.linearGradient(
                            colors = listOf(AuroraCyan, OceanCobalt)
                        ),
                        style = Stroke(width = w * 0.16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Vibness",
                style = TextStyle(
                    brush = Brush.linearGradient(
                        colors = listOf(AuroraCyan, OceanCobalt)
                    ),
                    fontSize = 46.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Stories • Posts • Reels • Videos • Calls & Boost",
                style = MaterialTheme.typography.titleMedium,
                color = OceanCobalt,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Connect with friends & creators",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onEnterClick,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraCyan,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("enter_vibness_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Enter Vibness",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = { runCatching { uriHandler.openUri(VIBNESS_APK_DOWNLOAD_URL) } },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, AuroraCyan),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SlateCard,
                    contentColor = AuroraCyan
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("intro_download_apk_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = "Download Vibness APK",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Download App (APK)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
