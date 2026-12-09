package com.example.digipdfviewer.presentation.ui.view

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.digipdfviewer.R
import com.example.digipdfviewer.presentation.ui.common.AppTextButton
import com.example.digipdfviewer.presentation.ui.common.AppTextTitle
import com.example.digipdfviewer.presentation.ui.theme.Dimen
import com.example.digipdfviewer.presentation.ui.theme.FontManrope

/**
 * ------------------------------------------------------------
 * OPEN DOCUMENTS VIEW
 * ------------------------------------------------------------
 *
 * Custom centered overlay.
 *
 * Header:
 *
 * Done                         Open Documents              Close All
 *
 * List:
 *
 * 📄  My Document
 *     .pdf                                      ✓
 *
 * 📄  Another Document
 *     .pdf
 *
 * Behavior:
 *
 * - Done -> close
 * - Outside -> close
 * - Close All -> clear list and close
 * - PDF row -> open selected PDF and close
 */
@Composable
fun PdfOpenDocumentsView(
    documents: List<OpenPdfDocument>,
    currentUri: Uri,
    onDismiss: () -> Unit,
    onDocumentSelected: (OpenPdfDocument) -> Unit,
    onCloseAll: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.onSurface.copy(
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
                        MaterialTheme
                            .colorScheme
                            .surface,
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

                if (documents.isEmpty()) {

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
                            text = stringResource(R.string.no_open_documents),
                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant,
                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium
                        )
                    }

                } else {

                    /*
                     * ------------------------------------------------
                     * DOCUMENT LIST
                     * ------------------------------------------------
                     */
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                    ) {

                        itemsIndexed(
                            items = documents,
                            key = { _, document ->
                                document.uri.toString()
                            }
                        ) { _, document ->

                            PdfOpenDocumentRow(
                                document = document,

                                isCurrent =
                                    document.uri == currentUri,

                                onClick = {
                                    onDocumentSelected(
                                        document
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
                        start = Dimen.dimen16,
                        top = Dimen.dimen3
                    ),
                text = stringResource(R.string.done),
                horizontalPadding = Dimen.dimen12
            ){
                onDismiss()
            }

            /*
             * --------------------------------------------------------
             * CENTER TITLE
             * --------------------------------------------------------
             */
            AppTextTitle(
                modifier = Modifier
                    .align(
                        Alignment.TopCenter
                    )
                    .padding(
                        top = 12.dp
                    ),
                text = stringResource(R.string.open_documents)
            )

            /*
             * --------------------------------------------------------
             * CLOSE ALL
             * --------------------------------------------------------
             */
            AppTextButton(
                modifier = Modifier
                    .align(
                        Alignment.TopEnd
                    )
                    .padding(
                        top = Dimen.dimen3,
                        end = Dimen.dimen16
                    ),
                text = stringResource(R.string.close_all),
                horizontalPadding = Dimen.dimen12
            ){
                onCloseAll()
            }
        }
    }
}

/**
 * ------------------------------------------------------------
 * OPEN PDF DOCUMENT ROW
 * ------------------------------------------------------------
 */
@Composable
fun PdfOpenDocumentRow(
    document: OpenPdfDocument,
    isCurrent: Boolean,
    onClick: () -> Unit
) {

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick
            )
            .padding(
                horizontal = Dimen.dimen20,
                vertical = Dimen.dimen12
            ),
        shape = RoundedCornerShape(Dimen.dimen7),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = Dimen.dimen7
        ),

        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ){
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = Dimen.dimen16,
                    vertical = Dimen.dimen14
                ),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            /*
             * --------------------------------------------------------
             * PDF PAGE / DOCUMENT ICON
             * --------------------------------------------------------
             */
            Icon(
                imageVector =
                    Icons.Default.Description,

                contentDescription =
                    "PDF document",

                tint =
                    MaterialTheme
                        .colorScheme
                        .primary,

                modifier = Modifier
                    .width(Dimen.dimen32)
                    .height(Dimen.dimen40)
            )

            Spacer(
                modifier = Modifier.width(Dimen.dimen14)
            )

            /*
             * --------------------------------------------------------
             * PDF TITLE + EXTENSION
             * --------------------------------------------------------
             */
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = document.title
                        .removeSuffix(".pdf")
                        .removeSuffix(".PDF"),
                    fontSize = Dimen.txt12,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontFamily = FontManrope
                )

                Spacer(
                    modifier = Modifier.height(Dimen.dimen2)
                )

                Text(
                    text = ".pdf",
                    color = MaterialTheme.colorScheme.tertiary,
                    style =
                        MaterialTheme
                            .typography
                            .bodySmall
                )
            }

            /*
             * --------------------------------------------------------
             * CURRENT DOCUMENT CHECK MARK
             * --------------------------------------------------------
             */
            if (isCurrent) {

                Icon(
                    imageVector =
                        Icons.Default.Check,

                    contentDescription =
                        "Currently open",

                    tint = MaterialTheme.colorScheme.primary,

                    modifier = Modifier
                        .width(24.dp)
                        .height(24.dp)
                )
            }
        }
    }
}