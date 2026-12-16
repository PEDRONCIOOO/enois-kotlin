package br.com.enois.feature.auth.domain.model

data class AuthSession(
    val user: AuthUser,
    val expiresAt: String,
    val accessScope: String,
)
