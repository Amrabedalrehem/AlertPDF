package com.reading.alertpdf.core.common.result

internal sealed interface AppResult<out T, out E> {
    data class Success<out T>(val value: T) : AppResult<T, Nothing>
    data class Failure<out E>(val error: E) : AppResult<Nothing, E>
}