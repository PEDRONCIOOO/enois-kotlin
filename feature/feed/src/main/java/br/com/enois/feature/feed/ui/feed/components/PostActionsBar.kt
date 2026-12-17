package br.com.enois.feature.feed.ui.feed.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.enois.feature.feed.domain.model.ReactionType

@Composable
fun PostActionsBar(
    currentReaction: String?,
    commentCount: Long,
    onReactClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reactionEmoji = currentReaction?.let { name ->
        ReactionType.entries.find { it.name == name }?.emoji
    }

    Row(
        modifier = modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // React
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = onReactClick, modifier = Modifier.size(36.dp)) {
                if (reactionEmoji != null) {
                    Text(
                        text = reactionEmoji,
                        style = MaterialTheme.typography.titleMedium,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = "Reagir",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Comment
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = onCommentClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Comentar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (commentCount > 0) {
                Text(
                    text = "$commentCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Share
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = onShareClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Compartilhar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Save
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = onSaveClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Outlined.BookmarkBorder,
                    contentDescription = "Salvar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
