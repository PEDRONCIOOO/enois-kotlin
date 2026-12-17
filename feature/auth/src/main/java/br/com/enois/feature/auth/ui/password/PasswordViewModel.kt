package br.com.enois.feature.auth.ui.password

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.enois.feature.auth.domain.usecase.ForgotPasswordUseCase
import br.com.enois.feature.auth.domain.usecase.ResetPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PasswordUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val sent: Boolean = false,
    val reset: Boolean = false,
)

@HiltViewModel
class PasswordViewModel @Inject constructor(
    private val forgotPassword: ForgotPasswordUseCase,
    private val resetPassword: ResetPasswordUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(PasswordUiState())
    val state: StateFlow<PasswordUiState> = _state

    fun onEmailChanged(value: String) = _state.update { it.copy(email = value) }

    fun onPasswordChanged(value: String) = _state.update { it.copy(password = value) }

    fun submitForgot() {
        val current = _state.value
        if (current.email.isBlank()) {
            _state.update { it.copy(error = "Informe o email") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                forgotPassword(current.email)
                _state.update { it.copy(sent = true) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Erro ao enviar link") }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun submitReset(token: String) {
        val current = _state.value
        if (current.password.length < 8) {
            _state.update { it.copy(error = "A senha deve ter pelo menos 8 caracteres") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                resetPassword(token, current.password)
                _state.update { it.copy(reset = true) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Erro ao redefinir senha") }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}
