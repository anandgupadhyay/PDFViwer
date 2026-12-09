package com.example.digipdfviewer.framework.data.model

import android.net.Uri

data class SavedPdfInfo(
    val uri: Uri,
    val fileName: String,
    val sizeBytes: Long,
    val pageCount: Int,
    val savedPath: String
)
