package br.com.enois.feature.feed.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class FeedResponseDto(
    val items: List<PostDto>,
    val nextCursor: String? = null,
)

@Serializable
data class CommentsPageDto(
    val items: List<CommentDto>,
    val nextCursor: String? = null,
)
