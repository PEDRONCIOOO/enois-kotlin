package br.com.enois.feature.auth.navigation

import kotlinx.serialization.Serializable

@Serializable data object SplashRoute
@Serializable data object WelcomeRoute
@Serializable data object AuthRoute
@Serializable data class EmailVerificationRoute(val email: String)
@Serializable data object ForgotPasswordRoute
@Serializable data class ResetPasswordRoute(val token: String)
@Serializable data class TwoFactorRoute(val challengeId: String, val method: String)
@Serializable data class OAuthRoute(val provider: String)
@Serializable data object OnboardingRoute
@Serializable data object AgeVerificationRoute
