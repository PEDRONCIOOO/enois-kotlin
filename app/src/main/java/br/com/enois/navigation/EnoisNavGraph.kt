package br.com.enois.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import br.com.enois.feature.auth.navigation.AgeVerificationRoute
import br.com.enois.feature.auth.navigation.AuthRoute
import br.com.enois.feature.auth.navigation.EmailVerificationRoute
import br.com.enois.feature.auth.navigation.ForgotPasswordRoute
import br.com.enois.feature.auth.navigation.OnboardingRoute
import br.com.enois.feature.auth.navigation.ResetPasswordRoute
import br.com.enois.feature.auth.navigation.SplashRoute
import br.com.enois.feature.auth.navigation.TwoFactorRoute
import br.com.enois.feature.auth.navigation.WelcomeRoute
import br.com.enois.feature.auth.ui.ageverify.AgeVerificationScreen
import br.com.enois.feature.auth.ui.auth.AuthScreen
import br.com.enois.feature.auth.ui.onboarding.OnboardingScreen
import br.com.enois.feature.auth.ui.password.ForgotPasswordScreen
import br.com.enois.feature.auth.ui.password.ResetPasswordScreen
import br.com.enois.feature.auth.ui.splash.SplashScreen
import br.com.enois.feature.auth.ui.twofactor.TwoFactorScreen
import br.com.enois.feature.auth.ui.verify.EmailVerificationScreen
import br.com.enois.feature.auth.ui.welcome.WelcomeScreen
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute

@Composable
fun EnoisNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = SplashRoute) {

        composable<SplashRoute> {
            SplashScreen(
                onNavigateToWelcome = {
                    navController.navigate(WelcomeRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(HomeRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(OnboardingRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
            )
        }

        composable<WelcomeRoute> {
            WelcomeScreen(
                onLoginClick = { navController.navigate(AuthRoute) },
                onSignupClick = { navController.navigate(AuthRoute) },
            )
        }

        composable<AuthRoute> {
            AuthScreen(
                onNavigateToHome = {
                    navController.navigate(HomeRoute) {
                        popUpTo(WelcomeRoute) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(OnboardingRoute) {
                        popUpTo(WelcomeRoute) { inclusive = true }
                    }
                },
                onNavigateTo2fa = { challengeId, method ->
                    navController.navigate(TwoFactorRoute(challengeId, method))
                },
                onNavigateToResetPassword = { token ->
                    navController.navigate(ResetPasswordRoute(token))
                },
                onForgotPasswordClick = { navController.navigate(ForgotPasswordRoute) },
                onGoogleLogin = { /* TODO: OAuth */ },
                onLinkedInLogin = { /* TODO: OAuth */ },
            )
        }

        composable<EmailVerificationRoute> {
            EmailVerificationScreen(
                onVerified = {
                    navController.navigate(HomeRoute) {
                        popUpTo(WelcomeRoute) { inclusive = true }
                    }
                },
                onBackToLogin = {
                    navController.navigate(AuthRoute) {
                        popUpTo(WelcomeRoute) { inclusive = false }
                    }
                },
            )
        }

        composable<ForgotPasswordRoute> {
            ForgotPasswordScreen(onBackClick = { navController.popBackStack() })
        }

        composable<ResetPasswordRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ResetPasswordRoute>()
            ResetPasswordScreen(
                token = route.token,
                onResetComplete = {
                    navController.navigate(AuthRoute) {
                        popUpTo(WelcomeRoute) { inclusive = false }
                    }
                },
            )
        }

        composable<TwoFactorRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<TwoFactorRoute>()
            TwoFactorScreen(
                challengeId = route.challengeId,
                method = route.method,
                onNavigateToHome = {
                    navController.navigate(HomeRoute) {
                        popUpTo(WelcomeRoute) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(OnboardingRoute) {
                        popUpTo(WelcomeRoute) { inclusive = true }
                    }
                },
            )
        }

        composable<OnboardingRoute> {
            OnboardingScreen(
                onComplete = {
                    navController.navigate(HomeRoute) {
                        popUpTo(OnboardingRoute) { inclusive = true }
                    }
                },
            )
        }

        composable<AgeVerificationRoute> {
            AgeVerificationScreen(onComplete = { navController.popBackStack() })
        }

        composable<HomeRoute> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Home (Fase 2)",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
