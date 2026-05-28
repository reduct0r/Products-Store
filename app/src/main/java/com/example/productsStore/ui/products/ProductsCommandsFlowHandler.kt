package com.example.productsStore.ui.products

import com.example.productsStore.domain.usecase.GetProductsPageUseCase
import com.example.productsStore.util.runSuspendCatching
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import ru.tinkoff.kotea.core.CommandsFlowHandler

class ProductsCommandsFlowHandler(
    private val getProductsPage: GetProductsPageUseCase,
    private val pageSize: Int,
) : CommandsFlowHandler<ProductsCommand, ProductsEvent> {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun handle(commands: Flow<ProductsCommand>): Flow<ProductsEvent> =
        commands.flatMapLatest { command ->
            flow {
                when (command) {
                    ProductsCommand.LoadFirstPage -> {
                        runSuspendCatching { getProductsPage(skip = 0, limit = pageSize) }
                            .onSuccess { page ->
                                emit(
                                    ProductsInternalEvent.FirstPageLoaded(
                                        items = page.items.toCardUiList(),
                                        total = page.total,
                                        loadedCount = page.items.size,
                                    ),
                                )
                            }
                            .onFailure { emit(ProductsInternalEvent.FirstPageFailed) }
                    }
                    is ProductsCommand.LoadMore -> {
                        runSuspendCatching { getProductsPage(skip = command.skip, limit = pageSize) }
                            .onSuccess { page ->
                                emit(
                                    ProductsInternalEvent.MorePageLoaded(
                                        items = page.items.toCardUiList(),
                                        addedCount = page.items.size,
                                    ),
                                )
                            }
                            .onFailure { emit(ProductsInternalEvent.MorePageFailed) }
                    }
                }
            }
        }
}
