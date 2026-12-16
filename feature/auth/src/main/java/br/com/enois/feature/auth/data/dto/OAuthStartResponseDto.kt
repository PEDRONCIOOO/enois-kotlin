package br.com.enois.feature.auth.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class OAuthStartResponseDto(
    val provider: String,
    val state: String,
    val authorizationUrl: String,
)
