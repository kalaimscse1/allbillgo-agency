
package com.resb.agencyonline.data.repository

sealed interface ApiResult<out T> {

    data class Success<out T>(
        val data: T
    ) : ApiResult<T>

    data class Failure(
        val exception: Throwable,
        val message: String
    ) : ApiResult<Nothing>
}

// Factory functions
fun <T> apiSuccess(data: T): ApiResult<T> =
    ApiResult.Success(data)

fun apiFailure(
    exception: Throwable,
    message: String = exception.message ?: "Unknown error"
): ApiResult<Nothing> =
    ApiResult.Failure(exception, message)

// Compatibility alias
typealias Result<T> = ApiResult<T>

// Extension functions
fun <T> ApiResult<T>.isSuccess(): Boolean =
    this is ApiResult.Success

fun <T> ApiResult<T>.isFailure(): Boolean =
    this is ApiResult.Failure

fun <T> ApiResult<T>.getOrNull(): T? =
    when (this) {
        is ApiResult.Success -> data
        is ApiResult.Failure -> null
    }

fun <T, R> ApiResult<T>.map(
    transform: (T) -> R
): ApiResult<R> =
    when (this) {
        is ApiResult.Success -> ApiResult.Success(transform(data))
        is ApiResult.Failure -> this
    }

fun <T> ApiResult<T>.onSuccess(
    action: (T) -> Unit
): ApiResult<T> {
    if (this is ApiResult.Success) {
        action(data)
    }
    return this
}

fun <T> ApiResult<T>.onFailure(
    action: (Throwable, String) -> Unit
): ApiResult<T> {
    if (this is ApiResult.Failure) {
        action(exception, message)
    }
    return this
}
