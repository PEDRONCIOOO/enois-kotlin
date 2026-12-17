package br.com.enois.feature.feed.ui.composer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.enois.feature.feed.domain.model.PostType
import br.com.enois.feature.feed.domain.usecase.CreatePostUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ComposerState(
    val content: String = "",
    val selectedType: PostType = PostType.INSIGHT,
    val isPublishing: Boolean = false,
    val error: String? = null,
    val published: Boolean = false,
)

@HiltViewModel
class PostComposerViewModel @Inject constructor(
    private val createPost: CreatePostUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ComposerState())
    val state: StateFlow<ComposerState> = _state

    fun onContentChanged(text: String) {
        _state.update { it.copy(content = text, error = null) }
    }

    fun onTypeSelected(type: PostType) {
        _state.update { it.copy(selectedType = type) }
    }

    fun publish() {
        val current = _state.value
        if (current.content.isBlank() || current.isPublishing) return
        viewModelScope.launch {
            _state.update { it.copy(isPublishing = true, error = null) }
            try {
                createPost(type = current.selectedType.name, content = current.content.trim())
                _state.update { it.copy(isPublishing = false, published = true) }
            } catch (e: Exception) {
                _state.update { it.copy(isPublishing = false, error = e.message ?: "Erro ao publicar") }
            }
        }
    }
}
