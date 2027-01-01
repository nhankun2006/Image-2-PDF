package com.anonymous.imagetopdf.model

import android.net.Uri

data class ImageItem(
    val id: Long,
    val uri: Uri,
    val rotation: Int = 0
)

enum class PageSize(val label: String) {
    A4("A4"),
    Letter("Letter"),
    FitImage("Fit Image")
}

enum class Orientation(val label: String) {
    Portrait("Portrait"),
    Landscape("Landscape")
}

enum class CompressionMode(val label: String) {
    Origin("Origin"),
    Decompress("Decompress")
}

enum class CompressionQuality(val label: String) {
    Low("Low"),
    Medium("Medium"),
    High("High")
}

data class PdfConfig(
    val pageSize: PageSize = PageSize.A4,
    val orientation: Orientation = Orientation.Portrait,
    val compressionMode: CompressionMode = CompressionMode.Origin,
    val quality: CompressionQuality = CompressionQuality.High
)

data class UiState(
    val images: List<ImageItem> = emptyList(),
    val config: PdfConfig = PdfConfig(),
    val isGenerating: Boolean = false,
    val progress: Float = 0f,
    val errorMessage: String? = null
)
