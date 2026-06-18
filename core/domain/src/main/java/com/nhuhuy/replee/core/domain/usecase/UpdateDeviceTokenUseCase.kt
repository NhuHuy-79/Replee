package com.nhuhuy.replee.core.domain.usecase

import com.nhuhuy.replee.core.domain.repository.AccountRepository
import com.nhuhuy.replee.core.model.error_handling.NetworkResult

class UpdateDeviceTokenUseCase(
    private val accountRepository: AccountRepository
) {
    suspend operator fun invoke(token: String, uid: String? = null): NetworkResult<Unit> {
        return accountRepository.updateDeviceToken(token, uid)
    }
}
