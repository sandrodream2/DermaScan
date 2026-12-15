package com.dermascan.app.core.error

sealed interface AppResult<out T> {
    data class Success<out T>(val value: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>

    fun fold(onSuccess: (T) -> Unit, onFailure: (AppError) -> Unit) {
        when (this) {
            is Success -> onSuccess(value)
            is Failure -> onFailure(error)
        }
    }

    fun getOrNull(): T? = (this as? Success)?.value
}
