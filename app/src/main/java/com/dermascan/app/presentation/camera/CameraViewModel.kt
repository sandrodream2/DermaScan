package com.dermascan.app.presentation.camera

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dermascan.app.core.error.AppError
import com.dermascan.app.core.error.AppResult
import com.dermascan.app.domain.model.Photo
import com.dermascan.app.domain.usecase.SavePhotoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface CameraUiState {
    data object Idle : CameraUiState
    data object Loading : CameraUiState
    data class Success(val photo: Photo) : CameraUiState
    data class Error(val error: AppError) : CameraUiState
}

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val savePhotoUseCase: SavePhotoUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<CameraUiState>(CameraUiState.Idle)
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    fun onPhotoCaptured(jpegBytes: ByteArray) {
        viewModelScope.launch {
            _uiState.value = CameraUiState.Loading
            savePhotoUseCase(SavePhotoUseCase.Params(jpegBytes)).fold(
                onSuccess = { photo -> _uiState.value = CameraUiState.Success(photo) },
                onFailure = { error -> _uiState.value = CameraUiState.Error(error) }
            )
        }
    }
}
