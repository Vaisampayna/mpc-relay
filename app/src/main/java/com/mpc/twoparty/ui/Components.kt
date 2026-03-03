package com.mpc.twoparty.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Cyan400,
            disabledContainerColor = Cyan400.copy(alpha = 0.3f)
        )
    ) {
        Text(label, fontWeight = FontWeight.Bold, color = Navy900, letterSpacing = 1.sp)
    }
}
