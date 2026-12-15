package br.com.enois.core.common

import kotlinx.serialization.Serializable

@Serializable
data class PageResponse<T>(
    val items: List<T>,
    val nextCursor: String? = null,
    val totalCount: Int? = null,
)
