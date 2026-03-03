package com.mpc.twoparty.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mpc.twoparty.AppUiState

@Composable
fun DataInputScreen(
    state: AppUiState,
    onInputChange: (String) -> Unit,
    onConfirm: () -> Boolean
) {
    var error by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().background(Navy900).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ScreenTitle("Your Private Data")
        Spacer(Modifier.height(8.dp))
        Subtitle("Enter numbers separated by commas or new lines\n(e.g.  12, 45, 7, 93)")
        Spacer(Modifier.height(28.dp))

        OutlinedTextField(
            value = state.rawInput,
            onValueChange = { onInputChange(it); error = "" },
            modifier = Modifier.fillMaxWidth().height(160.dp),
            label = { Text("Your values") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Cyan400,
                unfocusedBorderColor = Cyan400.copy(alpha = 0.4f),
                focusedLabelColor = Cyan400,
                cursorColor = Cyan400
            )
        )

        if (error.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = ErrorRed)
        }

        Spacer(Modifier.height(28.dp))
        PrimaryButton("CONFIRM") {
            if (!onConfirm()) error = "Please enter at least one valid integer."
        }
    }
}
