package com.example.digipdfviewer.presentation.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.ui.res.stringResource
import com.example.digipdfviewer.R
import com.example.digipdfviewer.presentation.ui.common.AppTextButton
import com.example.digipdfviewer.presentation.ui.theme.FontManrope

/**
 * ------------------------------------------------------------
 * BOOKMARKS VIEW
 * ------------------------------------------------------------
 *
 * Custom centered overlay.
 *
 * - Tap outside -> close
 * - Done -> close
 * - Bookmarks title centered
 * - Bookmarked pages listed below
 * - Tap page -> close and navigate to page
 */
@Composable
fun PdfBookmarksView(
    bookmarkedPages: Set<Int>,
    onDismiss: () -> Unit,
    onPageSelected: (Int) -> Unit
) {

    /*
     * Sort pages so they always appear in PDF order.
     */
    val sortedBookmarkedPages =
        remember(bookmarkedPages) {
            bookmarkedPages.sorted()
        }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Color.Black.copy(
                    alpha = 0.35f
                )
            )
            .clickable(
                onClick = onDismiss
            )
    ) {

        /*
         * --------------------------------------------------------
         * DIALOG CONTAINER
         * --------------------------------------------------------
         */
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 24.dp,
                    vertical = 40.dp
                )
                .background(
                    color =
                        MaterialTheme.colorScheme.surface,
                    shape =
                        RoundedCornerShape(8.dp)
                )
                .align(Alignment.Center)
                .clickable(
                    onClick = {}
                )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = 52.dp,
                        bottom = 24.dp
                    )
            ) {

                if (sortedBookmarkedPages.isEmpty()) {

                    /*
                     * ------------------------------------------------
                     * EMPTY STATE
                     * ------------------------------------------------
                     */
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 24.dp,
                                vertical = 32.dp
                            ),
                        contentAlignment =
                            Alignment.Center
                    ) {

                        Text(
                            text = stringResource(R.string.no_bookmarked_pages),
                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant,
                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium,
                            fontFamily = FontManrope
                        )
                    }

                } else {

                    /*
                     * ------------------------------------------------
                     * BOOKMARKED PAGE LIST
                     * ------------------------------------------------
                     */
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(
                                300.dp
                            )
                    ) {

                        items(
                            items = sortedBookmarkedPages,
                            key = {
                                it
                            }
                        ) { pageIndex ->

                            PdfBookmarkedPageRow(
                                pageIndex = pageIndex,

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

            /*
             * --------------------------------------------------------
             * DONE BUTTON
             * --------------------------------------------------------
             */
            AppTextButton(
                modifier = Modifier
                    .align(
                        Alignment.TopStart
                    )
                    .padding(
                        start = 16.dp,
                        top = 5.dp
                    )
                    .clickable(
                        onClick = onDismiss
                    ),
                text = stringResource(R.string.done)
            ) {
                onDismiss()
            }

            /*
             * --------------------------------------------------------
             * TITLE
             * --------------------------------------------------------
             */
            Text(
                text = stringResource(R.string.bookmarks),

                color =
                    MaterialTheme.colorScheme.onSurface,

                style =
                    MaterialTheme.typography.titleMedium,
                fontFamily = FontManrope,

                modifier = Modifier
                    .align(
                        Alignment.TopCenter
                    )
                    .padding(
                        top = 12.dp
                    )
            )
        }
    }
}

/**
 * ------------------------------------------------------------
 * BOOKMARKED PAGE ROW
 * ------------------------------------------------------------
 *
 * Example:
 *
 *     🔖  Page 5
 *
 * Page index is zero-based internally, therefore:
 *
 * pageIndex = 4
 *
 * is displayed as:
 *
 * Page 5
 */
@Composable
fun PdfBookmarkedPageRow(
    pageIndex: Int,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick
            )
            .padding(
                horizontal = 20.dp,
                vertical = 14.dp
            ),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        /*
         * Bookmark icon.
         */
        Icon(
            imageVector =
                Icons.Default.Bookmark,

            contentDescription =
                "Bookmarked page",

            tint =
                MaterialTheme
                    .colorScheme
                    .onSurface,

            modifier = Modifier
                .width(24.dp)
        )

        Spacer(
            modifier = Modifier.width(12.dp)
        )

        /*
         * Page number.
         */
        Text(
            text = "${stringResource(R.string.page)} ${pageIndex + 1}",

            color =
                MaterialTheme
                    .colorScheme
                    .onSurface,

            style =
                MaterialTheme
                    .typography
                    .bodyLarge
        )
    }
}