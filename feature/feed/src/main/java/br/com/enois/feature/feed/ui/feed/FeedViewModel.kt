package br.com.enois.feature.feed.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.enois.feature.feed.domain.model.FeedTab
import br.com.enois.feature.feed.domain.model.Post
import br.com.enois.feature.feed.data.dto.ReactionsListDto
import br.com.enois.feature.feed.domain.repository.FeedRepository
import br.com.enois.feature.feed.domain.usecase.GetFeedUseCase
import br.com.enois.feature.feed.domain.usecase.ReactToPostUseCase
import br.com.enois.feature.feed.domain.usecase.SavePostUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val getFeed: GetFeedUseCase,
    private val reactToPost: ReactToPostUseCase,
    private val savePost: SavePostUseCase,
    private val repository: FeedRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(FeedUiState())
    val state: StateFlow<FeedUiState> = _state

    private val _reactionsData = MutableStateFlow<ReactionsListDto?>(null)
    val reactionsData: StateFlow<ReactionsListDto?> = _reactionsData

    private val _reactionsLoading = MutableStateFlow(false)
    val reactionsLoading: StateFlow<Boolean> = _reactionsLoading

    fun fetchReactions(postId: String) {
        viewModelScope.launch {
            _reactionsLoading.value = true
            _reactionsData.value = null
            try {
                _reactionsData.value = repository.getReactions(postId)
            } catch (_: Exception) {
                _reactionsData.value = null
            } finally {
                _reactionsLoading.value = false
            }
        }
    }

    fun clearReactions() {
        _reactionsData.value = null
    }

    init {
        loadFeed()
    }

    fun loadFeed() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val page = getFeed(cursor = null, tab = _state.value.tab)
                _state.update {
                    it.copy(
                        posts = page.posts,
                        nextCursor = page.nextCursor,
                        hasMore = page.nextCursor != null,
                        isLoading = false,
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Erro ao carregar feed", isLoading = false) }
            }
        }
    }

    fun loadMore() {
        val current = _state.value
        if (!current.hasMore || current.isLoadingMore) return
        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }
            try {
                val page = getFeed(cursor = current.nextCursor, tab = current.tab)
                _state.update {
                    it.copy(
                        posts = it.posts + page.posts,
                        nextCursor = page.nextCursor,
                        hasMore = page.nextCursor != null,
                        isLoadingMore = false,
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoadingMore = false) }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true, error = null) }
            try {
                val page = getFeed(cursor = null, tab = _state.value.tab)
                _state.update {
                    it.copy(
                        posts = page.posts,
                        nextCursor = page.nextCursor,
                        hasMore = page.nextCursor != null,
                        isRefreshing = false,
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun changeTab(tab: FeedTab) {
        _state.update { it.copy(tab = tab, posts = emptyList(), nextCursor = null, hasMore = true) }
        loadFeed()
    }

    fun toggleReaction(postId: String, reactionType: String) {
        val post = _state.value.posts.find { it.id == postId } ?: return
        val removing = post.currentUserReaction == reactionType

        // Optimistic update
        if (removing) {
            updatePost(postId) {
                it.copy(
                    currentUserReaction = null,
                    reactionCount = (it.reactionCount - 1).coerceAtLeast(0),
                )
            }
        } else {
            val wasReacted = post.currentUserReaction != null
            updatePost(postId) {
                it.copy(
                    currentUserReaction = reactionType,
                    reactionCount = if (wasReacted) it.reactionCount else it.reactionCount + 1,
                )
            }
        }

        viewModelScope.launch {
            try {
                reactToPost(postId = postId, reactionType = if (removing) null else reactionType, remove = removing)
            } catch (_: Exception) {
                // Revert on failure
                updatePost(postId) { post }
            }
        }
    }

    fun toggleSave(postId: String) {
        val post = _state.value.posts.find { it.id == postId } ?: return
        // Optimistic update: increment save count
        updatePost(postId) {
            it.copy(saveCount = it.saveCount + 1)
        }
        viewModelScope.launch {
            try {
                savePost(postId = postId, save = true)
            } catch (_: Exception) {
                updatePost(postId) { post }
            }
        }
    }

    private fun updatePost(postId: String, transform: (Post) -> Post) {
        _state.update { state ->
            state.copy(posts = state.posts.map { if (it.id == postId) transform(it) else it })
        }
    }
}
