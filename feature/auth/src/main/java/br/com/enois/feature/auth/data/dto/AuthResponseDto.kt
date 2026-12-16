package br.com.enois.feature.auth.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class AuthUserDto(
    val id: String,
    val username: String? = null,
    val name: String,
    val headline: String? = null,
    val email: String,
    val emailVerified: Boolean = false,
    val twoFactorEnabled: Boolean = false,
    val identityVerified: Boolean = false,
    val hasPassword: Boolean = true,
    val onboardingCompleted: Boolean = false,
)

@Serializable
data class AuthResponseDto(
    val expiresAt: String,
    val refreshExpiresAt: String? = null,
    val accessScope: String? = null,
    val user: AuthUserDto? = null,
    val twoFactorRequired: Boolean = false,
    val challengeId: String? = null,
    val method: String? = null,
    val passwordExpired: Boolean = false,
    val resetToken: String? = null,
)
