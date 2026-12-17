package br.com.enois.feature.feed.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class CommentDto(
    val id: String,
    val postId: String,
    val content: String,
    val authorId: String,
    val authorName: String,
    val authorUsername: String? = null,
    val authorAvatar: String? = null,
    val parentCommentId: String? = null,
    val createdAt: String,
    val editedAt: String? = null,
    val mediaIds: List<String> = emptyList(),
    val reactionCount: Long = 0,
    val currentUserReaction: String? = null,
    val pinned: Boolean = false,
    val accepted: Boolean = false,
)
