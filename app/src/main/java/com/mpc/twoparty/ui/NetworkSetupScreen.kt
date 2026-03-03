package com.mpc.twoparty.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mpc.twoparty.AppUiState
import com.mpc.twoparty.MpcViewModel
import com.mpc.twoparty.Role

@Composable
fun NetworkSetupScreen(state: AppUiState, vm: MpcViewModel) {
    val pulse = rememberInfiniteTransition(label = "p")
    val alpha by pulse.animateFloat(
        0.3f, 1f, animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "a"
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(Navy900)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (state.role == Role.HOST) {
            // ── HOST: generate room code and wait ──────────────────────────────
            ScreenTitle("HOST — Share Your Code")
            Spacer(Modifier.height(20.dp))
            Text(
                "Share this code with your partner:",
                color = OnSurface.copy(alpha = 0.55f)
            )
            Spacer(Modifier.height(20.dp))

            Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                color = Surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(28.dp)
                ) {
                    if (state.roomCode.isNotEmpty()) {
                        Text(
                            state.roomCode,
                            fontSize = 52.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Cyan400,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 8.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "via relay.mpc (works on any network)",
                            fontSize = 12.sp,
                            color = OnSurface.copy(alpha = 0.4f),
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(Modifier.height(20.dp))
                        Text(
                            "Waiting for partner…",
                            color = Cyan400.copy(alpha = alpha),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp
                        )
                    } else {
                        Text(
                            "Press START to get a room code",
                            color = OnSurface.copy(alpha = 0.55f),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            if (state.roomCode.isEmpty()) {
                PrimaryButton("START LISTENING") { vm.startHosting() }
            }

        } else {
            // ── JOINER: enter room code ────────────────────────────────────────
            ScreenTitle("JOIN — Enter Room Code")
            Spacer(Modifier.height(28.dp))

            var code by remember { mutableStateOf(state.roomCode) }

            OutlinedTextField(
                value = code,
                onValueChange = { v ->
                    val upper = v.uppercase().filter { it.isLetterOrDigit() }.take(4)
                    code = upper; vm.setRoomCode(upper)
                },
                label = { Text("4-character room code (e.g. AB3X)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii,
                    capitalization = KeyboardCapitalization.Characters
                ),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 6.sp
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Cyan400,
                    unfocusedBorderColor = Cyan400.copy(alpha = 0.4f),
                    focusedLabelColor = Cyan400,
                    cursorColor = Cyan400
                )
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Ask the host for their 4-character code",
                fontSize = 12.sp,
                color = OnSurface.copy(alpha = 0.35f),
                fontFamily = FontFamily.Monospace
            )
            Spacer(Modifier.height(28.dp))
            PrimaryButton("CONNECT", enabled = code.length == 4) { vm.connectToHost() }
        }
    }
}
