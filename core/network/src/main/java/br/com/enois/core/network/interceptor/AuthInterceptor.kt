package br.com.enois.core.network.interceptor

import br.com.enois.core.network.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val session: SessionManager,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder()
        session.sessionToken?.let { token ->
            builder.header("X-Session-Token", token)
        }
        return chain.proceed(builder.build())
    }
}
