package br.com.enois.feature.auth.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.enois.feature.auth.domain.usecase.CheckSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SplashDestination {
    data object Loading : SplashDestination()
    data object Welcome : SplashDestination()
    data object Home : SplashDestination()
    data object Onboarding : SplashDestination()
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val checkSession: CheckSessionUseCase,
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination>(SplashDestination.Loading)
    val destination: StateFlow<SplashDestination> = _destination

    init {
        viewModelScope.launch {
            try {
                if (!checkSession.isLoggedIn()) {
                    _destination.value = SplashDestination.Welcome
                    return@launch
                }
                val user = checkSession.getCurrentUser()
                _destination.value = if (user.onboardingCompleted) {
                    SplashDestination.Home
                } else {
                    SplashDestination.Onboarding
                }
            } catch (e: Exception) {
                _destination.value = SplashDestination.Welcome
            }
        }
    }
}
