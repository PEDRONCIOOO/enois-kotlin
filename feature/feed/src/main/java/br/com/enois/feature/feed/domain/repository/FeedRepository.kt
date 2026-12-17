package br.com.enois.feature.feed.domain.repository

import br.com.enois.feature.feed.domain.model.Comment
import br.com.enois.feature.feed.domain.model.CommentsPage
import br.com.enois.feature.feed.domain.model.FeedPage
import br.com.enois.feature.feed.data.dto.ReactionsListDto
import br.com.enois.feature.feed.domain.model.Post

interface FeedRepository {
    suspend fun getFeed(cursor: String? = null, limit: Int = 20, tab: String = "FOR_YOU"): FeedPage
    suspend fun getPost(postId: String): Post
    suspend fun createPost(type: String, content: String, topic: String?): Post
    suspend fun deletePost(postId: String)
    suspend fun getComments(postId: String, cursor: String? = null): CommentsPage
    suspend fun addComment(postId: String, content: String, parentId: String? = null): Comment
    suspend fun reactToPost(postId: String, reactionType: String)
    suspend fun removeReaction(postId: String)
    suspend fun savePost(postId: String)
    suspend fun unsavePost(postId: String)
    suspend fun getReactions(postId: String): ReactionsListDto
}
