package br.com.enois.feature.feed.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class PublishPostRequest(
    val type: String = "INSIGHT",
    val content: String,
    val topic: String? = null,
    val tags: List<String> = emptyList(),
    val mediaIds: List<String> = emptyList(),
    val mentionedUserIds: List<String> = emptyList(),
    val mediaSpoiler: Boolean = false,
)
