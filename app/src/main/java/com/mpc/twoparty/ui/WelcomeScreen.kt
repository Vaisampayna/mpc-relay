package com.mpc.twoparty.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WelcomeScreen(onStart: () -> Unit) {

    // ── Ambient glow orbit ────────────────────────────────────────────────────
    val orbit = rememberInfiniteTransition(label = "orbit")
    val glowAlpha by orbit.animateFloat(0.15f, 0.45f,
        infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "ga")
    val scale2 by orbit.animateFloat(0.92f, 1.08f,
        infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "sc")

    // ── Icon pulse ────────────────────────────────────────────────────────────
    val pulse = rememberInfiniteTransition(label = "pulse")
    val iconScale by pulse.animateFloat(0.96f, 1.04f,
        infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "is")
    val iconGlow by pulse.animateFloat(0.6f, 1f,
        infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "ig")

    // ── Entrance animation ────────────────────────────────────────────────────
    var visible by remember { mutableStateOf(false) }
    val enterAlpha by animateFloatAsState(if (visible) 1f else 0f,
        tween(900, easing = FastOutSlowInEasing), label = "ea")
    val enterOffset by animateFloatAsState(if (visible) 0f else 60f,
        tween(900, easing = FastOutSlowInEasing), label = "eo")
    LaunchedEffect(Unit) { visible = true }

    // ── Stat card stagger ─────────────────────────────────────────────────────
    val stats = listOf(
        "μ" to "Mean",
        "σ²" to "Variance",
        "σ" to "Std Dev",
        "~" to "Median",
        "▐" to "Mode"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy900, Color(0xFF060A14))))
    ) {
        // Ambient glow blobs
        Box(
            Modifier
                .size(320.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-40).dp)
                .scale(scale2)
                .blur(80.dp)
                .background(
                    Brush.radialGradient(listOf(Cyan400.copy(alpha = glowAlpha), Color.Transparent)),
                    RoundedCornerShape(50)
                )
        )
        Box(
            Modifier
                .size(260.dp)
                .align(Alignment.BottomCenter)
                .offset(y = 40.dp)
                .blur(80.dp)
                .background(
                    Brush.radialGradient(listOf(Accent.copy(alpha = glowAlpha * 0.7f), Color.Transparent)),
                    RoundedCornerShape(50)
                )
        )

        // Main content
        Column(
            Modifier
                .fillMaxSize()
                .alpha(enterAlpha)
                .offset(y = enterOffset.dp)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon glyph with scale pulse + glow
            Box(contentAlignment = Alignment.Center) {
                // Glow halo
                Text(
                    "⚿",
                    fontSize = 80.sp,
                    modifier = Modifier.blur(12.dp).alpha(iconGlow * 0.5f)
                )
                Text(
                    "⚿",
                    fontSize = 80.sp,
                    modifier = Modifier.scale(iconScale)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "SECURE MPC",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = Cyan400,
                letterSpacing = 5.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Two-Party · Zero Knowledge",
                fontSize = 14.sp,
                color = OnSurface.copy(alpha = 0.5f),
                textAlign = TextAlign.Center,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(36.dp))

            // Stat chips in a row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                stats.forEach { (sym, label) ->
                    StatChip(sym, label, Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(48.dp))

            // Glowing START button
            GlowButton("START") { onStart() }

            Spacer(Modifier.height(24.dp))
            Text(
                "End-to-end encrypted · no data shared",
                fontSize = 11.sp,
                color = OnSurface.copy(alpha = 0.3f),
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
private fun StatChip(symbol: String, label: String, modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "chip")
    val a by inf.animateFloat(0.5f, 1f,
        infiniteRepeatable(tween((1200..2000).random(), easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ca")
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Surface.copy(alpha = 0.8f),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp)
        ) {
            Text(symbol, fontSize = 16.sp, color = Cyan400.copy(alpha = a), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            Text(label, fontSize = 9.sp, color = OnSurface.copy(alpha = 0.4f), fontFamily = FontFamily.Monospace)
        }
    }
}
