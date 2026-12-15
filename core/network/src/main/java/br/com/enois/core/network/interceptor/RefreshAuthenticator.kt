package br.com.enois.core.network.interceptor

import br.com.enois.core.network.session.SessionManager
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RefreshAuthenticator @Inject constructor(
    private val session: SessionManager,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.header("X-Retry-After-Refresh") != null) {
            session.clear()
            return null
        }

        // TODO(fase1): implementar POST /auth/refresh e atualizar o token.
        session.clear()
        return null
    }
}
