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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mpc.twoparty.AppUiState

@Composable
fun ResultScreen(state: AppUiState, onRunAnother: () -> Unit, onReset: () -> Unit) {
    val fade = rememberInfiniteTransition(label = "f")
    val alpha by fade.animateFloat(
        0.6f, 1f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "a"
    )
    Box(Modifier.fillMaxSize().background(Navy900), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(28.dp)
        ) {
            Text("✓", fontSize = 52.sp, color = Success, modifier = Modifier.alpha(alpha))
            Spacer(Modifier.height(12.dp))
            Text(
                state.selectedStat?.label?.uppercase() ?: "RESULT",
                fontFamily = FontFamily.Monospace,
                letterSpacing = 3.sp,
                fontSize = 14.sp,
                color = OnSurface.copy(alpha = 0.5f)
            )
            Spacer(Modifier.height(16.dp))

            // Big result value
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        "${"%.4f".format(state.result)}",
                        fontSize = 42.sp,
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

            PrimaryButton("COMPUTE ANOTHER") { onRunAnother() }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan400)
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
