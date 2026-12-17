package br.com.enois.feature.auth.ui.password

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import br.com.enois.core.ui.EnoisButton
import br.com.enois.core.ui.EnoisInput
import br.com.enois.core.ui.ErrorBanner

@Composable
fun ForgotPasswordScreen(
    onBackClick: () -> Unit,
    viewModel: PasswordViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(80.dp))

        Text(
            text = "Esqueci a senha",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (state.sent) {
                "Se esse email estiver cadastrado, você receberá um link para redefinir sua senha."
            } else {
                "Informe seu email para receber um link de redefinição."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (!state.sent) {
            EnoisInput(
                value = state.email,
                onValueChange = viewModel::onEmailChanged,
                label = "Email",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        state.error?.let { error ->
            Spacer(modifier = Modifier.height(8.dp))
            ErrorBanner(
                message = error,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (!state.sent) {
            EnoisButton(
                text = "Enviar link",
                onClick = viewModel::submitForgot,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            EnoisButton(
                text = "Voltar ao login",
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
