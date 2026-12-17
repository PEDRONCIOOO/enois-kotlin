package br.com.enois.feature.feed.domain.usecase

import br.com.enois.feature.feed.domain.repository.FeedRepository
import javax.inject.Inject

class ReactToPostUseCase @Inject constructor(
    private val repository: FeedRepository,
) {
    suspend operator fun invoke(postId: String, reactionType: String? = null, remove: Boolean = false) {
        if (remove) {
            repository.removeReaction(postId)
        } else if (reactionType != null) {
            repository.reactToPost(postId, reactionType)
        }
    }
}
