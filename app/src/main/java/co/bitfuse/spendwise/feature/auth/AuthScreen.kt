package co.bitfuse.spendwise.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.bitfuse.spendwise.core.designsystem.component.SpendWiseButton
import co.bitfuse.spendwise.core.designsystem.component.SpendWiseTextButton
import co.bitfuse.spendwise.core.designsystem.component.SpendWiseTextField

@Composable
fun AuthScreen(viewModel: AuthViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AuthContent(
        uiState = uiState,
        onFullNameChange = viewModel::updateFullName,
        onEmailChange = viewModel::updateEmail,
        onPasswordChange = viewModel::updatePassword,
        onSubmit = viewModel::submit,
        onToggleMode = viewModel::toggleMode,
    )
}

@Composable
fun AuthContent(
    uiState: AuthUiState,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onToggleMode: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = "SpendWise", style = MaterialTheme.typography.headlineLarge)
            Text(
                text = if (uiState.isRegisterMode) "Create your account" else "Log in to continue",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (uiState.isRegisterMode) {
                SpendWiseTextField(
                    value = uiState.fullName,
                    onValueChange = onFullNameChange,
                    label = "Full name",
                    errorMessage = uiState.fullNameError,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            SpendWiseTextField(
                value = uiState.email,
                onValueChange = onEmailChange,
                label = "Email",
                errorMessage = uiState.emailError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            SpendWiseTextField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                label = "Password",
                errorMessage = uiState.passwordError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
            )

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            SpendWiseButton(
                text = if (uiState.isRegisterMode) "Create account" else "Log in",
                onClick = onSubmit,
                isLoading = uiState.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
            SpendWiseTextButton(
                text = if (uiState.isRegisterMode) "I already have an account" else "Create an account",
                onClick = onToggleMode,
                enabled = !uiState.isSubmitting,
            )
        }
    }
}
