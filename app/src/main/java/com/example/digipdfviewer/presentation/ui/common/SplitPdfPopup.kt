package com.example.digipdfviewer.presentation.ui.common

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.digipdfviewer.R
import com.example.digipdfviewer.presentation.ui.theme.Dimen

@Composable
fun SplitPdfPopup(
    pages: List<Bitmap>,
    selectedPages: List<Int>,
    onDismiss: () -> Unit,
    onPageSelected: (Int) -> Unit,
    onSplit: () -> Unit
) {

    /*
     * ------------------------------------------------------------
     * DARK BACKGROUND
     * ------------------------------------------------------------
     */
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.40f)
            )
            .clickable(
                onClick = onDismiss
            )
    ) {

        /*
         * --------------------------------------------------------
         * CENTER POPUP
         * --------------------------------------------------------
         */
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = Dimen.dimen18,
                    vertical = Dimen.dimen32
                )
                .align(Alignment.Center)
                .clip(
                    RoundedCornerShape(Dimen.dimen12)
                )
                .background(
                    MaterialTheme.colorScheme.surface
                )
                .clickable(
                    onClick = {}
                )
        ) {

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                /*
                 * ------------------------------------------------
                 * TOP BAR
                 * ------------------------------------------------
                 */
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimen.dimen52)
                ) {

                    /*
                     * Cancel
                     */
                    Text(
                        text = stringResource(R.string.cancel),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = Dimen.txt15,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = Dimen.dimen16)
                            .clickable(
                                onClick = onDismiss
                            )
                    )

                    /*
                     * Center title
                     */
                    Text(
                        text = stringResource(R.string.split_pdf),
                        color =
                            MaterialTheme.colorScheme.onSurface,
                        fontSize = Dimen.txt16,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.Center)
                    )

                    /*
                     * Split
                     */
                    Text(
                        text = stringResource(R.string.split),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = Dimen.txt15,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = Dimen.dimen16)
                            .clickable(
                                onClick = onSplit
                            )
                    )
                }

                /*
                 * Divider
                 */
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimen.dimen1)
                        .background(
                            MaterialTheme.colorScheme.onTertiary
                        )
                )

                Spacer(
                    modifier = Modifier.height(Dimen.dimen8)
                )

                /*
                 * ------------------------------------------------
                 * PAGE GRID
                 * ------------------------------------------------
                 *
                 * Adaptive automatically calculates columns.
                 *
                 * Example:
                 *
                 * small phone -> 2 columns
                 * large phone  -> 3 columns
                 * tablet       -> 4/5/6 columns
                 */
                LazyVerticalGrid(

                    columns =
                        GridCells.Adaptive(
                            minSize = Dimen.dimen105
                        ),

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimen.dimen500),

                    contentPadding =
                        PaddingValues(
                            start = Dimen.dimen12,
                            end = Dimen.dimen12,
                            top = Dimen.dimen8,
                            bottom = Dimen.dimen16
                        ),

                    horizontalArrangement =
                        Arrangement.spacedBy(Dimen.dimen10),

                    verticalArrangement =
                        Arrangement.spacedBy(Dimen.dimen12)
                ) {

                    itemsIndexed(
                        items = pages,
                        key = { index, _ ->
                            index
                        }
                    ) { pageIndex, bitmap ->

                        SplitPdfPopupPage(
                            pageIndex = pageIndex,
                            bitmap = bitmap,
                            selected =
                                selectedPages.contains(
                                    pageIndex
                                ),
                            onClick = {

                                onPageSelected(
                                    pageIndex
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SplitPdfPopupPage(
    pageIndex: Int,
    bitmap: Bitmap,
    selected: Boolean,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimen.dimen145)
                .clip(
                    RoundedCornerShape(Dimen.dimen7)
                )
                .border(
                    width = if (selected) {
                        Dimen.dimen2
                    } else {
                        Dimen.dimen1
                    },
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.tertiary
                    },
                    shape = RoundedCornerShape(Dimen.dimen7)
                )
                .background(
                    MaterialTheme.colorScheme.surface
                )
        ) {

            Image(
                bitmap =
                    bitmap.asImageBitmap(),

                contentDescription =
                    "${stringResource(R.string.page)} ${pageIndex + 1}",

                contentScale =
                    ContentScale.Fit,

                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dimen.dimen5)
            )

            /*
             * Selection indicator.
             */
            Box(
                modifier = Modifier.padding(Dimen.dimen6)
                    .size(Dimen.dimen22)
                    .align(Alignment.TopEnd)
                    .clip(
                        RoundedCornerShape(Dimen.dimen4)
                    )
                    .background(
                        if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surface.copy(
                                alpha = 0.9f
                            )
                        }
                    )
                    .border(
                        width = Dimen.dimen1,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.tertiary
                        },
                        shape = RoundedCornerShape(Dimen.dimen4)
                    ),
                contentAlignment =
                    Alignment.Center
            ) {

                if (selected) {

                    Text(
                        text = "✓",
                        color = MaterialTheme.colorScheme.surface,
                        fontSize = Dimen.txt14,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(Dimen.dimen4)
        )

        Text(
            text = "${pageIndex + 1}",
            color = MaterialTheme.colorScheme.tertiary,
            fontSize = Dimen.txt12
        )
    }
}