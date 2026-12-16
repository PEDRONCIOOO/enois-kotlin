package br.com.enois.feature.auth.domain.usecase

import br.com.enois.feature.auth.domain.model.LoginResult
import br.com.enois.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): LoginResult =
        repository.login(email.trim(), password)
}
