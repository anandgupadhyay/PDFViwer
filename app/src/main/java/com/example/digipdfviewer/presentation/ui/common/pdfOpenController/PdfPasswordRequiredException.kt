package com.example.digipdfviewer.presentation.ui.common.pdfOpenController

import android.net.Uri

class PdfPasswordRequiredException(
    val pdfUri: Uri
) : Exception()