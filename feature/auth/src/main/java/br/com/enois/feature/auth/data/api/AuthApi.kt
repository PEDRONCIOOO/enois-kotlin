package br.com.enois.feature.auth.data.api

import br.com.enois.feature.auth.data.dto.AuthConfigDto
import br.com.enois.feature.auth.data.dto.AuthResponseDto
import br.com.enois.feature.auth.data.dto.AuthUserDto
import br.com.enois.feature.auth.data.dto.EmailVerifyRequest
import br.com.enois.feature.auth.data.dto.ForgotPasswordRequest
import br.com.enois.feature.auth.data.dto.LoginRequest
import br.com.enois.feature.auth.data.dto.OAuthStartResponseDto
import br.com.enois.feature.auth.data.dto.ResendEmailRequest
import br.com.enois.feature.auth.data.dto.ResetPasswordRequest
import br.com.enois.feature.auth.data.dto.SignupChallengeDto
import br.com.enois.feature.auth.data.dto.SignupRequest
import br.com.enois.feature.auth.data.dto.SignupResponseDto
import br.com.enois.feature.auth.data.dto.StatusResponseDto
import br.com.enois.feature.auth.data.dto.TwoFactorVerifyRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface AuthApi {
    @GET("auth/config")
    suspend fun getConfig(): AuthConfigDto

    @GET("auth/signup-challenge")
    suspend fun getSignupChallenge(): SignupChallengeDto

    @POST("auth/signup")
    suspend fun signup(@Body request: SignupRequest): SignupResponseDto

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponseDto>

    @POST("auth/email/verify")
    suspend fun verifyEmail(@Body request: EmailVerifyRequest): AuthResponseDto

    @POST("auth/email/resend")
    suspend fun resendEmail(@Body request: ResendEmailRequest): StatusResponseDto

    @POST("auth/password/forgot")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): StatusResponseDto

    @POST("auth/password/reset")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): StatusResponseDto

    @POST("auth/2fa/verify")
    suspend fun verify2fa(@Body request: TwoFactorVerifyRequest): AuthResponseDto

    @GET("auth/oauth/{provider}/start")
    suspend fun oauthStart(@Path("provider") provider: String): OAuthStartResponseDto

    @POST("auth/refresh")
    suspend fun refresh(): AuthResponseDto

    @GET("auth/me")
    suspend fun me(): AuthUserDto

    @POST("auth/logout")
    suspend fun logout(): StatusResponseDto
}
