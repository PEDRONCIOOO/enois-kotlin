package br.com.enois.feature.auth.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class TwoFactorVerifyRequest(
    val challengeId: String,
    val code: String,
)
