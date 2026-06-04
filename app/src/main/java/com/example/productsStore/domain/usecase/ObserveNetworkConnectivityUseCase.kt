package com.example.productsStore.domain.usecase

import com.example.productsStore.domain.repository.NetworkConnectivityRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveNetworkConnectivityUseCase(
    private val networkConnectivityRepository: NetworkConnectivityRepository,
) {
    operator fun invoke(): StateFlow<Boolean> = networkConnectivityRepository.isOnline
}
