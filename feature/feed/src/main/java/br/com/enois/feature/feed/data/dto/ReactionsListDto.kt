package br.com.enois.feature.feed.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ReactionsListDto(
    val postId: String? = null,
    val summary: Map<String, Long> = emptyMap(),
    val reactions: List<ReactionUserDto> = emptyList(),
)

@Serializable
data class ReactionUserDto(
    val userId: String,
    val type: String,
    val userName: String? = null,
    val userAvatar: String? = null,
    val userUsername: String? = null,
    val createdAt: String? = null,
)
