package br.com.enois.feature.feed.domain.usecase

import br.com.enois.feature.feed.domain.model.Comment
import br.com.enois.feature.feed.domain.repository.FeedRepository
import javax.inject.Inject

class AddCommentUseCase @Inject constructor(
    private val repository: FeedRepository,
) {
    suspend operator fun invoke(postId: String, content: String): Comment =
        repository.addComment(postId, content)
}
