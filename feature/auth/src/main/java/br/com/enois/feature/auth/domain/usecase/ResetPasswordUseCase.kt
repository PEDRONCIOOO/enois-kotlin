package br.com.enois.feature.auth.domain.usecase

import br.com.enois.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class ResetPasswordUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(token: String, password: String) =
        repository.resetPassword(token, password)
}
