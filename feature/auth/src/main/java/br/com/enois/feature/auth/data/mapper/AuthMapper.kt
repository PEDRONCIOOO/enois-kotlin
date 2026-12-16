package br.com.enois.feature.auth.data.mapper

import br.com.enois.feature.auth.data.dto.AuthResponseDto
import br.com.enois.feature.auth.data.dto.AuthUserDto
import br.com.enois.feature.auth.domain.model.AuthSession
import br.com.enois.feature.auth.domain.model.AuthUser
import br.com.enois.feature.auth.domain.model.LoginResult

fun AuthUserDto.toDomain(): AuthUser = AuthUser(
    id = id,
    username = username,
    name = name,
    headline = headline,
    email = email,
    emailVerified = emailVerified,
    twoFactorEnabled = twoFactorEnabled,
    onboardingCompleted = onboardingCompleted,
)

fun AuthResponseDto.toSession(): AuthSession = AuthSession(
    user = requireNotNull(user) { "AuthResponseDto.user must not be null for a session" }.toDomain(),
    expiresAt = expiresAt,
    accessScope = accessScope ?: "full",
)

fun AuthResponseDto.toLoginResult(): LoginResult = when {
    twoFactorRequired -> LoginResult.TwoFactorRequired(
        challengeId = requireNotNull(challengeId) { "challengeId missing in 2FA response" },
        method = method,
    )
    passwordExpired -> LoginResult.PasswordExpired(
        resetToken = requireNotNull(resetToken) { "resetToken missing in passwordExpired response" },
    )
    else -> LoginResult.Success(toSession())
}
