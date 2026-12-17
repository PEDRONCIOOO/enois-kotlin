package br.com.enois.feature.feed.domain.usecase

import br.com.enois.feature.feed.domain.repository.FeedRepository
import javax.inject.Inject

class SavePostUseCase @Inject constructor(
    private val repository: FeedRepository,
) {
    suspend operator fun invoke(postId: String, save: Boolean) {
        if (save) repository.savePost(postId) else repository.unsavePost(postId)
    }
}
