package com.example.digipdfviewer.presentation.ui.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.digipdfviewer.R

/**
 * ------------------------------------------------------------
 * SEARCH RESULT ITEM
 * ------------------------------------------------------------
 *
 * Example:
 *
 * [document icon] Page 2
 *                  6 occurrences
 */
@Composable
fun PdfSearchResultItem(
    result: PdfSearchPageResult,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick
            )
            .padding(
                horizontal = 8.dp,
                vertical = 10.dp
            )
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                tint = MaterialTheme
                    .colorScheme
                    .onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Text(
                text = "${stringResource(R.string.page)} ${result.pageIndex + 1}",
                color = MaterialTheme
                    .colorScheme
                    .onSurface,
                style = MaterialTheme
                    .typography
                    .bodyLarge
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 34.dp,
                    top = 4.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.Default.FormatListNumbered,
                contentDescription = null,
                tint = MaterialTheme
                    .colorScheme
                    .onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text(
                text = "${result.matchCount} " +
                        if (result.matchCount == 1) {
                            stringResource(R.string.occurrence)
                        } else {
                            stringResource(R.string.occurrences)
                        },
                color = MaterialTheme
                    .colorScheme
                    .onSurfaceVariant,
                style = MaterialTheme
                    .typography
                    .bodyMedium
            )
        }
    }
}