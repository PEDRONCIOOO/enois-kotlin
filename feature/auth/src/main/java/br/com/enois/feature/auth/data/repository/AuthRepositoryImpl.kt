package br.com.enois.feature.auth.data.repository

import br.com.enois.core.network.session.SessionManager
import br.com.enois.feature.auth.data.api.AuthApi
import br.com.enois.feature.auth.data.dto.EmailVerifyRequest
import br.com.enois.feature.auth.data.dto.ForgotPasswordRequest
import br.com.enois.feature.auth.data.dto.LoginRequest
import br.com.enois.feature.auth.data.dto.ResendEmailRequest
import br.com.enois.feature.auth.data.dto.ResetPasswordRequest
import br.com.enois.feature.auth.data.dto.SignupRequest
import br.com.enois.feature.auth.data.dto.TwoFactorVerifyRequest
import br.com.enois.feature.auth.data.mapper.toDomain
import br.com.enois.feature.auth.data.mapper.toLoginResult
import br.com.enois.feature.auth.data.mapper.toSession
import br.com.enois.feature.auth.domain.model.AuthSession
import br.com.enois.feature.auth.domain.model.AuthUser
import br.com.enois.feature.auth.domain.model.LoginResult
import br.com.enois.feature.auth.domain.model.SignupResult
import br.com.enois.feature.auth.domain.repository.AuthRepository
import kotlinx.serialization.json.Json
import java.time.Instant
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val session: SessionManager,
    private val json: Json,
) : AuthRepository {

    override suspend fun login(email: String, password: String): LoginResult {
        val response = api.login(LoginRequest(email = email, password = password))
        if (!response.isSuccessful) {
            val errorBody = response.errorBody()?.string()
            val message = try {
                errorBody?.let {
                    json.decodeFromString<br.com.enois.core.common.ApiError>(it).message
                }
            } catch (_: Exception) { null }
            throw RuntimeException(message ?: "Erro ao entrar (${response.code()})")
        }
        val dto = response.body() ?: throw RuntimeException("Resposta vazia do servidor")
        val result = dto.toLoginResult()
        if (result is LoginResult.Success) saveSession(dto)
        return result
    }

    override suspend fun signup(
        name: String,
        email: String,
        password: String,
        birthDate: String?,
    ): SignupResult {
        val dto = api.signup(
            SignupRequest(name = name, email = email, password = password, birthDate = birthDate),
        )
        return SignupResult(email = dto.email, verificationRequired = dto.verificationRequired)
    }

    override suspend fun verifyEmail(token: String): AuthSession {
        val dto = api.verifyEmail(EmailVerifyRequest(token = token))
        saveSession(dto)
        return dto.toSession()
    }

    override suspend fun resendVerificationEmail(email: String) {
        api.resendEmail(ResendEmailRequest(email = email))
    }

    override suspend fun forgotPassword(email: String) {
        api.forgotPassword(ForgotPasswordRequest(email = email))
    }

    override suspend fun resetPassword(token: String, password: String) {
        api.resetPassword(ResetPasswordRequest(token = token, password = password))
    }

    override suspend fun verify2fa(challengeId: String, code: String): AuthSession {
        val dto = api.verify2fa(TwoFactorVerifyRequest(challengeId = challengeId, code = code))
        saveSession(dto)
        return dto.toSession()
    }

    override suspend fun getOAuthUrl(provider: String): String {
        return api.oauthStart(provider).authorizationUrl
    }

    override suspend fun getCurrentUser(): AuthUser {
        return api.me().toDomain()
    }

    override suspend fun logout() {
        try {
            api.logout()
        } finally {
            session.clear()
        }
    }

    override fun isLoggedIn(): Boolean = session.isLoggedIn

    private fun saveSession(dto: br.com.enois.feature.auth.data.dto.AuthResponseDto) {
        dto.user?.id?.let { session.userId = it }
        session.expiresAt = Instant.parse(dto.expiresAt).toEpochMilli()
        dto.refreshExpiresAt?.let { session.refreshExpiresAt = Instant.parse(it).toEpochMilli() }
    }
}
