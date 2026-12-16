package br.com.enois.feature.auth.domain.usecase

import br.com.enois.feature.auth.domain.model.SignupResult
import br.com.enois.feature.auth.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class SignupUseCaseTest {

    private lateinit var repository: AuthRepository
    private lateinit var useCase: SignupUseCase

    @BeforeEach
    fun setUp() {
        repository = mockk()
        useCase = SignupUseCase(repository)
    }

    @Test
    fun `signup returns verification required`() = runTest {
        val expected = SignupResult(email = "pedro@enois.ia.br", verificationRequired = true)
        coEvery { repository.signup("Pedro", "pedro@enois.ia.br", "secret", null) } returns expected

        val result = useCase("Pedro", "pedro@enois.ia.br", "secret")

        assertTrue(result.verificationRequired)
        assertEquals("pedro@enois.ia.br", result.email)
    }

    @Test
    fun `name and email are trimmed before calling repository`() = runTest {
        val expected = SignupResult(email = "pedro@enois.ia.br", verificationRequired = true)
        coEvery { repository.signup("Pedro", "pedro@enois.ia.br", "secret", null) } returns expected

        useCase("  Pedro  ", "  pedro@enois.ia.br  ", "secret")

        coVerify { repository.signup("Pedro", "pedro@enois.ia.br", "secret", null) }
    }
}
