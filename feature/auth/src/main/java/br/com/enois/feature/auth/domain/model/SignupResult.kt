package br.com.enois.feature.auth.domain.model

data class SignupResult(
    val email: String,
    val verificationRequired: Boolean,
)
