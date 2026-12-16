package br.com.enois.feature.auth.domain.usecase

import br.com.enois.feature.auth.domain.model.AuthSession
import br.com.enois.feature.auth.domain.model.AuthUser
import br.com.enois.feature.auth.domain.model.LoginResult
import br.com.enois.feature.auth.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class LoginUseCaseTest {

    private lateinit var repository: AuthRepository
    private lateinit var useCase: LoginUseCase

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
        repository = mockk()
        useCase = LoginUseCase(repository)
    }

    @Test
    fun `successful login returns Success`() = runTest {
        coEvery { repository.login("pedro@enois.ia.br", "secret") } returns LoginResult.Success(fakeSession)

        val result = useCase("pedro@enois.ia.br", "secret")

        assertInstanceOf(LoginResult.Success::class.java, result)
        assertEquals(fakeSession, (result as LoginResult.Success).session)
    }

    @Test
    fun `email is trimmed before calling repository`() = runTest {
        coEvery { repository.login("pedro@enois.ia.br", "secret") } returns LoginResult.Success(fakeSession)

        useCase("  pedro@enois.ia.br  ", "secret")

        coVerify { repository.login("pedro@enois.ia.br", "secret") }
    }

    @Test
    fun `2FA required returns TwoFactorRequired`() = runTest {
        val expected = LoginResult.TwoFactorRequired(challengeId = "ch123", method = "TOTP")
        coEvery { repository.login("pedro@enois.ia.br", "secret") } returns expected

        val result = useCase("pedro@enois.ia.br", "secret")

        assertInstanceOf(LoginResult.TwoFactorRequired::class.java, result)
        assertEquals("ch123", (result as LoginResult.TwoFactorRequired).challengeId)
    }
}
