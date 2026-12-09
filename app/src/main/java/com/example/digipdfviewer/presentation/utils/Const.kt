package com.example.digipdfviewer.presentation.utils

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Const {

    fun Context.toast(message: String){
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private const val DEFAULT_FOLDER_NAME = "Selected location"

    /**
     * Returns the folder name represented by either:
     *
     * 1. A document/file Uri from CreateDocument()
     * 2. A tree Uri from OpenDocumentTree()
     *
     * Examples:
     *
     * Document Uri:
     * content://com.android.externalstorage.documents/document/primary%3APdf%2FTest.pdf
     *
     * Tree Uri:
     * content://com.android.externalstorage.documents/tree/primary%3APdf
     *
     * Result:
     * Pdf
     */
    fun getFolderNameFromUri(
        uri: Uri
    ): String {

        return try {

            /*
             * =====================================================
             * TREE URI
             * =====================================================
             *
             * Used by:
             *
             * ActivityResultContracts.OpenDocumentTree()
             */
            if (DocumentsContract.isTreeUri(uri)) {

                val treeDocumentId =
                    DocumentsContract.getTreeDocumentId(uri)

                val decodedId =
                    Uri.decode(treeDocumentId)

                val folderName =
                    decodedId
                        .substringAfterLast(':')
                        .substringAfterLast('/')

                return folderName.ifBlank {
                    DEFAULT_FOLDER_NAME
                }
            }


            /*
             * =====================================================
             * DOCUMENT / FILE URI
             * =====================================================
             *
             * Used by:
             *
             * ActivityResultContracts.CreateDocument()
             */
            val documentId =
                DocumentsContract.getDocumentId(uri)

            val decodedId =
                Uri.decode(documentId)

            /*
             * Example:
             *
             * primary:Pdf/MyDocument.pdf
             *
             * Remove the filename:
             *
             * primary:Pdf
             */
            val folderPath =
                decodedId.substringBeforeLast(
                    '/',
                    missingDelimiterValue = ""
                )

            if (folderPath.isBlank()) {
                return DEFAULT_FOLDER_NAME
            }

            val folderName =
                folderPath
                    .substringAfterLast(':')
                    .substringAfterLast('/')

            folderName.ifBlank {
                DEFAULT_FOLDER_NAME
            }

        } catch (_: Exception) {

            DEFAULT_FOLDER_NAME
        }
    }

    fun createDefaultPdfFileName(): String {
        return SimpleDateFormat(
            "yyyy_MM_dd_HHmm",
            Locale.getDefault()
        ).format(Date()).let {
            "Scan_$it"
        }
    }
}