package com.mpc.twoparty.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    val pulse = rememberInfiniteTransition(label = "pulse")
    val alpha by pulse.animateFloat(
        initialValue = 0.4f, targetValue = 1f, label = "alpha",
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse)
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Navy900, Navy800))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            // Glyph
            Text("⚿", fontSize = 72.sp, modifier = Modifier.alpha(alpha))
            Spacer(Modifier.height(20.dp))

            Text(
                "SECURE MPC",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = Cyan400,
                letterSpacing = 4.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Two-Party Secure Computation",
                fontSize = 14.sp,
                color = OnSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(40.dp))

            // Tag-line cards
            listOf("Mean", "Variance", "Std Dev", "Median", "Mode").forEach { s ->
                Text(
                    "· $s",
                    fontSize = 13.sp,
                    color = Cyan400.copy(alpha = 0.8f),
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(Modifier.height(48.dp))

            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = Cyan400),
                modifier = Modifier.padding(horizontal = 40.dp).height(50.dp).fillMaxWidth()
            ) {
                Text("START", fontWeight = FontWeight.Bold, color = Navy900, letterSpacing = 2.sp)
            }
        }
    }
}
