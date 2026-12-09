package com.example.digipdfviewer.presentation.ui.view

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.digipdfviewer.R
import com.example.digipdfviewer.presentation.ui.theme.Dimen
import com.example.digipdfviewer.presentation.ui.theme.FontManrope

@Composable
fun PdfOverflowMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,

    onFirstPage: () -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onLastPage: () -> Unit,

    onBookmark: () -> Unit,
    onThumbnails: () -> Unit,
    onGoToPage: () -> Unit,

    onVertical: () -> Unit,
    onHorizontal: () -> Unit,

    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onResetZoom: () -> Unit,

    onDocumentInfo: () -> Unit,
    onShare: () -> Unit,

    onSplitPDF: () -> Unit
) {
    // States to track which category section is expanded/collapsed inside the menu
    var isPageNavExpanded by remember { mutableStateOf(false) }
    var isDocToolsExpanded by remember { mutableStateOf(false) }
    var isScrollDirExpanded by remember { mutableStateOf(false) }
    var isZoomExpanded by remember { mutableStateOf(false) }
    var isAdditionalExpanded by remember { mutableStateOf(false) }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            /*
             * =========================================================
             * 1. PAGE NAVIGATION SECTION
             * =========================================================
             */
            PdfMenuSectionHeader(
                title = stringResource(R.string.page_navigation),
                isExpanded = isPageNavExpanded,
                onClick = { isPageNavExpanded = !isPageNavExpanded }
            )

            if (isPageNavExpanded) {
                PdfMenuItem(
                    text = stringResource(R.string.first_page),
                    icon = R.drawable.ic_first_page,
                    onClick = onFirstPage
                )
                PdfMenuItem(
                    text = stringResource(R.string.previous_page),
                    icon = R.drawable.ic_previouse,
                    onClick = onPreviousPage
                )
                PdfMenuItem(
                    text = stringResource(R.string.next_page),
                    icon = R.drawable.ic_next,
                    onClick = onNextPage
                )
                PdfMenuItem(
                    text = stringResource(R.string.last_page),
                    icon = R.drawable.ic_last_page,
                    onClick = onLastPage
                )
            }


            PdfMenuDivider()

            /*
             * =========================================================
             * 2. DOCUMENT TOOLS SECTION
             * =========================================================
             */
            PdfMenuSectionHeader(
                title = stringResource(R.string.document_tools),
                isExpanded = isDocToolsExpanded,
                onClick = { isDocToolsExpanded = !isDocToolsExpanded }
            )

            if (isDocToolsExpanded) {
                PdfMenuItem(
                    text = stringResource(R.string.bookmarks),
                    icon = R.drawable.ic_bookmark,
                    onClick = onBookmark
                )
                PdfMenuItem(
                    text = stringResource(R.string.thumbnails),
                    icon = R.drawable.ic_thumbnails,
                    onClick = onThumbnails
                )
                PdfMenuItem(
                    text = stringResource(R.string.go_to_page),
                    icon = R.drawable.ic_go_to_page,
                    onClick = onGoToPage
                )
                /*PdfMenuItem(
                    text = stringResource(R.string.split_pdf),
                    icon = R.drawable.ic_split,
                    onClick = onSplitPDF
                )*/
            }

            PdfMenuDivider()

            /*
             * =========================================================
             * 3. SCROLL DIRECTION SECTION
             * =========================================================
             */
            PdfMenuSectionHeader(
                title = stringResource(R.string.scroll_direction),
                isExpanded = isScrollDirExpanded,
                onClick = { isScrollDirExpanded = !isScrollDirExpanded }
            )

            if (isScrollDirExpanded) {
                // Highlightable or selectable tile style container matching your design image
                PdfMenuItem(
                    text = stringResource(R.string.vertical),
                    icon = R.drawable.ic_vertical,
                    onClick = onVertical
                )
                PdfMenuItem(
                    text = stringResource(R.string.horizontal),
                    icon = R.drawable.ic_horizontal,
                    onClick = onHorizontal
                )
            }
            PdfMenuDivider()

            /*
             * =========================================================
             * 4. ZOOM CONTROLS SECTION
             * =========================================================
             */
            PdfMenuSectionHeader(
                title = stringResource(R.string.zoom_controls),
                isExpanded = isZoomExpanded,
                onClick = { isZoomExpanded = !isZoomExpanded }
            )

            if (isZoomExpanded) {
                PdfMenuItem(
                    text = stringResource(R.string.zoom_in),
                    icon = R.drawable.ic_zoom,
                    onClick = onZoomIn
                )
                PdfMenuItem(
                    text = stringResource(R.string.zoom_out),
                    icon = R.drawable.ic_zoom_out,
                    onClick = onZoomOut
                )
                PdfMenuItem(
                    text = stringResource(R.string.reset_zoom),
                    icon = R.drawable.ic_reset,
                    onClick = onResetZoom
                )
            }
           // PdfMenuDivider()

            /*
             * =========================================================
             * 5. ADDITIONAL OPTIONS SECTION
             * =========================================================
             */
           /* PdfMenuSectionHeader(
                title = stringResource(R.string.additional_options),
                isExpanded = isAdditionalExpanded,
                onClick = { isAdditionalExpanded = !isAdditionalExpanded }
            )

            if (isAdditionalExpanded) {
                PdfMenuItem(
                    text = stringResource(R.string.document_info),
                    icon = R.drawable.ic_document_info,
                    onClick = onDocumentInfo
                )
                PdfMenuItem(
                    text = stringResource(R.string.share),
                    icon = R.drawable.ic_share_app,
                    onClick = onShare
                )
            }*/
        }
    }
}

/**
 * Collapsible section header item with up/down indicator arrow.
 */
@Composable
private fun PdfMenuSectionHeader(
    title: String,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            fontFamily = FontManrope,
            fontSize = Dimen.txt12
        )
        Icon(
            painter = painterResource(if (isExpanded) R.drawable.ic_collapse else R.drawable.ic_expand),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Tile-style menu item matching your preview screenshot selection state.
 */
@Composable
private fun PdfMenuTileItem(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(Dimen.dimen20),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontFamily = FontManrope
            )
        }
    }
}

/**
 * Standard PDF menu item.
 */
@Composable
private fun PdfMenuItem(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = {
            Text(
                text = text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = Dimen.txt12,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = FontManrope
            )
        },
        leadingIcon = {
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(Dimen.dimen20)
            )
        },
        onClick = onClick
    )
}

/**
 * Grey divider between menu sections.
 */
@Composable
private fun PdfMenuDivider() {
    HorizontalDivider(
        modifier = Modifier
            .padding(vertical = 4.dp)
            .height(1.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
    )
}