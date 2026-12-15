package com.dermascan.app.data.repository

import android.content.Context
import com.dermascan.app.core.error.AppError
import com.dermascan.app.core.error.AppResult
import com.dermascan.app.domain.model.Photo
import com.dermascan.app.domain.repository.PhotoRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject

class PhotoRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PhotoRepository {

    override suspend fun savePhoto(jpegBytes: ByteArray): AppResult<Photo> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (jpegBytes.isEmpty()) error("empty image")
                val dir = File(context.cacheDir, "photos").apply { mkdirs() }
                val file = File(dir, "${UUID.randomUUID()}.jpg")
                file.writeBytes(jpegBytes)
                Photo(
                    id = file.nameWithoutExtension,
                    filePath = file.absolutePath,
                    capturedAt = System.currentTimeMillis()
                )
            }.fold(
                onSuccess = { AppResult.Success(it) },
                onFailure = { AppResult.Failure(AppError.ImageCaptureFailed) }
            )
        }
}
