package com.mpc.twoparty.ui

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mpc.twoparty.Role

@Composable
fun RoleScreen(onSelect: (Role) -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Navy900).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ScreenTitle("Choose Your Role")
        Spacer(Modifier.height(36.dp))
        RoleCard(
            title = "HOST",
            subtitle = "Listen for incoming connection\nShare your IP & port with partner",
            icon = Icons.Default.Computer,
            onClick = { onSelect(Role.HOST) }
        )
        Spacer(Modifier.height(16.dp))
        RoleCard(
            title = "JOIN",
            subtitle = "Connect to the host\nEnter host's IP address & port",
            icon = Icons.Default.Wifi,
            onClick = { onSelect(Role.JOINER) }
        )
    }
}

@Composable
private fun RoleCard(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val borderColor = if (pressed) Cyan400 else Cyan400.copy(alpha = 0.35f)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable { pressed = true; onClick() },
        colors = CardDefaults.cardColors(containerColor = Surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Cyan400, modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Cyan400)
                Text(subtitle, fontSize = 13.sp, color = OnSurface.copy(alpha = 0.6f))
            }
        }
    }
}
