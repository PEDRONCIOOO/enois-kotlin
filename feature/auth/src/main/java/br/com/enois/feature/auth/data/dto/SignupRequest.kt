package br.com.enois.feature.auth.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class SignupRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String = "MEMBER",
    val acceptedTerms: Boolean = true,
    val birthDate: String? = null,
    val challengeId: String? = null,
    val challengeAnswer: String? = null,
)
