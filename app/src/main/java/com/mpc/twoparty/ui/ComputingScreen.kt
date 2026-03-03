package com.mpc.twoparty.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mpc.twoparty.AppUiState

@Composable
fun ComputingScreen(state: AppUiState) {
    val rotation = rememberInfiniteTransition(label = "spin")
    val angle by rotation.animateFloat(
        0f, 360f, infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "r"
    )

    Box(Modifier.fillMaxSize().background(Navy900), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {

            // Spinning ring
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    modifier = Modifier.size(90.dp).rotate(angle),
                    color = Cyan400,
                    trackColor = Cyan400.copy(alpha = 0.15f),
                    strokeWidth = 5.dp,
                    strokeCap = StrokeCap.Round
                )
                Text("⚿", fontSize = 28.sp)
            }
            Spacer(Modifier.height(28.dp))

            Text(
                "COMPUTING",
                color = Cyan400,
                fontFamily = FontFamily.Monospace,
                fontSize = 16.sp,
                letterSpacing = 3.sp
            )
            Spacer(Modifier.height(16.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { state.progressPct / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = Cyan400,
                trackColor = Cyan400.copy(alpha = 0.15f),
                strokeCap = StrokeCap.Round
            )
            Spacer(Modifier.height(10.dp))

            Text(
                "${state.progressPct}%",
                fontSize = 13.sp,
                color = Cyan400,
                fontFamily = FontFamily.Monospace
            )
            Spacer(Modifier.height(12.dp))

            Text(
                state.progressStep,
                fontSize = 13.sp,
                color = OnSurface.copy(alpha = 0.55f),
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
