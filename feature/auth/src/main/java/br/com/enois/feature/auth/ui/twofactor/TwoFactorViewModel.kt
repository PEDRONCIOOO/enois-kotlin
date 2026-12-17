package br.com.enois.feature.auth.ui.twofactor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.enois.feature.auth.domain.usecase.Verify2faUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TwoFactorState(
    val code: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class TwoFactorViewModel @Inject constructor(
    private val verify2fa: Verify2faUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(TwoFactorState())
    val state: StateFlow<TwoFactorState> = _state

    // true = onboarding done -> go home; false -> go onboarding
    private val _navSuccess = MutableSharedFlow<Boolean>()
    val navSuccess: SharedFlow<Boolean> = _navSuccess

    fun onCodeChanged(value: String) {
        if (value.length <= 6) {
            _state.update { it.copy(code = value, error = null) }
        }
    }

    fun submit(challengeId: String) {
        val current = _state.value
        if (current.code.length != 6 || !current.code.all { it.isDigit() }) {
            _state.update { it.copy(error = "Digite os 6 dígitos do código") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val session = verify2fa(challengeId, current.code)
                _navSuccess.emit(session.user.onboardingCompleted)
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Código inválido") }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}
