package br.com.enois.feature.auth.ui.oauth

import android.content.Context
import android.content.Intent
import android.net.Uri
import br.com.enois.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OAuthHandler @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend fun startOAuth(context: Context, provider: String) {
        val url = repository.getOAuthUrl(provider)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }
}
