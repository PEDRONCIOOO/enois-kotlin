package br.com.enois.feature.feed.domain.model

data class Post(
    val id: String,
    val type: PostType,
    val content: String,
    val authorId: String,
    val authorName: String,
    val authorUsername: String?,
    val authorAvatar: String?,
    val authorHeadline: String?,
    val createdAt: String,
    val editedAt: String?,
    val media: List<Media>,
    val reactionCount: Long,
    val commentCount: Long,
    val saveCount: Long,
    val shareCount: Long,
    val reactionSummary: Map<String, Long>,
    val currentUserReaction: String?,
    val topic: String?,
    val tags: List<String>,
    val pinned: Boolean,
)

data class Media(
    val id: String,
    val url: String,
    val mimeType: String?,
    val width: Int?,
    val height: Int?,
)
