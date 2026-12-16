package br.com.enois.feature.auth.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ResetPasswordRequest(
    val token: String,
    val password: String,
)
