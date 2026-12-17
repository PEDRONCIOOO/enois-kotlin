package br.com.enois.feature.feed.data.api

import br.com.enois.feature.feed.data.dto.CommentDto
import br.com.enois.feature.feed.data.dto.CommentRequest
import br.com.enois.feature.feed.data.dto.CommentsPageDto
import br.com.enois.feature.feed.data.dto.FeedResponseDto
import br.com.enois.feature.feed.data.dto.PostDto
import br.com.enois.feature.feed.data.dto.PublishPostRequest
import br.com.enois.feature.feed.data.dto.ReactionRequest
import br.com.enois.feature.feed.data.dto.ReactionsListDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FeedApi {
    @GET("feed")
    suspend fun getFeed(
        @Query("cursor") cursor: String? = null,
        @Query("limit") limit: Int = 20,
        @Query("tab") tab: String = "FOR_YOU",
    ): FeedResponseDto

    @GET("feed/posts/{postId}")
    suspend fun getPost(@Path("postId") postId: String): PostDto

    @POST("feed/posts")
    suspend fun createPost(@Body request: PublishPostRequest): PostDto

    @DELETE("feed/posts/{postId}")
    suspend fun deletePost(@Path("postId") postId: String)

    @GET("feed/posts/{postId}/comments")
    suspend fun getComments(
        @Path("postId") postId: String,
        @Query("cursor") cursor: String? = null,
        @Query("limit") limit: Int = 20,
    ): CommentsPageDto

    @POST("feed/posts/{postId}/comments")
    suspend fun addComment(
        @Path("postId") postId: String,
        @Body request: CommentRequest,
    ): CommentDto

    @POST("feed/posts/{postId}/reactions")
    suspend fun reactToPost(@Path("postId") postId: String, @Body request: ReactionRequest)

    @DELETE("feed/posts/{postId}/reactions")
    suspend fun removeReaction(@Path("postId") postId: String)

    @GET("feed/posts/{postId}/reactions")
    suspend fun getReactions(@Path("postId") postId: String): ReactionsListDto

    @POST("feed/posts/{postId}/saves")
    suspend fun savePost(@Path("postId") postId: String)

    @DELETE("feed/posts/{postId}/saves")
    suspend fun unsavePost(@Path("postId") postId: String)

    @GET("feed/saved")
    suspend fun getSavedPosts(
        @Query("cursor") cursor: String? = null,
        @Query("limit") limit: Int = 20,
    ): FeedResponseDto
}
