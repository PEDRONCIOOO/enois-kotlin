package br.com.enois.feature.feed.ui.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.enois.core.ui.EnoisButton
import br.com.enois.core.ui.LoadingScreen
import br.com.enois.feature.feed.ui.feed.components.ComposerLauncher
import br.com.enois.feature.feed.ui.feed.components.FeedTabBar
import br.com.enois.feature.feed.ui.feed.components.PostCard
import br.com.enois.feature.feed.ui.reactions.ReactionPicker
import br.com.enois.feature.feed.ui.reactions.ReactionsDialog

@Composable
fun FeedScreen(
    onPostClick: (String) -> Unit,
    onComposerClick: () -> Unit,
    onAuthorClick: (String) -> Unit,
    viewModel: FeedViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lazyListState = rememberLazyListState()
    var reactionPickerPostId by remember { mutableStateOf<String?>(null) }
    var reactionsDialogPostId by remember { mutableStateOf<String?>(null) }
    val reactionsData by viewModel.reactionsData.collectAsStateWithLifecycle()
    val reactionsLoading by viewModel.reactionsLoading.collectAsStateWithLifecycle()

    // Load more trigger
    LaunchedEffect(lazyListState) {
        snapshotFlow {
            val layoutInfo = lazyListState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= totalItems - 3
        }.collect { nearEnd ->
            if (nearEnd) viewModel.loadMore()
        }
    }

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { viewModel.refresh() },
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = WindowInsets.statusBars.asPaddingValues(),
        ) {
            item { Spacer(Modifier.height(8.dp)) }

            item { FeedTabBar(state.tab, viewModel::changeTab) }

            item {
                ComposerLauncher(
                    onComposerClick = onComposerClick,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            item { Spacer(Modifier.height(8.dp)) }

            if (state.isLoading && state.posts.isEmpty()) {
                item {
                    LoadingScreen(modifier = Modifier.fillParentMaxSize())
                }
            } else if (state.error != null && state.posts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillParentMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = state.error ?: "Erro desconhecido",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Spacer(Modifier.height(16.dp))
                        EnoisButton(text = "Tentar novamente", onClick = { viewModel.loadFeed() })
                        Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                items(state.posts, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        onPostClick = { onPostClick(post.id) },
                        onReactClick = { reactionPickerPostId = post.id },
                        onCommentClick = { onPostClick(post.id) },
                        onShareClick = { /* TODO */ },
                        onSaveClick = { viewModel.toggleSave(post.id) },
                        onAuthorClick = { onAuthorClick(post.authorId) },
                        onShowReactions = {
                            reactionsDialogPostId = post.id
                            viewModel.fetchReactions(post.id)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
            }

            if (state.isLoadingMore) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }

    // Reactions list dialog ("Quem reagiu")
    if (reactionsDialogPostId != null) {
        ReactionsDialog(
            reactionsData = reactionsData,
            isLoading = reactionsLoading,
            currentUserId = null,
            onDismiss = {
                reactionsDialogPostId = null
                viewModel.clearReactions()
            },
        )
    }

    // Reaction picker dialog
    reactionPickerPostId?.let { postId ->
        val post = state.posts.find { it.id == postId }
        ReactionPicker(
            currentReaction = post?.currentUserReaction,
            onReact = { type -> viewModel.toggleReaction(postId, type) },
            onRemoveReaction = {
                post?.currentUserReaction?.let { viewModel.toggleReaction(postId, it) }
            },
            onDismiss = { reactionPickerPostId = null },
        )
    }
}
