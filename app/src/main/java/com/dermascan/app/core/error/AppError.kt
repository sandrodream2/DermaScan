package com.dermascan.app.core.error

sealed interface AppError {
    data object CameraPermissionDenied : AppError
    data object CameraUnavailable : AppError
    data object ImageCaptureFailed : AppError
    data object ImageTooDark : AppError
    data object ModelNotLoaded : AppError
    data object InferenceFailed : AppError
    data object StorageUnavailable : AppError
    data class Unknown(val message: String) : AppError
}
