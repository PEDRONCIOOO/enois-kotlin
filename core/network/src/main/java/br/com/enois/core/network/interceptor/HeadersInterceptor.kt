package br.com.enois.core.network.interceptor

import br.com.enois.core.common.randomUuid
import br.com.enois.core.network.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HeadersInterceptor @Inject constructor(
    private val session: SessionManager,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val builder = request.newBuilder()
            .header("X-CSRF-Protection", "1")
            .header("X-Device-Id", session.deviceId)
            .header("X-Client-Origin", "android://com.socialcoisa.rede")

        val method = request.method
        if (method == "POST" || method == "PUT" || method == "DELETE" || method == "PATCH") {
            builder.header("Idempotency-Key", randomUuid())
        }

        return chain.proceed(builder.build())
    }
}
