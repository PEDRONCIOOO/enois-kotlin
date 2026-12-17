package br.com.enois.feature.feed.domain.model

data class Comment(
    val id: String,
    val postId: String,
    val content: String,
    val authorId: String,
    val authorName: String,
    val authorUsername: String?,
    val authorAvatar: String?,
    val parentCommentId: String?,
    val createdAt: String,
    val reactionCount: Long,
    val pinned: Boolean,
    val accepted: Boolean,
)
