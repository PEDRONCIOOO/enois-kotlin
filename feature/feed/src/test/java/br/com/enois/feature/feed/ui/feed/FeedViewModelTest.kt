package br.com.enois.feature.feed.ui.feed

import br.com.enois.feature.feed.domain.model.FeedPage
import br.com.enois.feature.feed.domain.model.FeedTab
import br.com.enois.feature.feed.domain.model.Post
import br.com.enois.feature.feed.domain.model.PostType
import br.com.enois.feature.feed.domain.usecase.GetFeedUseCase
import br.com.enois.feature.feed.domain.usecase.ReactToPostUseCase
import br.com.enois.feature.feed.domain.usecase.SavePostUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {

    private val getFeed = mockk<GetFeedUseCase>()
    private val reactToPost = mockk<ReactToPostUseCase>(relaxed = true)
    private val savePost = mockk<SavePostUseCase>(relaxed = true)
    private val dispatcher = StandardTestDispatcher()

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun testPost(id: String = "post_1") = Post(
        id = id, type = PostType.INSIGHT, content = "Test",
        authorId = "u1", authorName = "Pedro", authorUsername = "pedro",
        authorAvatar = null, authorHeadline = null, createdAt = "2026-12-17T00:00:00Z",
        editedAt = null, media = emptyList(), reactionCount = 5, commentCount = 2,
        saveCount = 1, shareCount = 0, reactionSummary = mapOf("LIKE" to 5L),
        currentUserReaction = null, topic = null, tags = emptyList(), pinned = false,
    )

    @Test
    fun `initial load populates posts`() = runTest {
        coEvery { getFeed(null, any()) } returns FeedPage(listOf(testPost()), "cursor_2")
        val vm = FeedViewModel(getFeed, reactToPost, savePost)
        advanceUntilIdle()
        assertEquals(1, vm.state.value.posts.size)
        assertEquals("cursor_2", vm.state.value.nextCursor)
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun `loadMore appends posts`() = runTest {
        coEvery { getFeed(null, any()) } returns FeedPage(listOf(testPost("p1")), "c2")
        coEvery { getFeed("c2", any()) } returns FeedPage(listOf(testPost("p2")), null)
        val vm = FeedViewModel(getFeed, reactToPost, savePost)
        advanceUntilIdle()
        vm.loadMore()
        advanceUntilIdle()
        assertEquals(2, vm.state.value.posts.size)
        assertFalse(vm.state.value.hasMore)
    }

    @Test
    fun `changeTab resets and reloads`() = runTest {
        coEvery { getFeed(any(), any()) } returns FeedPage(listOf(testPost()), null)
        val vm = FeedViewModel(getFeed, reactToPost, savePost)
        advanceUntilIdle()
        vm.changeTab(FeedTab.TRENDING)
        advanceUntilIdle()
        assertEquals(FeedTab.TRENDING, vm.state.value.tab)
        coVerify { getFeed(null, FeedTab.TRENDING) }
    }

    @Test
    fun `toggleReaction adds reaction optimistically`() = runTest {
        coEvery { getFeed(any(), any()) } returns FeedPage(listOf(testPost()), null)
        val vm = FeedViewModel(getFeed, reactToPost, savePost)
        advanceUntilIdle()
        vm.toggleReaction("post_1", "LIKE")
        assertEquals("LIKE", vm.state.value.posts[0].currentUserReaction)
        assertEquals(6, vm.state.value.posts[0].reactionCount)
    }

    @Test
    fun `toggleReaction removes reaction optimistically`() = runTest {
        val postWithReaction = testPost().copy(currentUserReaction = "LIKE", reactionCount = 5)
        coEvery { getFeed(any(), any()) } returns FeedPage(listOf(postWithReaction), null)
        val vm = FeedViewModel(getFeed, reactToPost, savePost)
        advanceUntilIdle()
        vm.toggleReaction("post_1", "LIKE")
        assertNull(vm.state.value.posts[0].currentUserReaction)
        assertEquals(4, vm.state.value.posts[0].reactionCount)
    }

    @Test
    fun `refresh replaces posts`() = runTest {
        coEvery { getFeed(null, any()) } returns FeedPage(listOf(testPost("p1")), null)
        val vm = FeedViewModel(getFeed, reactToPost, savePost)
        advanceUntilIdle()
        coEvery { getFeed(null, any()) } returns FeedPage(listOf(testPost("p2")), null)
        vm.refresh()
        advanceUntilIdle()
        assertEquals(1, vm.state.value.posts.size)
        assertEquals("p2", vm.state.value.posts[0].id)
        assertFalse(vm.state.value.isRefreshing)
    }

    @Test
    fun `loadMore does nothing when no more pages`() = runTest {
        coEvery { getFeed(null, any()) } returns FeedPage(listOf(testPost()), null)
        val vm = FeedViewModel(getFeed, reactToPost, savePost)
        advanceUntilIdle()
        assertFalse(vm.state.value.hasMore)
        vm.loadMore()
        advanceUntilIdle()
        // Should still have 1 post, no additional call
        assertEquals(1, vm.state.value.posts.size)
        coVerify(exactly = 1) { getFeed(any(), any()) }
    }

    @Test
    fun `load error sets error state`() = runTest {
        coEvery { getFeed(any(), any()) } throws RuntimeException("Network error")
        val vm = FeedViewModel(getFeed, reactToPost, savePost)
        advanceUntilIdle()
        assertEquals("Network error", vm.state.value.error)
        assertFalse(vm.state.value.isLoading)
    }
}
