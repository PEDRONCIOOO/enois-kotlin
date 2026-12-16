package br.com.enois.feature.auth.ui.auth.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.enois.core.ui.EnoisButton
import br.com.enois.core.ui.EnoisInput
import br.com.enois.core.ui.EnoisPasswordInput
import br.com.enois.core.ui.EnoisTextButton
import br.com.enois.core.ui.ErrorBanner
import br.com.enois.feature.auth.ui.auth.AuthEvent
import br.com.enois.feature.auth.ui.auth.AuthUiState

@Composable
fun LoginForm(
    state: AuthUiState,
    onEvent: (AuthEvent) -> Unit,
    onForgotPasswordClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        EnoisInput(
            value = state.email,
            onValueChange = { onEvent(AuthEvent.EmailChanged(it)) },
            label = "E-mail",
            placeholder = "seu@email.com",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        EnoisPasswordInput(
            value = state.password,
            onValueChange = { onEvent(AuthEvent.PasswordChanged(it)) },
            label = "Senha",
            placeholder = "Sua senha",
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))

        EnoisTextButton(
            text = "Esqueci a senha",
            onClick = onForgotPasswordClick,
            modifier = Modifier.align(Alignment.Start),
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (state.error != null) {
            ErrorBanner(
                message = state.error,
                onDismiss = { onEvent(AuthEvent.DismissError) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        EnoisButton(
            text = if (state.isLoading) "Entrando..." else "Entrar",
            onClick = { onEvent(AuthEvent.SubmitLogin) },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
