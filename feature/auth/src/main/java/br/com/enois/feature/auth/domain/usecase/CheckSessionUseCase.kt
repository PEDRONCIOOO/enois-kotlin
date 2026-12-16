package br.com.enois.feature.auth.domain.usecase

import br.com.enois.feature.auth.domain.model.AuthUser
import br.com.enois.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class CheckSessionUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    fun isLoggedIn(): Boolean = repository.isLoggedIn()

    suspend fun getCurrentUser(): AuthUser = repository.getCurrentUser()
}
