package com.example.productsStore.util

import kotlin.coroutines.cancellation.CancellationException

suspend inline fun <T> runSuspendCatching(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (e: Throwable) {
        Result.failure(e)
    }
