package com.dermascan.app.presentation.camera

import app.cash.turbine.test
import com.dermascan.app.core.error.AppError
import com.dermascan.app.core.error.AppResult
import com.dermascan.app.domain.model.Photo
import com.dermascan.app.domain.usecase.SavePhotoUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CameraViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val savePhotoUseCase: SavePhotoUseCase = mockk()
    private lateinit var viewModel: CameraViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = CameraViewModel(savePhotoUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onPhotoCaptured success emits Loading then Success`() = runTest {
        val photo = Photo(id = "1", filePath = "/tmp/1.jpg", capturedAt = 0L)
        coEvery { savePhotoUseCase(any()) } returns AppResult.Success(photo)

        viewModel.uiState.test {
            assertEquals(CameraUiState.Idle, awaitItem())
            viewModel.onPhotoCaptured(ByteArray(10))
            assertEquals(CameraUiState.Loading, awaitItem())
            assertEquals(CameraUiState.Success(photo), awaitItem())
        }
    }

    @Test
    fun `onPhotoCaptured failure emits Loading then Error`() = runTest {
        coEvery { savePhotoUseCase(any()) } returns AppResult.Failure(AppError.ImageCaptureFailed)

        viewModel.uiState.test {
            assertEquals(CameraUiState.Idle, awaitItem())
            viewModel.onPhotoCaptured(ByteArray(0))
            assertEquals(CameraUiState.Loading, awaitItem())
            assertEquals(CameraUiState.Error(AppError.ImageCaptureFailed), awaitItem())
        }
    }
}
