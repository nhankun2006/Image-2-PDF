package com.anonymous.imagetopdf

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.FileProvider
import com.anonymous.imagetopdf.ui.HomeScreen
import com.anonymous.imagetopdf.ui.MainViewModel
import com.anonymous.imagetopdf.ui.theme.ImageToPdfTheme
import java.io.File

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private var pendingCameraUri: Uri? = null

    private val pickImagesLauncher = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addImages(uris)
        }
    }

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        pendingCameraUri = null
        if (success && uri != null) {
            viewModel.addImages(listOf(uri))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsState()

            ImageToPdfTheme {
                HomeScreen(
                    state = state,
                    onPickGallery = { pickImagesLauncher.launch("image/*") },
                    onTakePhoto = ::launchCamera,
                    onMoveUp = viewModel::moveUp,
                    onMoveDown = viewModel::moveDown,
                    onRotate = viewModel::rotateImage,
                    onRemove = viewModel::removeImage,
                    onClearAll = viewModel::clearImages,
                    onConfigChange = viewModel::updateConfig,
                    onGeneratePdf = {
                        viewModel.generatePdf(this) { pdfFile ->
                            sharePdf(pdfFile)
                        }
                    },
                    onDismissError = viewModel::dismissError
                )
            }
        }
    }

    private fun launchCamera() {
        val photoDir = File(cacheDir, "camera_photos")
        if (photoDir.exists()) {
            photoDir.listFiles()?.forEach { it.delete() }
        }
        photoDir.mkdirs()

        val photoFile = File(photoDir, "camera_photo_${System.currentTimeMillis()}.jpg")
        val authority = "${packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(this, authority, photoFile)
        pendingCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    private fun sharePdf(pdfFile: File) {
        val authority = "${packageName}.fileprovider"
        val contentUri = FileProvider.getUriForFile(this, authority, pdfFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Share PDF Document"))
    }
}
