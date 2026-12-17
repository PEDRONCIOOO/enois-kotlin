package br.com.enois.feature.feed.domain.usecase

import br.com.enois.feature.feed.domain.model.Post
import br.com.enois.feature.feed.domain.repository.FeedRepository
import javax.inject.Inject

class GetPostUseCase @Inject constructor(
    private val repository: FeedRepository,
) {
    suspend operator fun invoke(postId: String): Post = repository.getPost(postId)
}
