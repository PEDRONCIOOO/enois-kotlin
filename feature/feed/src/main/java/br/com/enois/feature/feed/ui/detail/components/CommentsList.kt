package br.com.enois.feature.feed.ui.detail.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.enois.core.ui.EnoisTextButton
import br.com.enois.feature.feed.domain.model.Comment

@Composable
fun CommentsList(
    comments: List<Comment>,
    isLoadingMore: Boolean,
    hasMore: Boolean,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        comments.forEach { comment ->
            CommentItem(
                comment = comment,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            )
            HorizontalDivider()
        }

        if (isLoadingMore) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else if (hasMore) {
            EnoisTextButton(
                text = "Carregar mais",
                onClick = onLoadMore,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}
