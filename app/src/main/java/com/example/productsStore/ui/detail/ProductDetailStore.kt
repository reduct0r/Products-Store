package com.example.productsStore.ui.detail

import com.example.productsStore.domain.usecase.AddToCartUseCase
import com.example.productsStore.domain.usecase.GetProductDetailUseCase
import ru.tinkoff.kotea.core.KoteaStore
import ru.tinkoff.kotea.core.Store

fun createProductDetailStore(
    getProductDetail: GetProductDetailUseCase,
    addToCart: AddToCartUseCase,
    productId: Int,
): Store<ProductDetailState, ProductDetailEvent, ProductDetailEffect> = KoteaStore(
    initialState = ProductDetailState.Loading,
    initialCommands = listOf(ProductDetailCommand.Load),
    commandsFlowHandlers = listOf(
        ProductDetailCommandsFlowHandler(
            getProductDetail = getProductDetail,
            addToCart = addToCart,
            productId = productId,
        ),
    ),
    update = ProductDetailUpdate(),
)
