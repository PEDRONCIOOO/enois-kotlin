package br.com.enois.feature.auth.ui.auth

sealed class AuthEvent {
    data class TabChanged(val tab: AuthTab) : AuthEvent()
    // Login
    data class EmailChanged(val value: String) : AuthEvent()
    data class PasswordChanged(val value: String) : AuthEvent()
    data object SubmitLogin : AuthEvent()
    // Signup
    data class NameChanged(val value: String) : AuthEvent()
    data class SignupEmailChanged(val value: String) : AuthEvent()
    data class SignupPasswordChanged(val value: String) : AuthEvent()
    data class BirthDateChanged(val value: String) : AuthEvent()
    data object SubmitSignup : AuthEvent()
    // OAuth
    data class StartOAuth(val provider: String) : AuthEvent()
    data object CheckSessionOnResume : AuthEvent()
    // Common
    data object DismissError : AuthEvent()
}
