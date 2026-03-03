package com.mpc.twoparty.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Reusable big bold screen title */
@Composable
fun ScreenTitle(text: String) = Text(
    text,
    fontSize = 22.sp,
    fontWeight = FontWeight.Bold,
    color = Cyan400,
    textAlign = TextAlign.Center
)

/** Muted subtitle */
@Composable
fun Subtitle(text: String) = Text(
    text,
    fontSize = 13.sp,
    color = OnSurface.copy(alpha = 0.55f),
    textAlign = TextAlign.Center
)

/** Full-width primary action button */
@Composable
fun PrimaryButton(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    // Press spring
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        if (pressed) 0.96f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "ps"
    )
    Button(
        onClick = { pressed = false; onClick() },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(52.dp).scale(scale),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Cyan400,
            disabledContainerColor = Cyan400.copy(alpha = 0.3f)
        )
    ) {
        Text(label, fontWeight = FontWeight.Bold, color = Navy900, letterSpacing = 1.5.sp)
    }
}

/** Primary button with animated glow halo underneath */
@Composable
fun GlowButton(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    val inf = rememberInfiniteTransition(label = "glow")
    val glowScale by inf.animateFloat(0.85f, 1.05f,
        infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "gs")
    val glowAlpha by inf.animateFloat(0.3f, 0.65f,
        infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "ga")

    var pressed by remember { mutableStateOf(false) }
    val btnScale by animateFloatAsState(
        if (pressed) 0.96f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "bs"
    )

    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(52.dp)) {
        // Glow layer
        Box(
            Modifier.fillMaxWidth(0.7f).height(30.dp)
                .scale(glowScale)
                .blur(18.dp)
        ) {
            Box(
                Modifier.fillMaxSize()
                    .then(Modifier) // workaround: background after blur
            )
            // Draw the glow using a Surface trick
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(50),
                color = Cyan400.copy(alpha = glowAlpha)
            ) {}
        }
        // Actual button
        Button(
            onClick = { pressed = false; onClick() },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(52.dp).scale(btnScale),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Cyan400,
                disabledContainerColor = Cyan400.copy(alpha = 0.3f)
            )
        ) {
            Text(label, fontWeight = FontWeight.ExtraBold, color = Navy900, letterSpacing = 2.sp, fontSize = 16.sp)
        }
    }
}

