package com.mpc.twoparty.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mpc.twoparty.AppUiState

@Composable
fun ComputingScreen(state: AppUiState) {
    // Spinning rings
    val spin1 = rememberInfiniteTransition(label = "s1")
    val angle1 by spin1.animateFloat(0f, 360f, infiniteRepeatable(tween(1600, easing = LinearEasing)), label = "a1")
    val angle2 by spin1.animateFloat(360f, 0f, infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "a2")

    // Pulse glow
    val pulse = rememberInfiniteTransition(label = "pulse")
    val glowAlpha by pulse.animateFloat(0.2f, 0.5f,
        infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "ga")
    val iconScale by pulse.animateFloat(0.95f, 1.05f,
        infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "is")

    // Animated progress
    val animPct by animateFloatAsState(state.progressPct / 100f, tween(400), label = "pct")

    Box(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy900, Color(0xFF060A14)))),
        contentAlignment = Alignment.Center
    ) {
        // Ambient glow blob
        Box(
            Modifier.size(280.dp)
                .blur(80.dp)
                .background(
                    Brush.radialGradient(listOf(Cyan400.copy(alpha = glowAlpha), Color.Transparent)),
                    CircleShape
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            // Triple spinning rings
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(130.dp)) {
                // Outer ring (slow)
                CircularProgressIndicator(
                    progress = { 0.75f },
                    modifier = Modifier.size(130.dp).rotate(angle2),
                    color = Accent.copy(alpha = 0.4f),
                    trackColor = Color.Transparent,
                    strokeWidth = 2.dp,
                    strokeCap = StrokeCap.Round
                )
                // Middle ring
                CircularProgressIndicator(
                    progress = { 0.6f },
                    modifier = Modifier.size(100.dp).rotate(angle1),
                    color = Cyan400.copy(alpha = 0.7f),
                    trackColor = Cyan400.copy(alpha = 0.1f),
                    strokeWidth = 4.dp,
                    strokeCap = StrokeCap.Round
                )
                // Inner glyph
                Box(
                    Modifier.size(64.dp)
                        .scale(iconScale)
                        .background(Cyan400.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("⚿", fontSize = 28.sp)
                }
            }

            Spacer(Modifier.height(32.dp))

            Text(
                "COMPUTING",
                color = Cyan400,
                fontFamily = FontFamily.Monospace,
                fontSize = 18.sp,
                letterSpacing = 4.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                state.selectedStat?.label?.uppercase() ?: "",
                color = Accent.copy(alpha = 0.8f),
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(28.dp))

            // Progress bar with glow
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Surface.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(state.progressStep, fontSize = 12.sp, color = OnSurface.copy(alpha = 0.6f), fontFamily = FontFamily.Monospace)
                        Text("${state.progressPct}%", fontSize = 12.sp, color = Cyan400, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { animPct },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = Cyan400,
                        trackColor = Cyan400.copy(alpha = 0.12f),
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
