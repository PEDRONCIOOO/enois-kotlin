package br.com.enois.feature.auth.ui.auth

enum class AuthTab { LOGIN, SIGNUP }

data class AuthUiState(
    val tab: AuthTab = AuthTab.LOGIN,
    // Login fields
    val email: String = "",
    val password: String = "",
    // Signup fields
    val name: String = "",
    val signupEmail: String = "",
    val signupPassword: String = "",
    val birthDate: String = "",
    // State
    val isLoading: Boolean = false,
    val error: String? = null,
    // After signup success
    val pendingVerificationEmail: String? = null,
)
