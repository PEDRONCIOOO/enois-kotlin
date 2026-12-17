package br.com.enois.feature.auth.ui.password

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import br.com.enois.core.ui.EnoisButton
import br.com.enois.core.ui.EnoisPasswordInput
import br.com.enois.core.ui.ErrorBanner

@Composable
fun ResetPasswordScreen(
    token: String,
    onResetComplete: () -> Unit,
    viewModel: PasswordViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.reset) {
        if (state.reset) {
            onResetComplete()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(80.dp))

        if (state.reset) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = Color(0xFF0E9F6E),
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        Text(
            text = if (state.reset) "Senha redefinida" else "Nova senha",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (state.reset) {
                "Sua senha foi redefinida com sucesso."
            } else {
                "Digite sua nova senha abaixo."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (!state.reset) {
            EnoisPasswordInput(
                value = state.password,
                onValueChange = viewModel::onPasswordChanged,
                label = "Nova senha",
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

        if (!state.reset) {
            EnoisButton(
                text = "Redefinir senha",
                onClick = { viewModel.submitReset(token) },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            EnoisButton(
                text = "Entrar agora",
                onClick = onResetComplete,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
