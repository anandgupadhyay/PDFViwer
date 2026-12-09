package com.example.digipdfviewer.presentation.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.digipdfviewer.R

@Composable
fun PdfGoToPageView(
    totalPages: Int,
    onDismiss: () -> Unit,
    onPageSelected: (Int) -> Unit
) {

    var pageText by remember {
        mutableStateOf("")
    }

    var showInvalidPageError by remember {
        mutableStateOf(false)
    }

    /*
     * Done is enabled only when user has entered something.
     */
    val isDoneEnabled = pageText.isNotBlank()

    /*
     * ----------------------------------------------------
     * FULL SCREEN OVERLAY
     * ----------------------------------------------------
     *
     * Tapping outside the dialog closes it.
     */
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Color.Black.copy(alpha = 0.35f)
            )
            .clickable(
                onClick = onDismiss
            )
    ) {

        /*
         * ----------------------------------------------------
         * CENTER DIALOG
         * ----------------------------------------------------
         */
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 24.dp,
                    vertical = 40.dp
                )
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp)
                )
                /*
                 * Consume clicks inside the dialog.
                 */
                .clickable(
                    onClick = {}
                )
        ) {

            /*
             * ------------------------------------------------
             * TOP BAR
             * ------------------------------------------------
             */
            Box(
                modifier = Modifier.fillMaxSize()
            ) {

                /*
                 * --------------------------------------------
                 * CANCEL
                 * --------------------------------------------
                 */
                Text(
                    text = stringResource(R.string.cancel),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(
                            start = 16.dp,
                            top = 12.dp
                        )
                        .clickable(
                            onClick = onDismiss
                        )
                )

                /*
                 * --------------------------------------------
                 * TITLE
                 * --------------------------------------------
                 */
                Text(
                    text = stringResource(R.string.go_to_page),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(
                            top = 12.dp
                        )
                )

                /*
                 * --------------------------------------------
                 * DONE
                 * --------------------------------------------
                 */
                Text(
                    text = stringResource(R.string.done),
                    color = if (isDoneEnabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.tertiary
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(
                            end = 16.dp,
                            top = 12.dp
                        )
                        .then(
                            if (isDoneEnabled) {
                                Modifier.clickable {

                                    val pageNumber =
                                        pageText.toIntOrNull()

                                    if (
                                        pageNumber != null &&
                                        pageNumber in 1..totalPages
                                    ) {

                                        /*
                                         * Convert PDF page number
                                         * to zero-based index.
                                         */
                                        onPageSelected(
                                            pageNumber - 1
                                        )

                                    } else {

                                        /*
                                         * Invalid page:
                                         * keep dialog open.
                                         */
                                        showInvalidPageError = true
                                    }
                                }
                            } else {
                                Modifier
                            }
                        )
                )

                /*
                 * --------------------------------------------
                 * PAGE INPUT
                 * --------------------------------------------
                 */
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 24.dp,
                            end = 24.dp,
                            top = 72.dp
                        )
                ) {

                    OutlinedTextField(
                        value = pageText,

                        onValueChange = { value ->

                            /*
                             * Accept only numbers 0-9.
                             *
                             * This also protects against pasted
                             * non-numeric text.
                             */
                            val numericValue =
                                value.filter { character ->
                                    character.isDigit()
                                }

                            pageText = numericValue

                            /*
                             * When the user changes the input,
                             * clear the previous invalid state.
                             */
                            showInvalidPageError = false
                        },

                        modifier = Modifier.fillMaxWidth(),

                        singleLine = true,

                        placeholder = {
                            Text(
                                text = "${stringResource(R.string.page)} 1 - $totalPages"
                            )
                        },

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )

                    /*
                     * ----------------------------------------
                     * INVALID PAGE ERROR
                     * ----------------------------------------
                     */
                    if (showInvalidPageError) {

                        Text(
                            text = stringResource(R.string.invalid_page_number),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(
                                start = 4.dp,
                                top = 6.dp
                            )
                        )
                    }
                }
            }
        }
    }
}