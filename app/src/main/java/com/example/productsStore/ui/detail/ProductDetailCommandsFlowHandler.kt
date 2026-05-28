package com.example.productsStore.ui.detail

import com.example.productsStore.domain.usecase.AddToCartUseCase
import com.example.productsStore.domain.usecase.GetProductDetailUseCase
import com.example.productsStore.util.runSuspendCatching
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import ru.tinkoff.kotea.core.CommandsFlowHandler

class ProductDetailCommandsFlowHandler(
    private val getProductDetail: GetProductDetailUseCase,
    private val addToCart: AddToCartUseCase,
    private val productId: Int,
) : CommandsFlowHandler<ProductDetailCommand, ProductDetailEvent> {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun handle(commands: Flow<ProductDetailCommand>): Flow<ProductDetailEvent> =
        commands.flatMapLatest { command ->
            flow {
                when (command) {
                    ProductDetailCommand.Load -> {
                        runSuspendCatching { getProductDetail(productId) }
                            .onSuccess { result ->
                                emit(
                                    ProductDetailInternalEvent.Loaded(
                                        product = result.product,
                                        isDataStale = result.isStale,
                                    ),
                                )
                            }
                            .onFailure { emit(ProductDetailInternalEvent.LoadFailed) }
                    }
                    is ProductDetailCommand.AddToCart -> {
                        addToCart(command.product)
                        emit(ProductDetailInternalEvent.AddToCartCompleted)
                    }
                }
            }
        }
}
