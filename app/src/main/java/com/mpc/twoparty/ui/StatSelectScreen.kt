package com.mpc.twoparty.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mpc.twoparty.AppUiState
import com.mpc.twoparty.Statistic

@Composable
fun StatSelectScreen(state: AppUiState, onSelect: (Statistic) -> Unit) {
    var chosen by remember { mutableStateOf<Statistic?>(null) }

    Column(
        Modifier.fillMaxSize().background(Navy900).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))
        ScreenTitle("Select Statistic")
        Subtitle("Both parties must choose the same one")
        Spacer(Modifier.height(24.dp))

        Text(
            "Your data: ${state.values.size} values   [${state.values.take(5).joinToString()}" +
                    if (state.values.size > 5) "…]" else "]",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = OnSurface.copy(alpha = 0.45f)
        )
        Spacer(Modifier.height(20.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(Statistic.values().toList()) { stat ->
                val selected = chosen == stat
                val borderCol = if (selected) Cyan400 else Cyan400.copy(alpha = 0.25f)
                val bgCol = if (selected) Cyan400.copy(alpha = 0.12f) else Surface

                Row(
                    Modifier
                        .fillMaxWidth()
                        .border(1.dp, borderCol, RoundedCornerShape(14.dp))
                        .background(bgCol, RoundedCornerShape(14.dp))
                        .clickable { chosen = stat }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stat.emoji, fontSize = 22.sp, modifier = Modifier.width(36.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stat.label, fontWeight = FontWeight.SemiBold, color = if (selected) Cyan400 else OnSurface)
                        Text(stat.description, fontSize = 12.sp, color = OnSurface.copy(alpha = 0.5f))
                    }
                    if (selected) Text("✓", color = Cyan400, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        PrimaryButton("COMPUTE", enabled = chosen != null) { chosen?.let(onSelect) }
    }
}
