package br.com.enois.feature.feed.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class PostDto(
    val id: String,
    val type: String? = null,
    val content: String? = null,
    val authorId: String,
    val authorName: String,
    val authorUsername: String? = null,
    val authorAvatar: String? = null,
    val authorHeadline: String? = null,
    val createdAt: String,
    val editedAt: String? = null,
    val mediaIds: List<String> = emptyList(),
    val media: List<MediaDto> = emptyList(),
    val counters: CountersDto = CountersDto(),
    val reactionSummary: Map<String, Long> = emptyMap(),
    val currentUserReaction: String? = null,
    val topic: String? = null,
    val tags: List<String> = emptyList(),
    val communityId: String? = null,
    val mediaSpoiler: Boolean = false,
    val pinned: Boolean = false,
    val currentUserReposted: Boolean = false,
)

@Serializable
data class MediaDto(
    val id: String,
    val cdnUrl: String,
    val mimeType: String? = null,
    val width: Int? = null,
    val height: Int? = null,
)

@Serializable
data class CountersDto(
    val reactions: Long = 0,
    val comments: Long = 0,
    val saves: Long = 0,
    val shares: Long = 0,
    val reposts: Long = 0,
)
