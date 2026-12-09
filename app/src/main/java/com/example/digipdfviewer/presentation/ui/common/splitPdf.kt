package com.example.digipdfviewer.presentation.ui.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri

fun splitPdf(
    context: Context,
    sourceUri: Uri,
    selectedPageIndexes: List<Int>,
    destinationUri: Uri
): Result<Unit> {

    return try {

        if (selectedPageIndexes.isEmpty()) {
            throw IllegalArgumentException(
                "No pages selected."
            )
        }

        val inputDescriptor =
            context.contentResolver.openFileDescriptor(
                sourceUri,
                "r"
            )
                ?: throw IllegalStateException(
                    "Unable to open source PDF."
                )

        inputDescriptor.use { parcelFileDescriptor ->

            PdfRenderer(
                parcelFileDescriptor
            ).use { renderer ->

                val outputDocument =
                    PdfDocument()

                try {

                    selectedPageIndexes.forEachIndexed {
                            outputIndex,
                            sourcePageIndex ->

                        if (
                            sourcePageIndex !in
                            0 until renderer.pageCount
                        ) {
                            return@forEachIndexed
                        }

                        renderer
                            .openPage(sourcePageIndex)
                            .use { sourcePage ->

                                /*
                                 * Render the source page at its
                                 * original pixel dimensions.
                                 */
                                val width =
                                    sourcePage.width

                                val height =
                                    sourcePage.height

                                val bitmap =
                                    Bitmap.createBitmap(
                                        width,
                                        height,
                                        Bitmap.Config.ARGB_8888
                                    )

                                bitmap.eraseColor(
                                    Color.WHITE
                                )

                                sourcePage.render(
                                    bitmap,
                                    null,
                                    null,
                                    PdfRenderer
                                        .Page.RENDER_MODE_FOR_PRINT
                                )

                                val pageInfo =
                                    PdfDocument.PageInfo.Builder(
                                        width,
                                        height,
                                        outputIndex + 1
                                    ).create()

                                val outputPage =
                                    outputDocument.startPage(
                                        pageInfo
                                    )

                                val canvas =
                                    outputPage.canvas

                                canvas.drawColor(
                                    Color.WHITE
                                )

                                canvas.drawBitmap(
                                    bitmap,
                                    0f,
                                    0f,
                                    null
                                )

                                outputDocument.finishPage(
                                    outputPage
                                )

                                bitmap.recycle()
                            }
                    }

                    context.contentResolver
                        .openOutputStream(
                            destinationUri,
                            "w"
                        )
                        ?.use { outputStream ->

                            outputDocument.writeTo(
                                outputStream
                            )
                        }
                        ?: throw IllegalStateException(
                            "Unable to create output file."
                        )

                } finally {

                    outputDocument.close()
                }
            }
        }

        Result.success(Unit)

    } catch (e: Exception) {

        Result.failure(e)
    }
}