package br.com.enois.feature.feed.ui.feed.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.enois.core.ui.EnoisCard
import br.com.enois.feature.feed.domain.model.Post

@Composable
fun PostCard(
    post: Post,
    compact: Boolean = true,
    onPostClick: () -> Unit,
    onReactClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    onAuthorClick: () -> Unit,
    onShowReactions: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    EnoisCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onPostClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            PostAuthorRow(
                authorName = post.authorName,
                authorUsername = post.authorUsername,
                authorAvatar = post.authorAvatar,
                authorHeadline = post.authorHeadline,
                createdAt = post.createdAt,
                editedAt = post.editedAt,
                onAuthorClick = onAuthorClick,
            )

            Spacer(modifier = Modifier.height(12.dp))

            PostContent(
                content = post.content,
                postType = post.type,
                compact = compact,
            )

            if (post.media.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                MediaGrid(media = post.media)
            }

            Spacer(modifier = Modifier.height(12.dp))

            ReactionSummary(
                reactionSummary = post.reactionSummary,
                reactionCount = post.reactionCount,
                commentCount = post.commentCount,
                saveCount = post.saveCount,
                onReactionsClick = onShowReactions,
            )

            Spacer(modifier = Modifier.height(8.dp))

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            )

            PostActionsBar(
                currentReaction = post.currentUserReaction,
                commentCount = post.commentCount,
                onReactClick = onReactClick,
                onCommentClick = onCommentClick,
                onShareClick = onShareClick,
                onSaveClick = onSaveClick,
            )
        }
    }
}
