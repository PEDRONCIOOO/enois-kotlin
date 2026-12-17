package br.com.enois.feature.auth.ui.auth

import app.cash.turbine.test
import br.com.enois.feature.auth.domain.model.AuthSession
import br.com.enois.feature.auth.domain.model.AuthUser
import br.com.enois.feature.auth.domain.model.LoginResult
import br.com.enois.feature.auth.domain.model.SignupResult
import br.com.enois.feature.auth.domain.repository.AuthRepository
import br.com.enois.feature.auth.domain.usecase.LoginUseCase
import br.com.enois.feature.auth.domain.usecase.SignupUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var loginUseCase: LoginUseCase
    private lateinit var signupUseCase: SignupUseCase
    private lateinit var repository: AuthRepository
    private lateinit var viewModel: AuthViewModel

    private val fakeUser = AuthUser(
        id = "u1",
        username = "pedro",
        name = "Pedro",
        headline = null,
        email = "pedro@enois.ia.br",
        emailVerified = true,
        twoFactorEnabled = false,
        onboardingCompleted = true,
    )
    private val fakeSession = AuthSession(
        user = fakeUser,
        expiresAt = "2027-01-01T00:00:00Z",
        accessScope = "full",
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        loginUseCase = mockk()
        signupUseCase = mockk()
        repository = mockk(relaxed = true)
        viewModel = AuthViewModel(loginUseCase, signupUseCase, repository)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login with empty fields shows error`() = runTest {
        viewModel.onEvent(AuthEvent.SubmitLogin)

        assertEquals("Preencha email e senha", viewModel.state.value.error)
    }

    @Test
    fun `successful login emits GoHome`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns LoginResult.Success(fakeSession)

        viewModel.onEvent(AuthEvent.EmailChanged("pedro@enois.ia.br"))
        viewModel.onEvent(AuthEvent.PasswordChanged("secret123"))

        viewModel.navAction.test {
            viewModel.onEvent(AuthEvent.SubmitLogin)
            testDispatcher.scheduler.advanceUntilIdle()
            assertEquals(AuthNavAction.GoHome, awaitItem())
        }
    }

    @Test
    fun `login 2fa emits Go2fa`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns LoginResult.TwoFactorRequired(
            challengeId = "ch123",
            method = "TOTP",
        )

        viewModel.onEvent(AuthEvent.EmailChanged("pedro@enois.ia.br"))
        viewModel.onEvent(AuthEvent.PasswordChanged("secret123"))

        viewModel.navAction.test {
            viewModel.onEvent(AuthEvent.SubmitLogin)
            testDispatcher.scheduler.advanceUntilIdle()
            val action = awaitItem()
            assertEquals(AuthNavAction.Go2fa("ch123", "TOTP"), action)
        }
    }

    @Test
    fun `signup with short password shows error`() = runTest {
        viewModel.onEvent(AuthEvent.TabChanged(AuthTab.SIGNUP))
        viewModel.onEvent(AuthEvent.NameChanged("Pedro"))
        viewModel.onEvent(AuthEvent.SignupEmailChanged("pedro@enois.ia.br"))
        viewModel.onEvent(AuthEvent.SignupPasswordChanged("123"))

        viewModel.onEvent(AuthEvent.SubmitSignup)

        assertEquals("A senha deve ter pelo menos 8 caracteres", viewModel.state.value.error)
    }

    @Test
    fun `successful signup sets pending verification`() = runTest {
        coEvery { signupUseCase(any(), any(), any(), any()) } returns SignupResult(
            email = "pedro@enois.ia.br",
            verificationRequired = true,
        )

        viewModel.onEvent(AuthEvent.TabChanged(AuthTab.SIGNUP))
        viewModel.onEvent(AuthEvent.NameChanged("Pedro"))
        viewModel.onEvent(AuthEvent.SignupEmailChanged("pedro@enois.ia.br"))
        viewModel.onEvent(AuthEvent.SignupPasswordChanged("secret1234"))

        viewModel.onEvent(AuthEvent.SubmitSignup)
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(viewModel.state.value.pendingVerificationEmail)
        assertEquals("pedro@enois.ia.br", viewModel.state.value.pendingVerificationEmail)
    }

    @Test
    fun `tab change updates state`() = runTest {
        viewModel.onEvent(AuthEvent.TabChanged(AuthTab.SIGNUP))

        assertEquals(AuthTab.SIGNUP, viewModel.state.value.tab)
    }

    @Test
    fun `login with onboarding incomplete emits GoOnboarding`() = runTest {
        val userNoOnboarding = fakeUser.copy(onboardingCompleted = false)
        val session = fakeSession.copy(user = userNoOnboarding)
        coEvery { loginUseCase(any(), any()) } returns LoginResult.Success(session)

        viewModel.onEvent(AuthEvent.EmailChanged("pedro@enois.ia.br"))
        viewModel.onEvent(AuthEvent.PasswordChanged("secret123"))

        viewModel.navAction.test {
            viewModel.onEvent(AuthEvent.SubmitLogin)
            testDispatcher.scheduler.advanceUntilIdle()
            assertEquals(AuthNavAction.GoOnboarding, awaitItem())
        }
    }

    @Test
    fun `dismiss error clears error`() = runTest {
        viewModel.onEvent(AuthEvent.SubmitLogin)
        assertNotNull(viewModel.state.value.error)

        viewModel.onEvent(AuthEvent.DismissError)
        assertNull(viewModel.state.value.error)
    }
}
