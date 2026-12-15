package br.com.enois.core.network.interceptor

import br.com.enois.core.network.session.SessionManager
import io.mockk.every
import io.mockk.mockk
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class AuthInterceptorTest {

    private lateinit var server: MockWebServer
    private val session = mockk<SessionManager>()

    @BeforeEach
    fun setup() {
        server = MockWebServer()
        server.start()
    }

    @AfterEach
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `adds session token when present`() {
        every { session.sessionToken } returns "tok_abc123"
        server.enqueue(MockResponse().setResponseCode(200))

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(session))
            .build()

        client.newCall(
            Request.Builder().url(server.url("/test")).build(),
        ).execute()

        val recorded = server.takeRequest()
        assertEquals("tok_abc123", recorded.getHeader("X-Session-Token"))
    }

    @Test
    fun `skips token when not logged in`() {
        every { session.sessionToken } returns null
        server.enqueue(MockResponse().setResponseCode(200))

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(session))
            .build()

        client.newCall(
            Request.Builder().url(server.url("/test")).build(),
        ).execute()

        val recorded = server.takeRequest()
        assertNull(recorded.getHeader("X-Session-Token"))
    }
}
