package br.com.enois.feature.feed.ui.feed.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import br.com.enois.feature.feed.domain.model.ReactionType

@Composable
fun ReactionSummary(
    reactionSummary: Map<String, Long>,
    reactionCount: Long,
    commentCount: Long,
    saveCount: Long,
    onReactionsClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (reactionCount == 0L && commentCount == 0L && saveCount == 0L) return

    val topEmojis = reactionSummary.entries
        .sortedByDescending { it.value }
        .take(3)
        .mapNotNull { entry ->
            ReactionType.entries.find { it.name == entry.key }?.emoji
        }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = if (onReactionsClick != null && reactionCount > 0) Modifier.clickable(onClick = onReactionsClick) else Modifier,
        ) {
            topEmojis.forEachIndexed { index, emoji ->
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .offset(x = (-4 * index).dp)
                        .zIndex((topEmojis.size - index).toFloat())
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = emoji, style = MaterialTheme.typography.labelSmall)
                }
            }
            if (reactionCount > 0) {
                Text(
                    text = if (topEmojis.isEmpty()) "$reactionCount reações" else "$reactionCount",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = if (topEmojis.isNotEmpty()) Modifier.offset(x = (-4 * topEmojis.size).dp) else Modifier,
                )
            }
        }

        val parts = buildList {
            if (commentCount > 0) add("$commentCount coment\u00E1rios")
            if (saveCount > 0) add("$saveCount salvos")
        }
        if (parts.isNotEmpty()) {
            Text(
                text = parts.joinToString(" \u00B7 "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
