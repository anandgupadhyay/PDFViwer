package com.example.digipdfviewer.presentation.ui.common

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import com.example.digipdfviewer.presentation.ui.view.OpenPdfDocument
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun getPdfDocumentDetails(context: Context, uri: Uri): OpenPdfDocument {
    var title = uri.lastPathSegment ?: "Unknown PDF"
    var sizeBytes = 0L

    val cursor: Cursor? = context.contentResolver.query(
        uri,
        arrayOf(
            OpenableColumns.DISPLAY_NAME,
            OpenableColumns.SIZE
        ),
        null, null, null
    )

    cursor?.use {
        if (it.moveToFirst()) {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)

            if (nameIndex >= 0 && !it.isNull(nameIndex)) {
                title = it.getString(nameIndex)
            }
            if (sizeIndex >= 0 && !it.isNull(sizeIndex)) {
                sizeBytes = it.getLong(sizeIndex)
            }
        }
    }

    if (sizeBytes == 0L && uri.scheme == "file") {
        uri.path?.let { path ->
            val file = File(path)
            if (file.exists()) {
                sizeBytes = file.length()
            }
        }
    }

    return OpenPdfDocument(
        uri = uri,
        title = title,
        sizeBytes = sizeBytes,
        lastModified = System.currentTimeMillis()
    )
}

fun formatFileSize(sizeBytes: Long): String {
    if (sizeBytes <= 0) return "Unknown size"
    val kb = sizeBytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0

    return when {
        gb >= 1 -> String.format(Locale.getDefault(), "%.2f GB", gb)
        mb >= 1 -> String.format(Locale.getDefault(), "%.2f MB", mb)
        kb >= 1 -> String.format(Locale.getDefault(), "%.1f KB", kb)
        else -> "$sizeBytes B"
    }
}

fun formatTimestamp(timestamp: Long): String {
    if (timestamp <= 0) return ""
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

data class PdfFileMeta(
    val sizeBytes: Long
)

fun queryPdfFileMeta(context: Context, uri: Uri): PdfFileMeta {
    var sizeBytes = 0L

    try {
        val cursor: Cursor? = context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.SIZE),
            null, null, null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIndex >= 0 && !it.isNull(sizeIndex)) {
                    sizeBytes = it.getLong(sizeIndex)
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    if (sizeBytes <= 0) {
        try {
            if (uri.scheme == "file") {
                uri.path?.let { path ->
                    val file = File(path)
                    if (file.exists()) {
                        sizeBytes = file.length()
                    }
                }
            } else {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    sizeBytes = pfd.statSize
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    return PdfFileMeta(sizeBytes = sizeBytes)
}