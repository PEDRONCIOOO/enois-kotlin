package br.com.enois.feature.feed.ui.feed.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.enois.core.ui.EnoisPill
import br.com.enois.core.ui.EnoisTextButton
import br.com.enois.feature.feed.domain.model.PostType

@Composable
fun PostContent(
    content: String,
    postType: PostType,
    compact: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        val showBadge = postType != PostType.UNKNOWN && postType != PostType.INSIGHT

        if (showBadge) {
            EnoisPill(
                label = postType.label,
                selected = false,
                onClick = {},
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (compact) {
            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 8,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        if (compact && content.length > 400) {
            EnoisTextButton(
                text = "Ler mais",
                onClick = {},
            )
        }
    }
}
