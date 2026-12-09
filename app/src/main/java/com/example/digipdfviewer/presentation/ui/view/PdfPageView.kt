package com.example.digipdfviewer.presentation.ui.view

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

/**
 * ------------------------------------------------------------
 * PDF PAGE VIEW
 * ------------------------------------------------------------
 *
 * Displays:
 *
 * 1. PDF bitmap
 * 2. Yellow search highlights
 *
 * PdfRenderer returns match bounds in PDF points.
 * The bitmap is rendered at 2x, so the coordinates are
 * converted from PDF points -> bitmap pixels -> fitted
 * screen coordinates.
 */
@Composable
fun PdfPageView(
    bitmap: Bitmap,
    pageIndex: Int,
    highlightedPageIndex: Int?,
    highlightedMatches: List<PdfHighlightRect>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {

        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "PDF page",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        if (
            highlightedPageIndex == pageIndex &&
            highlightedMatches.isNotEmpty()
        ) {
            PdfHighlightOverlay(
                bitmap = bitmap,
                matches = highlightedMatches,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * ------------------------------------------------------------
 * PDF SEARCH HIGHLIGHT OVERLAY
 * ------------------------------------------------------------
 */
@Composable
fun PdfHighlightOverlay(
    bitmap: Bitmap,
    matches: List<PdfHighlightRect>,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
    ) {

        if (
            bitmap.width <= 0 ||
            bitmap.height <= 0
        ) {
            return@Canvas
        }

        /*
         * --------------------------------------------------------
         * Calculate ContentScale.Fit
         * --------------------------------------------------------
         */

        val bitmapWidth =
            bitmap.width.toFloat()

        val bitmapHeight =
            bitmap.height.toFloat()

        val scale =
            minOf(
                size.width / bitmapWidth,
                size.height / bitmapHeight
            )

        val displayedWidth =
            bitmapWidth * scale

        val displayedHeight =
            bitmapHeight * scale

        val offsetX =
            (size.width - displayedWidth) / 2f

        val offsetY =
            (size.height - displayedHeight) / 2f

        /*
         * The PDF is rendered at 2x:
         *
         * PDF points -> bitmap pixels
         *
         * Therefore:
         *
         * bitmapPixel = pdfPoint * 2
         */

        val renderScale = 2f

        matches.forEach { match ->

            val left =
                offsetX +
                        match.left *
                        renderScale *
                        scale

            val top =
                offsetY +
                        match.top *
                        renderScale *
                        scale

            val right =
                offsetX +
                        match.right *
                        renderScale *
                        scale

            val bottom =
                offsetY +
                        match.bottom *
                        renderScale *
                        scale

            drawRoundRect(
                color = Color.Yellow.copy(
                    alpha = 0.45f
                ),
                topLeft =
                    Offset(
                        x = left,
                        y = top
                    ),
                size =
                    Size(
                        width =
                            (right - left)
                                .coerceAtLeast(1f),
                        height =
                            (bottom - top)
                                .coerceAtLeast(1f)
                    ),
                cornerRadius =
                    CornerRadius(
                        x = 2.dp.toPx(),
                        y = 2.dp.toPx()
                    )
            )
        }
    }
}