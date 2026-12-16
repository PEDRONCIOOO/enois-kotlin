package br.com.enois.feature.auth.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class StatusResponseDto(
    val status: String,
)
