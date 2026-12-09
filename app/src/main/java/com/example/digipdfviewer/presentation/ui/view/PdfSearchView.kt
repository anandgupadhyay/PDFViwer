package com.example.digipdfviewer.presentation.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.digipdfviewer.R

/**
 * ------------------------------------------------------------
 * PDF SEARCH VIEW
 * ------------------------------------------------------------
 *
 * UI:
 *
 * Cancel Search
 *
 * [ Search ............ X Search ]
 *
 * Total 10 matches on 3 pages
 *
 * [page icon] Page 1
 * 4 occurrences
 *
 * [page icon] Page 2
 * 6 occurrences
 *
 * Tap outside -> close
 * Cancel -> close
 */
@Composable
fun PdfSearchView(
    query: String,
    results: List<PdfSearchPageResult>,
    isSearching: Boolean,
    errorMessage: String?,
    totalPages: Int,
    onQueryChanged: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
    onPageSelected: (PdfSearchPageResult) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    val focusRequester = remember {
        FocusRequester()
    }

    val hasQuery = query.isNotBlank()

    val totalMatches = results.sumOf {
        it.matchCount
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Color.Black.copy(alpha = 0.35f)
            )
            .clickable(
                onClick = {
                    keyboardController?.hide()
                    onDismiss()
                }
            )
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 24.dp,
                    vertical = 40.dp
                )
                .heightIn(
                    min = 220.dp,
                    max = 650.dp
                )
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp)
                )
                .align(Alignment.Center)
                .clickable(
                    onClick = {}
                )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = 52.dp,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 16.dp
                    )
            ) {

                /*
                 * ------------------------------------------------
                 * SEARCH FIELD
                 * ------------------------------------------------
                 */
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        onQueryChanged(it)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(
                            focusRequester
                        ),
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search"
                        )
                    },
                    trailingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            if (hasQuery) {
                                IconButton(
                                    onClick = {
                                        onClear()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search"
                                    )
                                }
                            }

                            Text(
                                text = stringResource(R.string.search),
                                color = if (hasQuery) {
                                    Color.Blue
                                } else {
                                    Color.Gray
                                },
                                style = MaterialTheme
                                    .typography
                                    .bodyMedium,
                                modifier = Modifier
                                    .padding(
                                        end = 12.dp
                                    )
                                    .clickable(
                                        enabled = hasQuery &&
                                                !isSearching,
                                        onClick = {
                                            keyboardController
                                                ?.hide()

                                            onSearch()
                                        }
                                    )
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (
                                hasQuery &&
                                !isSearching
                            ) {
                                keyboardController
                                    ?.hide()

                                onSearch()
                            }
                        }
                    )
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                /*
                 * ------------------------------------------------
                 * SEARCHING
                 * ------------------------------------------------
                 */
                if (isSearching) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                /*
                 * ------------------------------------------------
                 * ERROR
                 * ------------------------------------------------
                 */
                else if (errorMessage != null) {

                    Text(
                        text = errorMessage,
                        color = MaterialTheme
                            .colorScheme
                            .error,
                        style = MaterialTheme
                            .typography
                            .bodyMedium,
                        modifier = Modifier.padding(
                            horizontal = 8.dp
                        )
                    )
                }

                /*
                 * ------------------------------------------------
                 * SEARCH RESULT SUMMARY
                 * ------------------------------------------------
                 */
                else if (
                    query.isNotBlank() &&
                    results.isNotEmpty()
                ) {

                    Text(
                        text = "${stringResource(R.string.total)} $totalMatches " +
                                "matches on " +
                                "${results.size} ${stringResource(R.string.pages).lowercase()}",
                        color = MaterialTheme
                            .colorScheme
                            .onSurface,
                        style = MaterialTheme
                            .typography
                            .bodyMedium,
                        modifier = Modifier.padding(
                            horizontal = 8.dp,
                            vertical = 4.dp
                        )
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(
                            4.dp
                        )
                    ) {

                        items(
                            items = results,
                            key = {
                                it.pageIndex
                            }
                        ) { result ->

                            PdfSearchResultItem(
                                result = result,
                                onClick = {
                                    onPageSelected(
                                        result
                                    )
                                }
                            )
                        }
                    }
                }

                /*
                 * ------------------------------------------------
                 * NO RESULTS
                 * ------------------------------------------------
                 */
                else if (
                    query.isNotBlank() &&
                    !isSearching
                ) {

                    Text(
                        text = stringResource(R.string.no_matches_found),
                        color = MaterialTheme
                            .colorScheme
                            .onSurface,
                        style = MaterialTheme
                            .typography
                            .bodyMedium,
                        modifier = Modifier.padding(
                            8.dp
                        )
                    )
                }
            }

            /*
             * ----------------------------------------------------
             * CANCEL
             * ----------------------------------------------------
             */
            Text(
                text = stringResource(R.string.cancel),
                color = Color.Blue,
                style = MaterialTheme
                    .typography
                    .bodyLarge,
                modifier = Modifier
                    .align(
                        Alignment.TopStart
                    )
                    .padding(
                        start = 16.dp,
                        top = 12.dp
                    )
                    .clickable {
                        keyboardController
                            ?.hide()

                        onDismiss()
                    }
            )

            /*
             * ----------------------------------------------------
             * TITLE
             * ----------------------------------------------------
             */
            Text(
                text = stringResource(R.string.search),
                color = MaterialTheme
                    .colorScheme
                    .onSurface,
                style = MaterialTheme
                    .typography
                    .titleMedium,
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

    /*
     * Automatically focus the search field when opened.
     */
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }
}