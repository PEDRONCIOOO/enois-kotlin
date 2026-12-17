package br.com.enois.feature.feed.domain.usecase

import br.com.enois.feature.feed.domain.model.Post
import br.com.enois.feature.feed.domain.repository.FeedRepository
import javax.inject.Inject

class CreatePostUseCase @Inject constructor(
    private val repository: FeedRepository,
) {
    suspend operator fun invoke(type: String, content: String, topic: String? = null): Post =
        repository.createPost(type, content, topic)
}
