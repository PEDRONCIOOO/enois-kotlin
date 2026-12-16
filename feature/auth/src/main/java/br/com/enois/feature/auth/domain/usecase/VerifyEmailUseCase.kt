package br.com.enois.feature.auth.domain.usecase

import br.com.enois.feature.auth.domain.model.AuthSession
import br.com.enois.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyEmailUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(token: String): AuthSession = repository.verifyEmail(token)
}
