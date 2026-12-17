package br.com.enois.feature.feed.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.enois.feature.feed.domain.model.Comment
import br.com.enois.feature.feed.domain.model.Post
import br.com.enois.feature.feed.domain.usecase.AddCommentUseCase
import br.com.enois.feature.feed.domain.usecase.GetCommentsUseCase
import br.com.enois.feature.feed.domain.usecase.GetPostUseCase
import br.com.enois.feature.feed.domain.usecase.ReactToPostUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PostDetailState(
    val post: Post? = null,
    val comments: List<Comment> = emptyList(),
    val isLoading: Boolean = true,
    val commentText: String = "",
    val isSendingComment: Boolean = false,
    val isLoadingMoreComments: Boolean = false,
    val commentsCursor: String? = null,
    val hasMoreComments: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class PostDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPost: GetPostUseCase,
    private val getComments: GetCommentsUseCase,
    private val addComment: AddCommentUseCase,
    private val reactToPost: ReactToPostUseCase,
) : ViewModel() {

    private val postId: String = checkNotNull(savedStateHandle["postId"])

    private val _state = MutableStateFlow(PostDetailState())
    val state: StateFlow<PostDetailState> = _state

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val post = getPost(postId)
                val commentsPage = getComments(postId, cursor = null)
                _state.update {
                    it.copy(
                        post = post,
                        comments = commentsPage.comments,
                        commentsCursor = commentsPage.nextCursor,
                        hasMoreComments = commentsPage.nextCursor != null,
                        isLoading = false,
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Erro ao carregar publicação", isLoading = false) }
            }
        }
    }

    fun loadMoreComments() {
        val current = _state.value
        if (!current.hasMoreComments || current.isLoadingMoreComments) return
        viewModelScope.launch {
            _state.update { it.copy(isLoadingMoreComments = true) }
            try {
                val page = getComments(postId, cursor = current.commentsCursor)
                _state.update {
                    it.copy(
                        comments = it.comments + page.comments,
                        commentsCursor = page.nextCursor,
                        hasMoreComments = page.nextCursor != null,
                        isLoadingMoreComments = false,
                    )
                }
            } catch (_: Exception) {
                _state.update { it.copy(isLoadingMoreComments = false) }
            }
        }
    }

    fun onCommentTextChanged(text: String) {
        _state.update { it.copy(commentText = text) }
    }

    fun submitComment() {
        val text = _state.value.commentText.trim()
        if (text.isBlank() || _state.value.isSendingComment) return
        viewModelScope.launch {
            _state.update { it.copy(isSendingComment = true) }
            try {
                val comment = addComment(postId, text)
                _state.update {
                    it.copy(
                        comments = listOf(comment) + it.comments,
                        commentText = "",
                        isSendingComment = false,
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(isSendingComment = false, error = e.message ?: "Erro ao enviar comentário") }
            }
        }
    }

    fun toggleReaction(reactionType: String) {
        val post = _state.value.post ?: return
        val removing = post.currentUserReaction == reactionType
        if (removing) {
            _state.update {
                it.copy(
                    post = post.copy(
                        currentUserReaction = null,
                        reactionCount = (post.reactionCount - 1).coerceAtLeast(0),
                    )
                )
            }
        } else {
            val wasReacted = post.currentUserReaction != null
            _state.update {
                it.copy(
                    post = post.copy(
                        currentUserReaction = reactionType,
                        reactionCount = if (wasReacted) post.reactionCount else post.reactionCount + 1,
                    )
                )
            }
        }
        viewModelScope.launch {
            try {
                reactToPost(postId = postId, reactionType = if (removing) null else reactionType, remove = removing)
            } catch (_: Exception) {
                _state.update { it.copy(post = post) }
            }
        }
    }
}
