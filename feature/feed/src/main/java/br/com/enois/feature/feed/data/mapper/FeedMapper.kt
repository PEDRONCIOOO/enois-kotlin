package br.com.enois.feature.feed.data.mapper

import br.com.enois.feature.feed.data.dto.CommentDto
import br.com.enois.feature.feed.data.dto.FeedResponseDto
import br.com.enois.feature.feed.data.dto.PostDto
import br.com.enois.feature.feed.domain.model.Comment
import br.com.enois.feature.feed.domain.model.CommentsPage
import br.com.enois.feature.feed.domain.model.FeedPage
import br.com.enois.feature.feed.domain.model.Media
import br.com.enois.feature.feed.domain.model.Post
import br.com.enois.feature.feed.domain.model.PostType

fun PostDto.toDomain(): Post = Post(
    id = id,
    type = PostType.from(type),
    content = content.orEmpty(),
    authorId = authorId,
    authorName = authorName,
    authorUsername = authorUsername,
    authorAvatar = authorAvatar,
    authorHeadline = authorHeadline,
    createdAt = createdAt,
    editedAt = editedAt,
    media = media.map { Media(it.id, it.cdnUrl, it.mimeType, it.width, it.height) },
    reactionCount = counters.reactions,
    commentCount = counters.comments,
    saveCount = counters.saves,
    shareCount = counters.shares,
    reactionSummary = reactionSummary,
    currentUserReaction = currentUserReaction,
    topic = topic,
    tags = tags,
    pinned = pinned,
)

fun CommentDto.toDomain(): Comment = Comment(
    id = id,
    postId = postId,
    content = content,
    authorId = authorId,
    authorName = authorName,
    authorUsername = authorUsername,
    authorAvatar = authorAvatar,
    parentCommentId = parentCommentId,
    createdAt = createdAt,
    reactionCount = reactionCount,
    pinned = pinned,
    accepted = accepted,
)

fun FeedResponseDto.toPosts(): List<Post> = items.map { it.toDomain() }
