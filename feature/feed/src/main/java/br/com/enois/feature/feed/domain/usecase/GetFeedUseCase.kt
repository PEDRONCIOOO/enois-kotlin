package br.com.enois.feature.feed.domain.usecase

import br.com.enois.feature.feed.domain.model.FeedPage
import br.com.enois.feature.feed.domain.model.FeedTab
import br.com.enois.feature.feed.domain.repository.FeedRepository
import javax.inject.Inject

class GetFeedUseCase @Inject constructor(
    private val repository: FeedRepository,
) {
    suspend operator fun invoke(cursor: String? = null, tab: FeedTab = FeedTab.FOR_YOU): FeedPage =
        repository.getFeed(cursor = cursor, tab = tab.apiValue)
}
