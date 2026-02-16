package com.genzsage.genzsage.domain.usecase

import com.genzsage.genzsage.domain.model.RegisterSageState
import com.genzsage.genzsage.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterSageUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {

    suspend fun register(registerSageState: RegisterSageState): Result<Boolean> {
        return authRepository.registerUser(registerSageState)
    }


}