package br.com.enois.feature.feed.navigation

import kotlinx.serialization.Serializable

@Serializable data object FeedRoute
@Serializable data class PostDetailRoute(val postId: String)
