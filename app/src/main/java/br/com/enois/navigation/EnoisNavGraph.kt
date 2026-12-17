package br.com.enois.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import br.com.enois.feature.auth.navigation.AgeVerificationRoute
import br.com.enois.feature.feed.navigation.PostDetailRoute
import br.com.enois.feature.feed.ui.composer.PostComposerSheet
import br.com.enois.feature.feed.ui.detail.PostDetailScreen
import br.com.enois.feature.feed.ui.feed.FeedScreen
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
            var showComposer by remember { mutableStateOf(false) }

            FeedScreen(
                onPostClick = { postId -> navController.navigate(PostDetailRoute(postId)) },
                onComposerClick = { showComposer = true },
                onAuthorClick = { /* TODO: profile navigation */ },
            )

            if (showComposer) {
                PostComposerSheet(
                    onDismiss = { showComposer = false },
                    onPostPublished = { showComposer = false },
                )
            }
        }

        composable<PostDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<PostDetailRoute>()
            PostDetailScreen(
                postId = route.postId,
                onBackClick = { navController.popBackStack() },
                onAuthorClick = { /* TODO: profile navigation */ },
            )
        }
    }
}
