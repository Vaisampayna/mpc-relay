package com.mpc.twoparty.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mpc.twoparty.Role

@Composable
fun RoleScreen(onSelect: (Role) -> Unit) {
    // Entrance
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(700), label = "a")
    val offset by animateFloatAsState(if (visible) 0f else 50f, tween(700, easing = FastOutSlowInEasing), label = "o")
    LaunchedEffect(Unit) { visible = true }

    // Subtle gradient bg
    Box(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy900, Color(0xFF060A14))))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .alpha(alpha)
                .offset(y = offset.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ScreenTitle("Your Role")
            Spacer(Modifier.height(8.dp))
            Text(
                "Who will generate the room code?",
                fontSize = 13.sp,
                color = OnSurface.copy(alpha = 0.45f),
                fontFamily = FontFamily.Monospace
            )
            Spacer(Modifier.height(40.dp))

            AnimatedRoleCard(
                title = "HOST",
                subtitle = "Generate a room code\nWait for your partner to join",
                icon = Icons.Default.Computer,
                accentColor = Cyan400,
                delay = 0
            ) { onSelect(Role.HOST) }

            Spacer(Modifier.height(16.dp))

            AnimatedRoleCard(
                title = "JOIN",
                subtitle = "Enter the host's room code\nConnect and start computing",
                icon = Icons.Default.Wifi,
                accentColor = Accent,
                delay = 120
            ) { onSelect(Role.JOINER) }
        }
    }
}

@Composable
private fun AnimatedRoleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    delay: Int,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        if (pressed) 0.96f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "s"
    )

    // Shimmer border animation
    val inf = rememberInfiniteTransition(label = "border")
    val borderAlpha by inf.animateFloat(
        0.25f, 0.85f,
        infiniteRepeatable(tween(1800 + delay, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ba"
    )

    // Entrance from below
    var visible by remember { mutableStateOf(false) }
    val cardAlpha by animateFloatAsState(if (visible) 1f else 0f, tween(600, delay), label = "ca")
    val cardOffset by animateFloatAsState(if (visible) 0f else 40f, tween(600, delay, FastOutSlowInEasing), label = "co")
    LaunchedEffect(Unit) { visible = true }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(cardAlpha)
            .offset(y = cardOffset.dp)
            .scale(scale)
            .border(
                1.5.dp,
                Brush.horizontalGradient(listOf(accentColor.copy(alpha = borderAlpha), accentColor.copy(alpha = borderAlpha * 0.3f), accentColor.copy(alpha = borderAlpha))),
                RoundedCornerShape(20.dp)
            )
            .clickable { pressed = true; onClick() },
        colors = CardDefaults.cardColors(containerColor = Surface),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon with glow background
            Box(
                Modifier
                    .size(52.dp)
                    .background(accentColor.copy(alpha = 0.12f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accentColor, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(18.dp))
            Column {
                Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = accentColor, letterSpacing = 1.sp)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, fontSize = 13.sp, color = OnSurface.copy(alpha = 0.55f), lineHeight = 18.sp)
            }
        }
    }
}
