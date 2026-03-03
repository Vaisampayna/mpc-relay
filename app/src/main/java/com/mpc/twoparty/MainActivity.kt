package com.mpc.twoparty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.mpc.twoparty.ui.*

class MainActivity : ComponentActivity() {

    private val vm: MpcViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SecureMpcTheme {
                val state by vm.ui.collectAsState()
                when (state.screen) {
                    Screen.WELCOME       -> WelcomeScreen   { vm.goTo(Screen.ROLE_SELECT) }
                    Screen.ROLE_SELECT   -> RoleScreen      { vm.selectRole(it) }
                    Screen.DATA_INPUT    -> DataInputScreen (state, vm::setRawInput, vm::confirmInput)
                    Screen.NETWORK_SETUP -> NetworkSetupScreen(state, vm)
                    Screen.STAT_SELECT   -> StatSelectScreen(state) { vm.runProtocol(it) }
                    Screen.COMPUTING     -> ComputingScreen (state)
                    Screen.RESULT        -> ResultScreen    (state, vm::runAnother, vm::runAnotherNewValues, vm::reset)
                    Screen.ERROR         -> ErrorScreen     (state.errorMessage, vm::reset)
                }
            }
        }
    }
}
