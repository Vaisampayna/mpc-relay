package com.mpc.twoparty

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MpcViewModel(app: Application) : AndroidViewModel(app) {

    private val _ui = MutableStateFlow(AppUiState())
    val ui = _ui.asStateFlow()

    private var connection: MpcConnection? = null

    // ── Navigation helpers ────────────────────────────────────────────────────

    fun goTo(screen: Screen) = _ui.update { it.copy(screen = screen) }

    fun selectRole(role: Role) {
        _ui.update { it.copy(role = role) }
        goTo(Screen.DATA_INPUT)
    }

    fun setRawInput(s: String) = _ui.update { it.copy(rawInput = s) }

    fun confirmInput(): Boolean {
        val nums = _ui.value.rawInput
            .split(",", "\n", " ")
            .mapNotNull { it.trim().toLongOrNull() }
        if (nums.isEmpty()) return false
        _ui.update { it.copy(values = nums) }
        goTo(Screen.NETWORK_SETUP)
        return true
    }

    fun setRoomCode(code: String) = _ui.update { it.copy(roomCode = code.uppercase()) }

    // ── Networking ────────────────────────────────────────────────────────────

    /** HOST: generate a random 4-char room code, then connect to relay. */
    fun startHosting() {
        val code = generateRoomCode()
        _ui.update { it.copy(roomCode = code) }
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                progress("Waiting for partner… (room $code)", 0)
                val conn = MpcConnection.connectViaRelay(code, Role.HOST)
                connection = conn
                withContext(Dispatchers.Main) { goTo(Screen.STAT_SELECT) }
            }.onFailure { err(it.message ?: "Connection failed") }
        }
    }

    /** JOINER: connect to relay using the code entered by the user. */
    fun connectToHost() {
        val code = _ui.value.roomCode.trim()
        if (code.length != 4) { err("Room code must be 4 characters"); return }
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                progress("Connecting to room $code…", 0)
                val conn = MpcConnection.connectViaRelay(code, Role.JOINER)
                connection = conn
                withContext(Dispatchers.Main) { goTo(Screen.STAT_SELECT) }
            }.onFailure { err(it.message ?: "Could not connect") }
        }
    }

    fun cancelConnection() {
        connection?.close(); connection = null
    }

    // ── Protocol execution ────────────────────────────────────────────────────

    fun runProtocol(stat: Statistic) {
        _ui.update { it.copy(selectedStat = stat) }
        goTo(Screen.COMPUTING)

        val conn   = connection ?: run { err("Not connected"); return }
        val isHost = _ui.value.role == Role.HOST
        val values = _ui.value.values.toLongArray()

        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                // Synchronise stat selection
                val statByte = stat.ordinal.toByte()
                conn.writeByte(statByte)
                val peerByte = conn.readByte()
                if (peerByte != statByte) {
                    err("Stat mismatch — partner chose a different statistic"); return@runCatching
                }

                val progressFn: (String, Int) -> Unit = { msg, pct ->
                    _ui.update { it.copy(progressStep = msg, progressPct = pct) }
                }

                val (value, detail) = when (stat) {
                    Statistic.MEAN     -> Protocols.mean(conn, isHost, values, progressFn)
                    Statistic.VARIANCE -> Protocols.variance(conn, isHost, values, progressFn)
                    Statistic.STD_DEV  -> Protocols.stdDev(conn, isHost, values, progressFn)
                    Statistic.MEDIAN   -> Protocols.median(conn, isHost, values, progressFn)
                    Statistic.MODE     -> Protocols.mode(conn, isHost, values, progressFn)
                }

                withContext(Dispatchers.Main) {
                    _ui.update { it.copy(result = value, resultDetail = detail) }
                    goTo(Screen.RESULT)
                }
            }.onFailure { err(it.message ?: "Protocol failed") }
        }
    }

    // ── Reset / replay ────────────────────────────────────────────────────────

    fun reset() {
        connection?.close(); connection = null
        _ui.value = AppUiState()
        goTo(Screen.WELCOME)
    }

    fun runAnother() {
        _ui.update { it.copy(screen = Screen.STAT_SELECT) }
    }

    /** Go back to data input with a fresh set of values, but keep the existing connection. */
    fun runAnotherNewValues() {
        _ui.update { it.copy(
            rawInput   = "",
            values     = emptyList(),
            screen     = Screen.DATA_INPUT
        )}
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun progress(msg: String, pct: Int) =
        _ui.update { it.copy(progressStep = msg, progressPct = pct) }

    private fun err(msg: String) =
        _ui.update { it.copy(errorMessage = msg, screen = Screen.ERROR) }

    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" // no confusable chars (0/O/I/1)
        return (1..4).map { chars.random() }.joinToString("")
    }

    override fun onCleared() {
        super.onCleared()
        connection?.close()
    }
}
