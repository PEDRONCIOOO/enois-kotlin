package br.com.enois.feature.feed.data.repository

import br.com.enois.feature.feed.data.api.FeedApi
import br.com.enois.feature.feed.data.dto.CommentRequest
import br.com.enois.feature.feed.data.dto.PublishPostRequest
import br.com.enois.feature.feed.data.dto.ReactionRequest
import br.com.enois.feature.feed.data.dto.ReactionsListDto
import br.com.enois.feature.feed.data.mapper.toDomain
import br.com.enois.feature.feed.data.mapper.toPosts
import br.com.enois.feature.feed.domain.model.Comment
import br.com.enois.feature.feed.domain.model.CommentsPage
import br.com.enois.feature.feed.domain.model.FeedPage
import br.com.enois.feature.feed.domain.model.Post
import br.com.enois.feature.feed.domain.repository.FeedRepository
import javax.inject.Inject

class FeedRepositoryImpl @Inject constructor(
    private val api: FeedApi,
) : FeedRepository {

    override suspend fun getFeed(cursor: String?, limit: Int, tab: String): FeedPage {
        val response = api.getFeed(cursor, limit, tab)
        return FeedPage(posts = response.toPosts(), nextCursor = response.nextCursor)
    }

    override suspend fun getPost(postId: String): Post = api.getPost(postId).toDomain()

    override suspend fun createPost(type: String, content: String, topic: String?): Post =
        api.createPost(PublishPostRequest(type = type, content = content, topic = topic)).toDomain()

    override suspend fun deletePost(postId: String) = api.deletePost(postId)

    override suspend fun getComments(postId: String, cursor: String?): CommentsPage {
        val response = api.getComments(postId, cursor)
        return CommentsPage(
            comments = response.items.map { it.toDomain() },
            nextCursor = response.nextCursor,
        )
    }

    override suspend fun addComment(postId: String, content: String, parentId: String?): Comment =
        api.addComment(postId, CommentRequest(content = content, parentCommentId = parentId)).toDomain()

    override suspend fun reactToPost(postId: String, reactionType: String) =
        api.reactToPost(postId, ReactionRequest(type = reactionType))

    override suspend fun removeReaction(postId: String) = api.removeReaction(postId)

    override suspend fun savePost(postId: String) = api.savePost(postId)

    override suspend fun unsavePost(postId: String) = api.unsavePost(postId)

    override suspend fun getReactions(postId: String): ReactionsListDto = api.getReactions(postId)
}
