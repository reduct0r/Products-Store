package com.example.productsStore.ui.products

import com.example.productsStore.domain.usecase.GetProductsPageUseCase
import ru.tinkoff.kotea.core.KoteaStore
import ru.tinkoff.kotea.core.Store

fun createProductsStore(
    getProductsPage: GetProductsPageUseCase,
    pageSize: Int,
): Store<ProductsListState, ProductsEvent, ProductsEffect> = KoteaStore(
    initialState = ProductsListState(pageSize = pageSize, isLoading = true),
    initialCommands = listOf(ProductsCommand.LoadFirstPage),
    commandsFlowHandlers = listOf(ProductsCommandsFlowHandler(getProductsPage, pageSize)),
    update = ProductsUpdate(),
)
