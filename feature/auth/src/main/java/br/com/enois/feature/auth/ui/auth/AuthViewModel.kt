package br.com.enois.feature.auth.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.enois.feature.auth.domain.model.LoginResult
import br.com.enois.feature.auth.domain.usecase.LoginUseCase
import br.com.enois.feature.auth.domain.usecase.SignupUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthNavAction {
    data object GoHome : AuthNavAction()
    data object GoOnboarding : AuthNavAction()
    data class Go2fa(val challengeId: String, val method: String) : AuthNavAction()
    data class GoResetExpired(val token: String) : AuthNavAction()
    data class GoVerifyEmail(val email: String) : AuthNavAction()
    data class LaunchUrl(val url: String) : AuthNavAction()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val signupUseCase: SignupUseCase,
    private val repository: br.com.enois.feature.auth.domain.repository.AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state

    private val _navAction = MutableSharedFlow<AuthNavAction>()
    val navAction: SharedFlow<AuthNavAction> = _navAction

    fun onEvent(event: AuthEvent) {
        when (event) {
            is AuthEvent.TabChanged -> _state.update { it.copy(tab = event.tab, error = null) }
            is AuthEvent.EmailChanged -> _state.update { it.copy(email = event.value) }
            is AuthEvent.PasswordChanged -> _state.update { it.copy(password = event.value) }
            is AuthEvent.NameChanged -> _state.update { it.copy(name = event.value) }
            is AuthEvent.SignupEmailChanged -> _state.update { it.copy(signupEmail = event.value) }
            is AuthEvent.SignupPasswordChanged -> _state.update { it.copy(signupPassword = event.value) }
            is AuthEvent.BirthDateChanged -> _state.update { it.copy(birthDate = event.value) }
            is AuthEvent.SubmitLogin -> submitLogin()
            is AuthEvent.SubmitSignup -> submitSignup()
            is AuthEvent.StartOAuth -> startOAuth(event.provider)
            is AuthEvent.CheckSessionOnResume -> checkSessionOnResume()
            is AuthEvent.DismissError -> _state.update { it.copy(error = null) }
        }
    }

    private fun startOAuth(provider: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val url = repository.getOAuthUrl(provider)
                _navAction.emit(AuthNavAction.LaunchUrl(url))
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Erro ao conectar com provedor") }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun checkSessionOnResume() {
        viewModelScope.launch {
            try {
                if (repository.isLoggedIn()) {
                    val user = repository.getCurrentUser()
                    if (user.onboardingCompleted) _navAction.emit(AuthNavAction.GoHome)
                    else _navAction.emit(AuthNavAction.GoOnboarding)
                }
            } catch (_: Exception) {
                // Nao logou via OAuth, ignora
            }
        }
    }

    private fun submitLogin() {
        val current = _state.value
        if (current.email.isBlank() || current.password.isBlank()) {
            _state.update { it.copy(error = "Preencha email e senha") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                when (val result = loginUseCase(current.email, current.password)) {
                    is LoginResult.Success -> {
                        val user = result.session.user
                        if (user.onboardingCompleted) {
                            _navAction.emit(AuthNavAction.GoHome)
                        } else {
                            _navAction.emit(AuthNavAction.GoOnboarding)
                        }
                    }
                    is LoginResult.TwoFactorRequired -> {
                        _navAction.emit(
                            AuthNavAction.Go2fa(result.challengeId, result.method ?: "TOTP"),
                        )
                    }
                    is LoginResult.PasswordExpired -> {
                        _navAction.emit(AuthNavAction.GoResetExpired(result.resetToken))
                    }
                }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Erro ao fazer login") }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun submitSignup() {
        val current = _state.value
        if (current.name.isBlank() || current.signupEmail.isBlank() || current.signupPassword.isBlank()) {
            _state.update { it.copy(error = "Preencha todos os campos") }
            return
        }
        if (current.signupPassword.length < 8) {
            _state.update { it.copy(error = "A senha deve ter pelo menos 8 caracteres") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val result = signupUseCase(
                    name = current.name,
                    email = current.signupEmail,
                    password = current.signupPassword,
                    birthDate = current.birthDate.ifBlank { null },
                )
                _state.update { it.copy(pendingVerificationEmail = result.email) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Erro ao criar conta") }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}
