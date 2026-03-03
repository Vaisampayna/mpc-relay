package com.mpc.twoparty.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Palette ───────────────────────────────────────────────────────────────────
val Cyan400    = Color(0xFF26C6DA)
val Cyan600    = Color(0xFF00ACC1)
val Navy900    = Color(0xFF0A0E1A)
val Navy800    = Color(0xFF0D1321)
val Navy700    = Color(0xFF111827)
val Surface    = Color(0xFF151E2E)
val OnSurface  = Color(0xFFE2E8F0)
val Accent     = Color(0xFF7C3AED) // purple accent
val Success    = Color(0xFF22C55E)
val ErrorRed   = Color(0xFFEF4444)

private val DarkColors = darkColorScheme(
    primary          = Cyan400,
    onPrimary        = Navy900,
    primaryContainer = Cyan600,
    secondary        = Accent,
    onSecondary      = Color.White,
    background       = Navy900,
    onBackground     = OnSurface,
    surface          = Surface,
    onSurface        = OnSurface,
    error            = ErrorRed,
    onError          = Color.White
)

@Composable
fun SecureMpcTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
