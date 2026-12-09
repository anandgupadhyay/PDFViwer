package com.example.digipdfviewer.presentation.ui.view

import android.graphics.Bitmap
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.digipdfviewer.R
import kotlin.math.roundToInt

@Composable
fun PdfEditableThumbnailItem(
    pageNumber: Int,
    bitmap: Bitmap,
    isDeleting: Boolean,
    isDragging: Boolean,
    isDragPlaceholder: Boolean,
    dragOffsetPx: Float,
    onDelete: () -> Unit,
    onDeleteButtonClicked: () -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val deleteWidth = 64.dp

    val contentOffset by animateDpAsState(
        targetValue = if (isDeleting) {
            -deleteWidth
        } else {
            0.dp
        },
        animationSpec = spring(),
        label = "deleteSwipe"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(116.dp)
            .clipToBounds()
            .zIndex(
                if (isDragging) {
                    100f
                } else {
                    0f
                }
            )
            .alpha(
                if (isDragPlaceholder) {
                    0f
                } else {
                    1f
                }
            )
    ) {

        /*
         * --------------------------------------------------------
         * DELETE BACKGROUND
         * --------------------------------------------------------
         */
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(deleteWidth)
                .fillMaxHeight()
                .clip(
                    RoundedCornerShape(
                        topEnd = 8.dp,
                        bottomEnd = 8.dp
                    )
                )
                .background(Color.Red),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete page",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }

        /*
         * --------------------------------------------------------
         * MAIN ROW
         * --------------------------------------------------------
         *
         * IMPORTANT:
         *
         * When deleting, reduce the actual layout width by
         * deleteWidth before applying the offset.
         *
         * This prevents the Row's clickable area from covering
         * the red delete area.
         */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    end = if (isDeleting) {
                        deleteWidth
                    } else {
                        0.dp
                    }
                )
                .offset(
                    x = contentOffset
                )
                .offset {
                    IntOffset(
                        x = 0,
                        y = if (isDragging) {
                            dragOffsetPx.roundToInt()
                        } else {
                            0
                        }
                    )
                }
                .height(116.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable(
                    enabled = isDeleting
                ) {
                    /*
                     * Delete action is visible.
                     *
                     * Clicking anywhere on the visible row
                     * hides the delete action.
                     */
                    onDeleteButtonClicked()
                }
                .padding(
                    horizontal = 8.dp,
                    vertical = 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            /*
             * ----------------------------------------------------
             * DELETE BUTTON
             * ----------------------------------------------------
             */
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(
                        RoundedCornerShape(50)
                    )
                    .background(Color.Red)
                    .clickable {
                        onDeleteButtonClicked()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "−",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            /*
             * ----------------------------------------------------
             * THUMBNAIL
             * ----------------------------------------------------
             */
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Page $pageNumber",
                modifier = Modifier
                    .padding(start = 12.dp)
                    .height(100.dp)
                    .width(75.dp),
                contentScale = ContentScale.Fit
            )

            /*
             * ----------------------------------------------------
             * PAGE NUMBER
             * ----------------------------------------------------
             */
            Text(
                text = "${stringResource(R.string.page)} $pageNumber",
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            /*
             * ----------------------------------------------------
             * DRAG HANDLE
             * ----------------------------------------------------
             */
            Icon(
                imageVector = Icons.Default.DragHandle,
                contentDescription = "Drag page",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp)
            )
        }

        /*
         * --------------------------------------------------------
         * DELETE ACTION
         * --------------------------------------------------------
         *
         * This area now occupies the right 64.dp and is outside
         * the Row's actual hit-test bounds.
         */
        if (isDeleting) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(deleteWidth)
                    .height(116.dp)
                    .clickable {
                        onDelete()
                    }
            )
        }
    }
}