package br.com.enois.feature.auth.domain.repository

import br.com.enois.feature.auth.domain.model.AuthSession
import br.com.enois.feature.auth.domain.model.AuthUser
import br.com.enois.feature.auth.domain.model.LoginResult
import br.com.enois.feature.auth.domain.model.SignupResult

interface AuthRepository {
    suspend fun login(email: String, password: String): LoginResult
    suspend fun signup(name: String, email: String, password: String, birthDate: String? = null): SignupResult
    suspend fun verifyEmail(token: String): AuthSession
    suspend fun resendVerificationEmail(email: String)
    suspend fun forgotPassword(email: String)
    suspend fun resetPassword(token: String, password: String)
    suspend fun verify2fa(challengeId: String, code: String): AuthSession
    suspend fun getOAuthUrl(provider: String): String
    suspend fun getCurrentUser(): AuthUser
    suspend fun logout()
    fun isLoggedIn(): Boolean
}
