package br.com.enois.core.network.interceptor

import br.com.enois.core.network.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenExtractorInterceptor @Inject constructor(
    private val session: SessionManager,
) : Interceptor {

    private val authPaths = setOf(
        "/auth/login", "/auth/signup", "/auth/email/verify",
        "/auth/2fa/verify", "/auth/refresh", "/auth/oauth/",
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        val path = request.url.encodedPath

        if (authPaths.none { path.contains(it) }) return response

        // Priority 1: X-Session-Token response header
        response.header("X-Session-Token")?.let { token ->
            session.sessionToken = token
            return response
        }

        // Priority 2: Set-Cookie headers
        response.headers("Set-Cookie").forEach { cookie ->
            if (cookie.startsWith("enois_session=")) {
                val token = cookie.substringAfter("enois_session=").substringBefore(";")
                if (token.isNotBlank()) session.sessionToken = token
            }
            if (cookie.startsWith("enois_refresh=")) {
                val token = cookie.substringAfter("enois_refresh=").substringBefore(";")
                if (token.isNotBlank()) session.refreshToken = token
            }
        }

        return response
    }
}
