package br.com.enois.feature.feed.ui.feed

import br.com.enois.feature.feed.domain.model.FeedTab
import br.com.enois.feature.feed.domain.model.Post

data class FeedUiState(
    val posts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val tab: FeedTab = FeedTab.FOR_YOU,
    val nextCursor: String? = null,
    val hasMore: Boolean = true,
)
