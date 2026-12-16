package br.com.enois.feature.auth.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class SignupResponseDto(
    val email: String,
    val verificationRequired: Boolean = true,
    val emailSent: Boolean = true,
)
