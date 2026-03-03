package com.mpc.twoparty

// ── Relay server URL ──────────────────────────────────────────────────────────
// Replace with your own Render.com URL after deploying relay-server/
const val RELAY_WSS_URL = "wss://mpc-relay-production.up.railway.app"

enum class Role { HOST, JOINER }

enum class Statistic(val label: String, val emoji: String, val description: String) {
    MEAN    ("Mean",     "μ",  "Average of combined datasets"),
    VARIANCE("Variance", "σ²", "Statistical spread"),
    STD_DEV ("Std Dev",  "σ",  "Standard deviation"),
    MEDIAN  ("Median",   "~",  "Middle value (secure binary search)"),
    MODE    ("Mode",     "▐",  "Most frequent value (masked histogram)")
}

enum class Screen {
    WELCOME, ROLE_SELECT, DATA_INPUT, NETWORK_SETUP,
    STAT_SELECT, COMPUTING, RESULT, ERROR
}

data class AppUiState(
    val screen: Screen = Screen.WELCOME,
    val role: Role? = null,
    val rawInput: String = "",
    val values: List<Long> = emptyList(),
    val roomCode: String = "",
    val selectedStat: Statistic? = null,
    val result: Double = 0.0,
    val resultDetail: String = "",
    val progressStep: String = "Initialising…",
    val progressPct: Int = 0,
    val errorMessage: String = ""
)
