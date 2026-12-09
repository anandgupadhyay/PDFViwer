package com.example.digipdfviewer.framework.data.model

data class PdfSaveOptions(
    val fileName: String,
    val pageSize: PdfPageSize,
    val imageQuality: ImageQuality,
    val compression: Compression,
    val saveLocation: SaveLocation
)
