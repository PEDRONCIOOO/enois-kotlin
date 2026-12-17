package br.com.enois.feature.feed.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import br.com.enois.core.ui.LoadingScreen
import br.com.enois.feature.feed.ui.detail.components.CommentComposer
import br.com.enois.feature.feed.ui.detail.components.CommentsList
import br.com.enois.feature.feed.ui.feed.components.PostCard
import br.com.enois.feature.feed.ui.reactions.ReactionPicker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    postId: String,
    onBackClick: () -> Unit,
    onAuthorClick: (String) -> Unit,
    viewModel: PostDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    var showReactionPicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Publicação") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            if (state.isLoading) {
                LoadingScreen()
            } else {
                state.post?.let { post ->
                    PostCard(
                        post = post,
                        compact = false,
                        onPostClick = {},
                        onReactClick = { showReactionPicker = true },
                        onCommentClick = {},
                        onShareClick = {},
                        onSaveClick = {},
                        onAuthorClick = { onAuthorClick(post.authorId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                CommentComposer(
                    text = state.commentText,
                    onTextChanged = viewModel::onCommentTextChanged,
                    onSend = viewModel::submitComment,
                    isSending = state.isSendingComment,
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                Spacer(modifier = Modifier.height(8.dp))

                if (state.comments.isNotEmpty()) {
                    CommentsList(
                        comments = state.comments,
                        isLoadingMore = state.isLoadingMoreComments,
                        hasMore = state.hasMoreComments,
                        onLoadMore = viewModel::loadMoreComments,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    )
                } else if (!state.isLoading) {
                    Text(
                        text = "Nenhum comentário ainda",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                            .align(Alignment.CenterHorizontally),
                    )
                }
            }
        }
    }

    if (showReactionPicker) {
        ReactionPicker(
            currentReaction = state.post?.currentUserReaction,
            onReact = { type -> viewModel.toggleReaction(type) },
            onRemoveReaction = {
                state.post?.currentUserReaction?.let { viewModel.toggleReaction(it) }
            },
            onDismiss = { showReactionPicker = false },
        )
    }
}
