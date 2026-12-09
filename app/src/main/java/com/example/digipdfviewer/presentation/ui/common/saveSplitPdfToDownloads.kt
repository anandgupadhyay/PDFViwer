package com.example.digipdfviewer.presentation.ui.common

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File

/*
 * ---------------------------------------------------------
 * Save to Downloads
 * ---------------------------------------------------------
 */

fun saveSplitPdfToDownloads(
    context: Context,
    sourceUri: Uri,
    selectedPageIndexes: List<Int>,
    fileName: String
): Result<Uri> {

    return try {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            val values =
                ContentValues().apply {

                    put(
                        MediaStore.Downloads.DISPLAY_NAME,
                        fileName
                    )

                    put(
                        MediaStore.Downloads.MIME_TYPE,
                        "application/pdf"
                    )

                    put(
                        MediaStore.Downloads.RELATIVE_PATH,
                        "Download"
                    )

                    put(
                        MediaStore.Downloads.IS_PENDING,
                        1
                    )
                }

            val resolver =
                context.contentResolver

            val outputUri =
                resolver.insert(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    values
                )
                    ?: throw IllegalStateException(
                        "Unable to create file in Downloads."
                    )

            try {

                val result =
                    splitPdf(
                        context = context,
                        sourceUri = sourceUri,
                        selectedPageIndexes =
                            selectedPageIndexes,
                        destinationUri =
                            outputUri
                    )

                if (result.isSuccess) {

                    val completedValues =
                        ContentValues().apply {
                            put(
                                MediaStore.Downloads.IS_PENDING,
                                0
                            )
                        }

                    resolver.update(
                        outputUri,
                        completedValues,
                        null,
                        null
                    )

                    Result.success(outputUri)

                } else {

                    resolver.delete(
                        outputUri,
                        null,
                        null
                    )

                    Result.failure(
                        result.exceptionOrNull()
                            ?: IllegalStateException(
                                "Unable to save PDF."
                            )
                    )
                }

            } catch (e: Exception) {

                resolver.delete(
                    outputUri,
                    null,
                    null
                )

                Result.failure(e)
            }

        } else {

            /*
             * Android 9 and below.
             */
            val downloadsDirectory =
                Environment
                    .getExternalStoragePublicDirectory(
                        Environment
                            .DIRECTORY_DOWNLOADS
                    )

            if (!downloadsDirectory.exists()) {
                downloadsDirectory.mkdirs()
            }

            val outputFile =
                File(
                    downloadsDirectory,
                    fileName
                )

            val outputUri =
                Uri.fromFile(outputFile)

            val result =
                splitPdf(
                    context = context,
                    sourceUri = sourceUri,
                    selectedPageIndexes =
                        selectedPageIndexes,
                    destinationUri =
                        outputUri
                )

            if (result.isSuccess) {
                Result.success(outputUri)
            } else {
                Result.failure(
                    result.exceptionOrNull()
                        ?: IllegalStateException(
                            "Unable to save PDF."
                        )
                )
            }
        }

    } catch (e: Exception) {

        Result.failure(e)
    }
}