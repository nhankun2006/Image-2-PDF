package com.anonymous.imagetopdf

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.FileProvider
import androidx.core.content.IntentCompat
import com.anonymous.imagetopdf.ui.HomeScreen
import com.anonymous.imagetopdf.ui.MainViewModel
import com.anonymous.imagetopdf.ui.theme.ImageToPdfTheme
import java.io.File

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private var pendingCameraUri: Uri? = null

    private val pickImagesLauncher = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia()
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

        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }

        setContent {
            val state by viewModel.uiState.collectAsState()

            ImageToPdfTheme {
                HomeScreen(
                    state = state,
                    onPickGallery = {
                        pickImagesLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val mimeType = intent.type
        if (mimeType != null && !mimeType.startsWith("image/")) return

        val uris = when (intent.action) {
            Intent.ACTION_SEND_MULTIPLE -> {
                val streamUris = IntentCompat.getParcelableArrayListExtra(
                    intent,
                    Intent.EXTRA_STREAM,
                    Uri::class.java
                )
                if (!streamUris.isNullOrEmpty()) streamUris else extractClipDataUris(intent)
            }
            Intent.ACTION_SEND -> {
                val streamUri = IntentCompat.getParcelableExtra(
                    intent,
                    Intent.EXTRA_STREAM,
                    Uri::class.java
                )
                if (streamUri != null) listOf(streamUri) else extractClipDataUris(intent)
            }
            else -> emptyList()
        }

        if (uris.isNotEmpty()) {
            viewModel.addImages(uris)
        }
    }

    private fun extractClipDataUris(intent: Intent): List<Uri> {
        val clipData = intent.clipData ?: return emptyList()
        return buildList {
            for (i in 0 until clipData.itemCount) {
                clipData.getItemAt(i)?.uri?.let(::add)
            }
        }
    }

    private fun launchCamera() {
        val photoDir = File(cacheDir, "camera_photos")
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
