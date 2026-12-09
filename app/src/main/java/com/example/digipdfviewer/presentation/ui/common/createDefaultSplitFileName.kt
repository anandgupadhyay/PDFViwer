package com.example.digipdfviewer.presentation.ui.common

fun createDefaultSplitFileName(
    originalName: String
): String {

    val baseName =
        originalName
            .removeSuffix(".pdf")
            .removeSuffix(".PDF")

    return "${baseName}_Split"
}