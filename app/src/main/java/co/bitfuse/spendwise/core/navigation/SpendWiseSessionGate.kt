package co.bitfuse.spendwise.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import co.bitfuse.spendwise.core.designsystem.component.LoadingState
import co.bitfuse.spendwise.domain.usecase.auth.ObserveSessionUseCase
import co.bitfuse.spendwise.feature.auth.AuthScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class SessionViewModel @Inject constructor(
    observeSessionUseCase: ObserveSessionUseCase,
) : ViewModel() {
    /** null = still reading the stored tokens. */
    val isLoggedIn: StateFlow<Boolean?> = observeSessionUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialValue = null)
}

/**
 * Phase 8A: the app's top level.
 *
 *   tokens still loading -> spinner
 *   logged out           -> AuthScreen (login / sign-up)
 *   logged in            -> the app (SpendWiseRoot, with its own NavHost)
 *
 * The login screen is NOT a NavHost destination: when the session ends
 * (logout, or the refresh token was rejected), the WHOLE app is replaced,
 * so no back-stack entry can show another user's screens. And when a user
 * logs in, SpendWiseRoot starts fresh, so every ViewModel loads that user's data.
 */
@Composable
fun SpendWiseSessionGate(viewModel: SessionViewModel = hiltViewModel()) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    when (isLoggedIn) {
        null -> LoadingState(message = "Starting SpendWise")
        false -> AuthScreen()
        true -> SpendWiseRoot()
    }
}
