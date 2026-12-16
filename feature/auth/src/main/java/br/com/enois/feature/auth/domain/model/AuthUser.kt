package br.com.enois.feature.auth.domain.model

data class AuthUser(
    val id: String,
    val username: String?,
    val name: String,
    val headline: String?,
    val email: String,
    val emailVerified: Boolean,
    val twoFactorEnabled: Boolean,
    val onboardingCompleted: Boolean,
)
