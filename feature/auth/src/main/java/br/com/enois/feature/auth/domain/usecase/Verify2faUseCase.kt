package br.com.enois.feature.auth.domain.usecase

import br.com.enois.feature.auth.domain.model.AuthSession
import br.com.enois.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class Verify2faUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(challengeId: String, code: String): AuthSession =
        repository.verify2fa(challengeId, code)
}
