package br.com.enois.feature.feed.domain.usecase

import br.com.enois.feature.feed.domain.model.CommentsPage
import br.com.enois.feature.feed.domain.repository.FeedRepository
import javax.inject.Inject

class GetCommentsUseCase @Inject constructor(
    private val repository: FeedRepository,
) {
    suspend operator fun invoke(postId: String, cursor: String? = null): CommentsPage =
        repository.getComments(postId, cursor)
}
