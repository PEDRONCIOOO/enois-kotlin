package br.com.enois.feature.auth.ui.verify

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.enois.feature.auth.domain.usecase.VerifyEmailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EmailVerificationState(
    val email: String = "",
    val isVerifying: Boolean = false,
    val verified: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class EmailVerificationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val verifyEmail: VerifyEmailUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(
        EmailVerificationState(email = savedStateHandle["email"] ?: ""),
    )
    val state: StateFlow<EmailVerificationState> = _state

    fun verifyToken(token: String) {
        viewModelScope.launch {
            _state.update { it.copy(isVerifying = true, error = null) }
            try {
                verifyEmail(token)
                _state.update { it.copy(verified = true) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Erro ao verificar email") }
            } finally {
                _state.update { it.copy(isVerifying = false) }
            }
        }
    }
}
