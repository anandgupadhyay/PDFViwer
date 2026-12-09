package com.example.digipdfviewer.presentation.ui.common

enum class ImagePdfPageSize {
    AUTO,
    A4,
    LETTER,
    LEGAL,
    A3
}

enum class ImagePdfOrientation {
    AUTO,
    PORTRAIT,
    LANDSCAPE
}

enum class ImagePdfMargins {
    NONE,
    SMALL,
    MEDIUM,
    LARGE
}

enum class ImagePdfFit {
    FIT,
    FILL,
    CENTER
}

enum class ImagePdfQuality {
    LOW,
    MEDIUM,
    HIGH,
    ORIGINAL
}

enum class ImagePdfSaveLocation {
    DOWNLOADS,
    CHOOSE_LOCATION
}

data class ImagePdfOptions(
    val fileName: String,
    val pageSize: ImagePdfPageSize,
    val orientation: ImagePdfOrientation,
    val margins: ImagePdfMargins,
    val imageFit: ImagePdfFit,
    val quality: ImagePdfQuality,

    val passwordProtection: Boolean = false,
    val password: String = "",
    val confirmPassword: String = "",

    val addPageNumbers: Boolean = false,

    val addWatermark: Boolean = false,
    val watermarkText: String = "",

    val saveLocation: ImagePdfSaveLocation =
        ImagePdfSaveLocation.DOWNLOADS
)