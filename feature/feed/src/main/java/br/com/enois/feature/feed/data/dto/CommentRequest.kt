package br.com.enois.feature.feed.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class CommentRequest(
    val content: String,
    val parentCommentId: String? = null,
    val mediaIds: List<String> = emptyList(),
    val mentionedUserIds: List<String> = emptyList(),
)
