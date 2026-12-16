package br.com.enois.feature.auth.domain.model

sealed class LoginResult {
    data class Success(val session: AuthSession) : LoginResult()
    data class TwoFactorRequired(val challengeId: String, val method: String?) : LoginResult()
    data class PasswordExpired(val resetToken: String) : LoginResult()
}
