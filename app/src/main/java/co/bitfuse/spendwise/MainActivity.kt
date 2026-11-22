package co.bitfuse.spendwise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.bitfuse.spendwise.core.designsystem.theme.SpendWiseTheme
import co.bitfuse.spendwise.core.navigation.SpendWiseSessionGate
import co.bitfuse.spendwise.feature.settings.AppSettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appSettingsViewModel: AppSettingsViewModel = hiltViewModel()
            val darkModeEnabled by appSettingsViewModel.darkModeEnabled.collectAsStateWithLifecycle()

            SpendWiseTheme(darkTheme = darkModeEnabled) {
                SpendWiseSessionGate() // Phase 8A: login screen or the app
            }
        }
    }
}
