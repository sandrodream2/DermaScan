package com.dermascan.app.domain.usecase

import com.dermascan.app.core.error.AppResult
import com.dermascan.app.domain.model.Photo
import com.dermascan.app.domain.repository.PhotoRepository
import javax.inject.Inject

class SavePhotoUseCase @Inject constructor(
    private val photoRepository: PhotoRepository
) {
    data class Params(val jpegBytes: ByteArray)

    suspend operator fun invoke(params: Params): AppResult<Photo> =
        photoRepository.savePhoto(params.jpegBytes)
}
