package br.com.enois.feature.auth.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class SignupChallengeDto(
    val id: String,
    val equation: String,
)
