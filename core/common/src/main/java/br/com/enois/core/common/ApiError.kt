package br.com.enois.core.common

import kotlinx.serialization.Serializable

@Serializable
data class ApiError(
    val status: Int,
    val code: String? = null,
    val message: String? = null,
    val path: String? = null,
)
