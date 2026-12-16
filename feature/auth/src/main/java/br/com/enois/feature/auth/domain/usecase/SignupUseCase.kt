package br.com.enois.feature.auth.domain.usecase

import br.com.enois.feature.auth.domain.model.SignupResult
import br.com.enois.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class SignupUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        birthDate: String? = null,
    ): SignupResult = repository.signup(
        name = name.trim(),
        email = email.trim(),
        password = password,
        birthDate = birthDate,
    )
}
