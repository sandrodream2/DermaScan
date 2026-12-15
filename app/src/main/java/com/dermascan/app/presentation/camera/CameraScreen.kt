@file:OptIn(ExperimentalGetImage::class)

package com.dermascan.app.presentation.camera

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dermascan.app.R
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors

@Composable
fun CameraScreen(
    onPhotoSaved: (String) -> Unit,
    viewModel: CameraViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    val imageCapture = remember {
        ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY).build()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx -> PreviewView(ctx).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } },
            update = { view ->
                if (!hasPermission) return@AndroidView
                val provider = ProcessCameraProvider.getInstance(context).get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(view.surfaceProvider)
                }
                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture
                )
            }
        )

        when (val state = uiState) {
            is CameraUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            is CameraUiState.Success -> LaunchedEffect(state.photo) { onPhotoSaved(state.photo.filePath) }
            is CameraUiState.Error -> Text(
                text = stringResource(id = R.string.camera_error_generic),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.TopCenter).padding(16.dp)
            )
            is CameraUiState.Idle -> Unit
        }

        Button(
            onClick = {
                imageCapture.takePicture(
                    Executors.newSingleThreadExecutor(),
                    object : ImageCapture.OnImageCapturedCallback() {
                        override fun onCaptureSuccess(image: ImageProxy) {
                            viewModel.onPhotoCaptured(image.toJpegBytes())
                            image.close()
                        }

                        override fun onError(exception: ImageCaptureException) {
                            viewModel.onPhotoCaptured(ByteArray(0))
                        }
                    }
                )
            },
            modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp)
        ) {
            Text(text = stringResource(id = R.string.camera_capture))
        }
    }
}

private fun ImageProxy.toJpegBytes(): ByteArray {
    val planes = image?.planes ?: return ByteArray(0)
    if (planes.size < 3) return ByteArray(0)
    val ySize = planes[0].buffer.remaining()
    val uSize = planes[1].buffer.remaining()
    val vSize = planes[2].buffer.remaining()
    val nv21 = ByteArray(ySize + uSize + vSize)
    planes[0].buffer.get(nv21, 0, ySize)
    val uBytes = ByteArray(uSize).also { planes[1].buffer.get(it) }
    val vBytes = ByteArray(vSize).also { planes[2].buffer.get(it) }
    var pos = ySize
    for (i in uBytes.indices) {
        nv21[pos++] = vBytes[i]
        nv21[pos++] = uBytes[i]
    }
    val out = ByteArrayOutputStream()
    YuvImage(nv21, ImageFormat.NV21, width, height, null)
        .compressToJpeg(Rect(0, 0, width, height), 90, out)
    return out.toByteArray()
}
