package br.com.enois.feature.feed.domain.model

data class FeedPage(val posts: List<Post>, val nextCursor: String?)

data class CommentsPage(val comments: List<Comment>, val nextCursor: String?)
