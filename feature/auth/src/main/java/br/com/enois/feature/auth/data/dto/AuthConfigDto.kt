package br.com.enois.feature.auth.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class AuthConfigDto(
    val captchaMode: String = "NONE",
    val turnstileSiteKey: String? = null,
    val googleLoginEnabled: Boolean = false,
)
