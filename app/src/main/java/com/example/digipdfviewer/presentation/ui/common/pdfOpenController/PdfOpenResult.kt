package com.example.digipdfviewer.presentation.ui.common.pdfOpenController

import android.net.Uri

sealed interface PdfOpenResult {

    data class Success(
        val uri: Uri
    ) : PdfOpenResult

    data class PasswordRequired(
        val uri: Uri,
        val fileName: String
    ) : PdfOpenResult

    data class Error(
        val throwable: Throwable
    ) : PdfOpenResult
}