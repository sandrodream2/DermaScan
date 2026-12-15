package com.dermascan.app.domain.repository

import com.dermascan.app.core.error.AppError
import com.dermascan.app.domain.model.Photo

interface PhotoRepository {
    suspend fun savePhoto(jpegBytes: ByteArray): Result<Photo, AppError>
}
