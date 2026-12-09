
package com.example.digipdfviewer.presentation.ui.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.digipdfviewer.presentation.ui.common.queryPdfFileMeta
import kotlin.collections.orEmpty
import kotlin.compareTo
import kotlin.text.set

@Composable
fun PDFViewerApp(
    initialPdfUri: Uri? = null,
    onInitialPdfUriHandled: () -> Unit = {},
    onOpenPdf: (Uri) -> Unit = {}
) {
    val context = LocalContext.current

    var selectedPdfUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var openedDocuments by remember {
        mutableStateOf(
            loadOpenPdfDocuments(context).map { doc ->
                if (doc.sizeBytes == 0L || doc.lastModified == 0L) {
                    // Wrap in try-catch so missing permissions don't break loading
                    val meta = try {
                        queryPdfFileMeta(context, doc.uri)
                    } catch (e: Exception) {
                        null
                    }
                    doc.copy(
                        sizeBytes = meta?.sizeBytes ?: doc.sizeBytes,
                        lastModified = if (doc.lastModified == 0L) System.currentTimeMillis() else doc.lastModified
                    )
                } else {
                    doc
                }
            }
        )
    }

    var bookmarksByPdf by remember {
        mutableStateOf(loadPdfBookmarks(context))
    }


    fun openPdf(uri: Uri) {
        try {
            val title = getPdfDisplayName(context, uri)
            val meta = queryPdfFileMeta(context, uri)

            val existingDoc = openedDocuments.find {
                it.uri == uri
            }

            val document = OpenPdfDocument(
                uri = uri,
                title = title,
                sizeBytes = meta.sizeBytes,
                lastModified = existingDoc?.lastModified
                    ?.takeIf { it > 0L }
                    ?: System.currentTimeMillis()
            )

            val updatedDocuments = openedDocuments
                .filterNot { it.uri == uri } + document

            saveOpenPdfDocuments(context, updatedDocuments)
            openedDocuments = updatedDocuments
            selectedPdfUri = uri

        } catch (e: Exception) {
            e.printStackTrace()
            // Show a user-facing error message here.
        }
    }


    LaunchedEffect(initialPdfUri) {
        initialPdfUri?.let { uri ->
            openPdf(uri)
            onInitialPdfUriHandled()
        }
    }

    // PDF picker
    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            try {
                // Keep permission after the app is closed
                context.contentResolver.takePersistableUriPermission(
                    it,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                e.printStackTrace()
            }

            selectedPdfUri = it
            onOpenPdf(it)
        }
    }

    // Handle PDF received from another screen/app
    LaunchedEffect(initialPdfUri) {
        initialPdfUri?.let {
            selectedPdfUri = it
            onInitialPdfUriHandled()
        }
    }

    if (selectedPdfUri == null) {

        // Show only PDF selection button
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = {
                    pdfPicker.launch(arrayOf("application/pdf"))
                }
            ) {
                Text("Select PDF")
            }
        }

    } else {

        PdfViewerScreen(
            pdfUri = selectedPdfUri!!,

            onBack = {
                selectedPdfUri = null
            },

            // If your viewer supports opening another document
            onOpenDocument = { uri ->
                selectedPdfUri = uri
                onOpenPdf(uri)
            },

            // Replace these arguments with your existing
            // PdfViewerScreen dependencies if they are still required.
            onCloseAllDocuments = {
                selectedPdfUri = null
            },

            openedDocuments = openedDocuments,
            bookmarkedPages = bookmarksByPdf[selectedPdfUri!!.toString()].orEmpty(),

            onBookmarksChanged = { updatedBookmarks ->
                val pdfKey = selectedPdfUri!!.toString()
                val updatedBookmarksByPdf = bookmarksByPdf.toMutableMap().apply {
                    this[pdfKey] = updatedBookmarks
                }
                bookmarksByPdf = updatedBookmarksByPdf
                savePdfBookmarks(context = context, bookmarksByPdf = updatedBookmarksByPdf)
            },
            onOpenPdf = { uri ->
                selectedPdfUri = uri
                onOpenPdf(uri)
            }
        )
    }
}
