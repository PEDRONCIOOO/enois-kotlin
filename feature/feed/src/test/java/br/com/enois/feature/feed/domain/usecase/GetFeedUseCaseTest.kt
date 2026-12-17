package br.com.enois.feature.feed.domain.usecase

import br.com.enois.feature.feed.domain.model.FeedPage
import br.com.enois.feature.feed.domain.model.FeedTab
import br.com.enois.feature.feed.domain.model.Post
import br.com.enois.feature.feed.domain.model.PostType
import br.com.enois.feature.feed.domain.repository.FeedRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GetFeedUseCaseTest {

    private val repository = mockk<FeedRepository>()
    private val useCase = GetFeedUseCase(repository)

    @Test
    fun `returns feed page with posts`() = runTest {
        val page = FeedPage(posts = listOf(testPost()), nextCursor = "cursor_2")
        coEvery { repository.getFeed(any(), any(), any()) } returns page
        val result = useCase(cursor = null, tab = FeedTab.FOR_YOU)
        assertEquals(1, result.posts.size)
        assertEquals("cursor_2", result.nextCursor)
    }

    @Test
    fun `passes tab api value`() = runTest {
        coEvery { repository.getFeed(any(), any(), any()) } returns FeedPage(emptyList(), null)
        useCase(cursor = null, tab = FeedTab.TRENDING)
        coVerify { repository.getFeed(null, 20, "TRENDING") }
    }

    private fun testPost() = Post(
        id = "post_1", type = PostType.INSIGHT, content = "Test",
        authorId = "u1", authorName = "Pedro", authorUsername = "pedro",
        authorAvatar = null, authorHeadline = null, createdAt = "2026-12-17T00:00:00Z",
        editedAt = null, media = emptyList(), reactionCount = 0, commentCount = 0,
        saveCount = 0, shareCount = 0, reactionSummary = emptyMap(),
        currentUserReaction = null, topic = null, tags = emptyList(), pinned = false,
    )
}
