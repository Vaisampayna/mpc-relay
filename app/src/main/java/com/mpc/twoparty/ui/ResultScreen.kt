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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mpc.twoparty.AppUiState


@Composable
fun ResultScreen(state: AppUiState, onRunAnother: () -> Unit, onRunAnotherNewValues: () -> Unit, onReset: () -> Unit) {
    val fade = rememberInfiniteTransition(label = "f")
    val tickAlpha by fade.animateFloat(
        0.6f, 1f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "a"
    )

    // Entrance
    var visible by remember { mutableStateOf(false) }
    val enterScale by animateFloatAsState(if (visible) 1f else 0.85f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium), label = "es")
    val enterAlpha by animateFloatAsState(if (visible) 1f else 0f, tween(500), label = "ea")
    LaunchedEffect(Unit) { visible = true }

    // Glow pulse on card
    val inf = rememberInfiniteTransition(label = "cg")
    val cardGlow by inf.animateFloat(0.08f, 0.22f,
        infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "cga")

    Box(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy900, Color(0xFF060A14)))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(28.dp)
                .scale(enterScale)
                .alpha(enterAlpha)
        ) {
            // Success tick with glow
            Box(contentAlignment = Alignment.Center) {
                Text("✓", fontSize = 20.sp, color = Success.copy(alpha = cardGlow * 3f),
                    modifier = Modifier.blur(8.dp))
                Text("✓", fontSize = 52.sp, color = Success, modifier = Modifier.alpha(tickAlpha))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                state.selectedStat?.label?.uppercase() ?: "RESULT",
                fontFamily = FontFamily.Monospace,
                letterSpacing = 3.sp,
                fontSize = 14.sp,
                color = OnSurface.copy(alpha = 0.5f)
            )
            Spacer(Modifier.height(16.dp))

            // Result card with animated border glow
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.5.dp,
                        Brush.horizontalGradient(listOf(
                            Cyan400.copy(alpha = cardGlow * 4f),
                            Accent.copy(alpha = cardGlow * 2.5f),
                            Cyan400.copy(alpha = cardGlow * 4f)
                        )),
                        RoundedCornerShape(20.dp)
                    )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(28.dp)
                ) {
                    Text(
                        "${"%.4f".format(state.result)}",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Cyan400,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        state.resultDetail,
                        fontSize = 13.sp,
                        color = OnSurface.copy(alpha = 0.55f),
                        textAlign = TextAlign.Center,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
            Spacer(Modifier.height(32.dp))

            Text(
                "Compute another statistic using:",
                fontSize = 13.sp,
                color = OnSurface.copy(alpha = 0.5f),
                fontFamily = FontFamily.Monospace
            )
            Spacer(Modifier.height(12.dp))
            PrimaryButton("SAME VALUES") { onRunAnother() }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onRunAnotherNewValues,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan400)
            ) {
                Text("NEW VALUES", letterSpacing = 2.sp)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = OnSurface.copy(alpha = 0.4f))
            ) {
                Text("HOME", letterSpacing = 2.sp)
            }
        }
    }
}


@Composable
fun ErrorScreen(message: String, onReset: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Navy900), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(28.dp)
        ) {
            Text("✕", fontSize = 52.sp, color = ErrorRed)
            Spacer(Modifier.height(16.dp))
            Text("Error", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = ErrorRed)
            Spacer(Modifier.height(12.dp))
            Text(
                message,
                color = OnSurface.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(32.dp))
            PrimaryButton("RESTART") { onReset() }
        }
    }
}
