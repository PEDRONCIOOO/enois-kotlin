package br.com.enois.feature.auth.ui.auth

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import br.com.enois.core.ui.OrDivider
import br.com.enois.core.ui.SocialLoginButtons
import br.com.enois.feature.auth.ui.auth.components.EmailPendingContent
import br.com.enois.feature.auth.ui.auth.components.LoginForm
import br.com.enois.feature.auth.ui.auth.components.SignupForm

@Composable
fun AuthScreen(
    initialTab: AuthTab = AuthTab.LOGIN,
    onNavigateToHome: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    onNavigateTo2fa: (String, String) -> Unit,
    onNavigateToResetPassword: (String) -> Unit,
    onForgotPasswordClick: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        if (initialTab != AuthTab.LOGIN) {
            viewModel.onEvent(AuthEvent.TabChanged(initialTab))
        }
    }

    // Ao voltar do browser (OAuth), verifica se a sessao foi criada
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onEvent(AuthEvent.CheckSessionOnResume)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.navAction.collect { action ->
            when (action) {
                is AuthNavAction.GoHome -> onNavigateToHome()
                is AuthNavAction.GoOnboarding -> onNavigateToOnboarding()
                is AuthNavAction.Go2fa -> onNavigateTo2fa(action.challengeId, action.method)
                is AuthNavAction.GoResetExpired -> onNavigateToResetPassword(action.token)
                is AuthNavAction.GoVerifyEmail -> { /* handled via pendingVerificationEmail state */ }
                is AuthNavAction.LaunchUrl -> {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(action.url))
                    context.startActivity(intent)
                }
            }
        }
    }

    val isLogin = state.tab == AuthTab.LOGIN

    androidx.compose.foundation.layout.Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(modifier = Modifier.height(60.dp))

        Text(
            text = if (isLogin) "Entrar" else "Criar conta",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isLogin) "Entre na sua conta" else "Crie sua conta gratuitamente",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Tab selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            TabPill(
                label = "Entrar",
                selected = isLogin,
                onClick = { viewModel.onEvent(AuthEvent.TabChanged(AuthTab.LOGIN)) },
            )
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            TabPill(
                label = "Criar conta",
                selected = !isLogin,
                onClick = { viewModel.onEvent(AuthEvent.TabChanged(AuthTab.SIGNUP)) },
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SocialLoginButtons(
            onGoogleClick = { viewModel.onEvent(AuthEvent.StartOAuth("google")) },
            onLinkedInClick = { viewModel.onEvent(AuthEvent.StartOAuth("linkedin")) },
            isSignup = !isLogin,
        )

        Spacer(modifier = Modifier.height(24.dp))

        OrDivider(modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(24.dp))

        if (state.pendingVerificationEmail != null) {
            EmailPendingContent(
                email = state.pendingVerificationEmail!!,
                onBackToLogin = {
                    viewModel.onEvent(AuthEvent.TabChanged(AuthTab.LOGIN))
                },
            )
        } else if (isLogin) {
            LoginForm(
                state = state,
                onEvent = viewModel::onEvent,
                onForgotPasswordClick = onForgotPasswordClick,
            )
        } else {
            SignupForm(
                state = state,
                onEvent = viewModel::onEvent,
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun TabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
        )
    }
}
