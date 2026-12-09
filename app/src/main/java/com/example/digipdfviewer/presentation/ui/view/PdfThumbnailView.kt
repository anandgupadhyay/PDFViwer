package com.example.digipdfviewer.presentation.ui.view

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.digipdfviewer.R
import com.example.digipdfviewer.presentation.ui.theme.FontManrope
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private data class EditablePdfPage(
    val id: Long,
    val originalIndex: Int,
    val bitmap: Bitmap
)

@Composable
fun PdfThumbnailView(
    pages: List<Bitmap>,
    currentPage: Int,
    onDismiss: () -> Unit,
    onPageSelected: (Int) -> Unit,
    onPagesChanged: (
        pages: List<Bitmap>,
        originalIndexes: List<Int>
    ) -> Unit
) {

    val localDensity = LocalDensity.current

    /*
     * ------------------------------------------------------------
     * EDIT MODE
     * ------------------------------------------------------------
     */
    var isEditMode by remember {
        mutableStateOf(false)
    }

    /*
     * ------------------------------------------------------------
     * SAVE LOADER
     * ------------------------------------------------------------
     */
    var isSaving by remember {
        mutableStateOf(false)
    }

    var showSaveConfirmationDialog by remember {
        mutableStateOf(false)
    }

    var showResetConfirmationDialog by remember {
        mutableStateOf(false)
    }

    /*
     * ------------------------------------------------------------
     * ORIGINAL EDIT SESSION
     * ------------------------------------------------------------
     *
     * This remains unchanged during the current edit session.
     */
    var originalPages by remember(pages) {
        mutableStateOf(
            pages.mapIndexed { index, bitmap ->
                EditablePdfPage(
                    id = index.toLong(),
                    originalIndex = index,
                    bitmap = bitmap
                )
            }
        )
    }

    /*
     * ------------------------------------------------------------
     * TEMPORARY EDIT LIST
     * ------------------------------------------------------------
     *
     * IMPORTANT:
     *
     * This list is NOT changed while dragging.
     *
     * It changes only:
     *
     * - delete
     * - reset
     * - cancel
     * - final drag release
     */
    var editablePages by remember(pages) {
        mutableStateOf(
            pages.mapIndexed { index, bitmap ->
                EditablePdfPage(
                    id = index.toLong(),
                    originalIndex = index,
                    bitmap = bitmap
                )
            }
        )
    }

    /*
     * ------------------------------------------------------------
     * CURRENT SWIPED PAGE
     * ------------------------------------------------------------
     */
    var deletingPageId by remember {
        mutableStateOf<Long?>(null)
    }

    /*
     * ------------------------------------------------------------
     * CURRENT DRAGGED PAGE
     * ------------------------------------------------------------
     *
     * This only identifies which page is being dragged.
     */
    var draggingPageId by remember {
        mutableStateOf<Long?>(null)
    }

    /*
     * ------------------------------------------------------------
     * FLOATING DRAG POSITION
     * ------------------------------------------------------------
     *
     * Absolute Y position inside the main panel.
     *
     * This belongs to the user's finger.
     *
     * It is intentionally NOT changed when LazyColumn scrolls.
     */
    var draggedVisualY by remember {
        mutableFloatStateOf(0f)
    }

    /*
     * ------------------------------------------------------------
     * DRAGGED ITEM HEIGHT
     * ------------------------------------------------------------
     */
    val dragItemHeightPx =
        with(localDensity) {
            116.dp.toPx()
        }

    /*
     * ------------------------------------------------------------
     * LAZY COLUMN POSITION
     * ------------------------------------------------------------
     */
    var editListTopY by remember {
        mutableFloatStateOf(0f)
    }

    /*
     * ------------------------------------------------------------
     * LAZY LIST STATE
     * ------------------------------------------------------------
     */
    val editListState = rememberLazyListState()

    val coroutineScope = rememberCoroutineScope()

    /*
     * ------------------------------------------------------------
     * AUTO SCROLL DIRECTION
     * ------------------------------------------------------------
     *
     * -1 = up
     *  0 = stop
     * +1 = down
     */
    var autoScrollDirection by remember {
        mutableFloatStateOf(0f)
    }

    /*
     * ------------------------------------------------------------
     * UPDATE AUTO SCROLL DIRECTION
     * ------------------------------------------------------------
     */
    fun updateAutoScrollDirection() {

        if (draggingPageId == null) {
            autoScrollDirection = 0f
            return
        }

        val viewportStart =
            editListTopY +
                    editListState
                        .layoutInfo
                        .viewportStartOffset

        val viewportEnd =
            editListTopY +
                    editListState
                        .layoutInfo
                        .viewportEndOffset

        val edgeThresholdPx =
            with(localDensity) {
                80.dp.toPx()
            }

        val draggedTop =
            draggedVisualY

        val draggedBottom =
            draggedVisualY +
                    dragItemHeightPx

        autoScrollDirection =
            when {

                /*
                 * ------------------------------------------------
                 * TOP EDGE
                 * ------------------------------------------------
                 */
                draggedTop <
                        viewportStart +
                        edgeThresholdPx -> {

                    /*
                     * Do not scroll above the first page.
                     *
                     * IMPORTANT:
                     *
                     * This only stops scrolling.
                     * It does NOT cancel the drag.
                     */
                    if (
                        editListState.firstVisibleItemIndex > 0
                    ) {
                        -1f
                    } else {
                        0f
                    }
                }

                /*
                 * ------------------------------------------------
                 * BOTTOM EDGE
                 * ------------------------------------------------
                 */
                draggedBottom >
                        viewportEnd -
                        edgeThresholdPx -> {

                    val lastVisibleIndex =
                        editListState
                            .layoutInfo
                            .visibleItemsInfo
                            .maxOfOrNull {
                                it.index
                            }
                            ?: 0

                    /*
                     * Continue scrolling until the actual
                     * last page becomes visible.
                     *
                     * Reaching the last page does NOT end drag.
                     */
                    if (
                        lastVisibleIndex <
                        editablePages.lastIndex
                    ) {
                        1f
                    } else {
                        0f
                    }
                }

                else -> {
                    0f
                }
            }
    }

    /*
     * ------------------------------------------------------------
     * AUTO SCROLL LOOP
     * ------------------------------------------------------------
     *
     * This loop is independent from the LazyColumn item.
     *
     * Therefore it continues while the original dragged item
     * is completely off-screen.
     */
    LaunchedEffect(
        draggingPageId,
        autoScrollDirection
    ) {

        if (
            draggingPageId == null ||
            autoScrollDirection == 0f
        ) {
            return@LaunchedEffect
        }

        while (
            draggingPageId != null &&
            autoScrollDirection != 0f
        ) {

            val viewportStart =
                editListTopY +
                        editListState
                            .layoutInfo
                            .viewportStartOffset

            val viewportEnd =
                editListTopY +
                        editListState
                            .layoutInfo
                            .viewportEndOffset

            val edgeThresholdPx =
                with(localDensity) {
                    80.dp.toPx()
                }

            val draggedTop =
                draggedVisualY

            val draggedBottom =
                draggedVisualY +
                        dragItemHeightPx

            /*
             * ----------------------------------------------------
             * CHECK WHETHER FINGER IS STILL AT EDGE
             * ----------------------------------------------------
             */
            val shouldScroll =
                if (autoScrollDirection > 0f) {

                    draggedBottom >
                            viewportEnd -
                            edgeThresholdPx

                } else {

                    draggedTop <
                            viewportStart +
                            edgeThresholdPx
                }

            if (!shouldScroll) {
                autoScrollDirection = 0f
                break
            }

            /*
             * ----------------------------------------------------
             * DISTANCE FROM EDGE
             * ----------------------------------------------------
             */
            val distanceFromEdge =
                if (autoScrollDirection > 0f) {

                    (
                            viewportEnd -
                                    draggedBottom
                            ).coerceIn(
                            0f,
                            edgeThresholdPx
                        )

                } else {

                    (
                            draggedTop -
                                    viewportStart
                            ).coerceIn(
                            0f,
                            edgeThresholdPx
                        )
                }

            val edgeProgress =
                1f -
                        (
                                distanceFromEdge /
                                        edgeThresholdPx
                                )

            val easedProgress =
                edgeProgress * edgeProgress

            /*
             * ----------------------------------------------------
             * SCROLL SPEED
             * ----------------------------------------------------
             *
             * Starts slower near the edge and becomes faster
             * when the finger is deeper inside the edge zone.
             */
            val minScrollSpeed = 2f
            val maxScrollSpeed = 28f

            val scrollSpeed =
                minScrollSpeed +
                        (
                                maxScrollSpeed -
                                        minScrollSpeed
                                ) *
                        easedProgress

            val consumed =
                editListState.scrollBy(
                    autoScrollDirection *
                            scrollSpeed
                )

            /*
             * ----------------------------------------------------
             * LIST BOUNDARY
             * ----------------------------------------------------
             *
             * scrollBy() returning 0 means:
             *
             * - first page reached while dragging upward
             * OR
             * - last page reached while dragging downward
             *
             * DO NOT END THE DRAG.
             */
            if (abs(consumed) < 0.01f) {

                autoScrollDirection = 0f

                break
            }

            /*
             * IMPORTANT:
             *
             * Do NOT change draggedVisualY.
             *
             * The floating item belongs to the finger.
             */
            delay(16)
        }
    }

    /*
     * ------------------------------------------------------------
     * FINISH PAGE DRAG
     * ------------------------------------------------------------
     *
     * This is the ONLY place where a drag changes editablePages.
     */
    fun finishPageDrag(
        draggedId: Long
    ) {

        /*
         * Stop auto scrolling.
         */
        autoScrollDirection = 0f

        val fromIndex =
            editablePages.indexOfFirst {
                it.id == draggedId
            }

        if (fromIndex == -1) {
            draggingPageId = null
            draggedVisualY = 0f
            return
        }

        /*
         * --------------------------------------------------------
         * DRAGGED CENTER
         * --------------------------------------------------------
         */
        val draggedCenter =
            draggedVisualY +
                    dragItemHeightPx / 2f

        val draggedCenterInList =
            draggedCenter -
                    editListTopY

        /*
         * --------------------------------------------------------
         * VISIBLE ITEMS
         * --------------------------------------------------------
         */
        val visibleItems =
            editListState
                .layoutInfo
                .visibleItemsInfo
                .filter {
                    it.index in editablePages.indices
                }
                .sortedBy {
                    it.index
                }

        /*
         * --------------------------------------------------------
         * FIND TARGET
         * --------------------------------------------------------
         *
         * The dragged page is inserted before the first page
         * whose center is below the dragged center.
         */
        var targetIndex = fromIndex

        val candidate =
            visibleItems
                .filter {
                    it.index != fromIndex
                }
                .firstOrNull { itemInfo ->

                    draggedCenterInList <
                            itemInfo.offset +
                            itemInfo.size / 2f
                }

        if (candidate != null) {

            targetIndex =
                candidate.index

        } else {

            /*
             * Dragged item is below all visible items.
             *
             * Use the last visible page.
             */
            val lastVisibleIndex =
                visibleItems
                    .maxOfOrNull {
                        it.index
                    }

            if (lastVisibleIndex != null) {
                targetIndex =
                    lastVisibleIndex
            }
        }

        /*
         * --------------------------------------------------------
         * TOP BOUNDARY
         * --------------------------------------------------------
         */
        val firstVisibleItem =
            visibleItems.firstOrNull()

        if (
            firstVisibleItem != null &&
            draggedCenterInList <
            firstVisibleItem.offset +
            firstVisibleItem.size / 2f
        ) {
            targetIndex =
                firstVisibleItem.index
        }

        /*
         * --------------------------------------------------------
         * BOTTOM BOUNDARY
         * --------------------------------------------------------
         */
        val lastVisibleItem =
            visibleItems.lastOrNull()

        if (
            lastVisibleItem != null &&
            draggedCenterInList >
            lastVisibleItem.offset +
            lastVisibleItem.size / 2f
        ) {
            targetIndex =
                lastVisibleItem.index
        }

        /*
         * --------------------------------------------------------
         * FINAL CLAMP
         * --------------------------------------------------------
         */
        targetIndex =
            targetIndex.coerceIn(
                0,
                editablePages.lastIndex
            )

        /*
         * --------------------------------------------------------
         * REORDER
         * --------------------------------------------------------
         *
         * IMPORTANT:
         *
         * This is the ONLY mutation of editablePages caused
         * by dragging.
         */
        if (targetIndex != fromIndex) {

            editablePages =
                editablePages
                    .toMutableList()
                    .apply {

                        val draggedPage =
                            removeAt(fromIndex)

                        add(
                            targetIndex,
                            draggedPage
                        )
                    }
        }

        /*
         * --------------------------------------------------------
         * RESET DRAG STATE
         * --------------------------------------------------------
         */
        draggingPageId = null
        draggedVisualY = 0f
        autoScrollDirection = 0f
    }

    /*
     * ------------------------------------------------------------
     * CANCEL PAGE DRAG
     * ------------------------------------------------------------
     *
     * Used for pointer cancellation.
     *
     * IMPORTANT:
     *
     * Do not reorder on cancellation.
     */
    fun cancelPageDrag() {

        draggingPageId = null
        draggedVisualY = 0f
        autoScrollDirection = 0f
    }

    fun performSave() {

        if (editablePages.isEmpty()) {
            return
        }

        coroutineScope.launch {

            isSaving = true

            delay(100)

            val updatedPages =
                editablePages.map {
                    it.bitmap
                }

            val originalIndexes =
                editablePages.map {
                    it.originalIndex
                }

            /*
             * Commit changes to viewer.
             */
            onPagesChanged(
                updatedPages,
                originalIndexes
            )

            delay(300)

            /*
             * New saved baseline.
             */
            originalPages =
                editablePages.toList()

            deletingPageId = null
            draggingPageId = null
            draggedVisualY = 0f
            autoScrollDirection = 0f

            isSaving = false
            isEditMode = false
        }
    }

    /*
 * ------------------------------------------------------------
 * SAVE CONFIRMATION DIALOG
 * ------------------------------------------------------------
 */
    if (showSaveConfirmationDialog) {
        Dialog(
            onDismissRequest = {
                if (!isSaving) {
                    showSaveConfirmationDialog = false
                }
            },
            properties = DialogProperties(
                dismissOnBackPress = !isSaving,
                dismissOnClickOutside = !isSaving
            )
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(
                        horizontal = 24.dp,
                        vertical = 22.dp
                    )
            ) {

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    /*
                     * ------------------------------------------------
                     * TITLE
                     * ------------------------------------------------
                     */
                    Text(
                        text = stringResource(R.string.save_changes_with_question_mark),
                        color = Color.Black,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )

                    /*
                     * ------------------------------------------------
                     * MESSAGE
                     * ------------------------------------------------
                     */
                    Text(
                        text = stringResource(R.string.this_will_overwrite_the_current_PDF_with_your_changes),
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(
                            top = 10.dp
                        )
                    )

                    /*
                     * ------------------------------------------------
                     * BUTTONS
                     * ------------------------------------------------
                     */
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 24.dp
                            ),
                        horizontalArrangement =
                            Arrangement.End,
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        /*
                         * --------------------------------------------
                         * CANCEL
                         * --------------------------------------------
                         */
                        Text(
                            text = stringResource(R.string.cancel),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier
                                .clickable(
                                    enabled = !isSaving
                                ) {
                                    showSaveConfirmationDialog = false
                                }
                                .padding(
                                    horizontal = 12.dp,
                                    vertical = 8.dp
                                )
                        )

                        /*
                         * --------------------------------------------
                         * SAVE
                         * --------------------------------------------
                         */
                        Text(
                            text = stringResource(R.string.save),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier
                                .clickable(
                                    enabled =
                                        !isSaving &&
                                                editablePages.isNotEmpty()
                                ) {

                                    showSaveConfirmationDialog = false

                                    performSave()
                                }
                                .padding(
                                    horizontal = 12.dp,
                                    vertical = 8.dp
                                )
                        )
                    }
                }
            }
        }
    }


    /*
 * ------------------------------------------------------------
 * RESET CONFIRMATION DIALOG
 * ------------------------------------------------------------
 */
    if (showResetConfirmationDialog) {

        Dialog(
            onDismissRequest = {
                if (!isSaving) {
                    showResetConfirmationDialog = false
                }
            },
            properties = DialogProperties(
                dismissOnBackPress = !isSaving,
                dismissOnClickOutside = !isSaving
            )
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(
                        horizontal = 24.dp,
                        vertical = 22.dp
                    )
            ) {

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    /*
                     * ------------------------------------------------
                     * TITLE
                     * ------------------------------------------------
                     */
                    Text(
                        text = stringResource(R.string.reset_document_with_question_mark),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )

                    /*
                     * ------------------------------------------------
                     * MESSAGE
                     * ------------------------------------------------
                     */
                    Text(
                        text = stringResource(R.string.this_will_restore_the_original_pdf_with_all_pages),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(
                            top = 10.dp
                        )
                    )

                    /*
                     * ------------------------------------------------
                     * BUTTONS
                     * ------------------------------------------------
                     */
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 24.dp
                            ),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        /*
                         * --------------------------------------------
                         * CANCEL
                         * --------------------------------------------
                         */
                        Text(
                            text = stringResource(R.string.cancel),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier
                                .clickable(
                                    enabled = !isSaving
                                ) {
                                    showResetConfirmationDialog = false
                                }
                                .padding(
                                    horizontal = 12.dp,
                                    vertical = 8.dp
                                )
                        )

                        /*
                         * --------------------------------------------
                         * RESET
                         * --------------------------------------------
                         */
                        Text(
                            text = stringResource(R.string.reset),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier
                                .clickable(
                                    enabled =
                                        !isSaving &&
                                                draggingPageId == null
                                ) {

                                    /*
                                     * Close dialog.
                                     */
                                    showResetConfirmationDialog = false

                                    /*
                                     * --------------------------------
                                     * RESTORE ORIGINAL PDF PAGES
                                     * --------------------------------
                                     */
                                    editablePages =
                                        originalPages.toList()

                                    /*
                                     * --------------------------------
                                     * RESET EDIT STATE
                                     * --------------------------------
                                     */
                                    deletingPageId = null
                                    draggingPageId = null
                                    draggedVisualY = 0f
                                    autoScrollDirection = 0f

                                    /*
                                     * --------------------------------
                                     * SCROLL TO FIRST PAGE
                                     * --------------------------------
                                     */
                                    coroutineScope.launch {
                                        editListState.scrollToItem(0)
                                    }
                                }
                                .padding(
                                    horizontal = 12.dp,
                                    vertical = 8.dp
                                )
                        )
                    }
                }
            }
        }
    }

    /*
     * ------------------------------------------------------------
     * FULL SCREEN
     * ------------------------------------------------------------
     */
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Color.Black.copy(alpha = 0.35f)
            )
            .clickable(
                onClick = {

                    if (!isSaving) {
                        onDismiss()
                    }
                }
            )
    ) {

        /*
         * --------------------------------------------------------
         * MAIN PANEL
         * --------------------------------------------------------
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
                .clickable(
                    onClick = {}
                )
        ) {

            /*
             * ----------------------------------------------------
             * HEADER
             * ----------------------------------------------------
             */
            Text(
                text = if (isEditMode) {
                 stringResource(R.string.cancel)
                } else {
                    stringResource(R.string.done)
                },
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(
                        start = 16.dp,
                        top = 12.dp
                    )
                    .clickable(
                        enabled = !isSaving
                    ) {

                        if (isEditMode) {

                            /*
                             * ------------------------------------
                             * CANCEL EDIT SESSION
                             * ------------------------------------
                             */
                            editablePages =
                                originalPages.toList()

                            deletingPageId = null
                            draggingPageId = null
                            draggedVisualY = 0f
                            autoScrollDirection = 0f

                            isEditMode = false

                        } else {

                            onDismiss()
                        }
                    }
            )

            /*
             * ----------------------------------------------------
             * TITLE
             * ----------------------------------------------------
             */
            Text(
                text = if (isEditMode) {
                   stringResource(R.string.edit_pages)
                } else {
                    stringResource(R.string.thumbnails)
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            )

            /*
             * ----------------------------------------------------
             * SAVE / EDIT
             * ----------------------------------------------------
             */
           /* Text(
                text = if (isEditMode) {
               stringResource(R.string.save)
                } else {
                    stringResource(R.string.edit)
                },
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(
                        end = 16.dp,
                        top = 12.dp
                    )
                    .clickable(
                        enabled = !isSaving && draggingPageId == null
                    ) {

                        if (!isEditMode) {

                            *//*
                             * ------------------------------------
                             * START EDIT SESSION
                             * ------------------------------------
                             *//*
                            originalPages =
                                editablePages.toList()

                            deletingPageId = null
                            draggingPageId = null
                            draggedVisualY = 0f
                            autoScrollDirection = 0f

                            isEditMode = true

                        } else {

                            *//*
                             * ------------------------------------
                             * SHOW SAVE CONFIRMATION
                             * ------------------------------------
                             *//*
                            if (editablePages.isNotEmpty()) {
                                showSaveConfirmationDialog = true
                            }
                        }
                    }
            )*/

            /*
             * ----------------------------------------------------
             * NORMAL THUMBNAILS
             * ----------------------------------------------------
             */
            if (!isEditMode) {

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(
                        minSize = 100.dp
                    ),
                    state = rememberLazyGridState(),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = 56.dp,
                            start = 12.dp,
                            end = 12.dp,
                            bottom = 12.dp
                        ),
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    gridItemsIndexed(
                        items = editablePages,
                        key = { _, page ->
                            page.id
                        }
                    ) { index, page ->

                        PdfThumbnailItem(
                            pageNumber = index + 1,
                            bitmap = page.bitmap,
                            isSelected =
                                currentPage == index + 1,
                            onClick = {
                                onPageSelected(index)
                            }
                        )
                    }
                }

            } else {

                /*
                 * ------------------------------------------------
                 * EDIT LIST
                 * ------------------------------------------------
                 */
                LazyColumn(
                    state = editListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = 56.dp,
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 72.dp
                        )
                        .onGloballyPositioned { coordinates ->

                            editListTopY =
                                coordinates
                                    .positionInParent()
                                    .y
                        },
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    itemsIndexed(
                        items = editablePages,
                        key = { _, page ->
                            page.id
                        }
                    ) { index, page ->

                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            PdfEditableThumbnailItem(
                                pageNumber = index + 1,
                                bitmap = page.bitmap,

                                isDeleting =
                                    deletingPageId == page.id,

                                isDragging = false,

                                isDragPlaceholder =
                                    draggingPageId == page.id,

                                dragOffsetPx = 0f,

                                onDelete = {

                                    if (
                                        draggingPageId == null &&
                                        !isSaving
                                    ) {

                                        editablePages =
                                            editablePages
                                                .toMutableList()
                                                .apply {
                                                    removeAll {
                                                        it.id == page.id
                                                    }
                                                }

                                        deletingPageId = null
                                    }
                                },

                                onDeleteButtonClicked = {

                                    if (
                                        draggingPageId == null &&
                                        !isSaving
                                    ) {

                                        deletingPageId =
                                            if (
                                                deletingPageId ==
                                                page.id
                                            ) {
                                                null
                                            } else {
                                                page.id
                                            }
                                    }
                                },

                                onDragStart = {},
                                onDrag = {},
                                onDragEnd = {}
                            )

                            /*
                             * --------------------------------------------------------
                             * GREY DIVIDER
                             * --------------------------------------------------------
                             *
                             * Show divider between pages.
                             *
                             * Do not show it after the last page.
                             */
                            if (index < editablePages.lastIndex) {

                                HorizontalDivider(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter),

                                    thickness = 1.dp,

                                    color = Color.Gray.copy(
                                        alpha = 0.35f
                                    )
                                )
                            }
                        }
                    }
                }

                /*
                 * ------------------------------------------------
                 * FLOATING DRAGGED PAGE
                 * ------------------------------------------------
                 *
                 * This is outside LazyColumn.
                 *
                 * Therefore it survives even when the original
                 * page scrolls completely off-screen.
                 */
                val draggedPage =
                    draggingPageId?.let { draggedId ->

                        editablePages.firstOrNull {
                            it.id == draggedId
                        }
                    }

                if (
                    draggedPage != null &&
                    !isSaving
                ) {

                    val draggedIndex =
                        editablePages.indexOfFirst {
                            it.id == draggedPage.id
                        }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset {
                                IntOffset(
                                    x = 0,
                                    y = draggedVisualY.roundToInt()
                                )
                            }
                            .zIndex(1000f)
                    ) {

                        PdfEditableThumbnailItem(
                            pageNumber =
                                draggedIndex + 1,

                            bitmap =
                                draggedPage.bitmap,

                            isDeleting = false,

                            isDragging = true,

                            isDragPlaceholder = false,

                            dragOffsetPx = 0f,

                            onDelete = {},

                            onDeleteButtonClicked = {},

                            onDragStart = {},

                            onDrag = {},

                            onDragEnd = {}
                        )
                    }
                }

                /*
 * ------------------------------------------------
 * PERSISTENT DRAG HANDLE GESTURE AREA
 * ------------------------------------------------
 *
 * IMPORTANT:
 *
 * Do NOT create this gesture overlay while a delete
 * action is visible.
 *
 * Otherwise the overlay can sit above the 64.dp
 * delete button and intercept its click.
 */
                if (deletingPageId == null) {

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(
                                top = 56.dp,
                                end = 16.dp,
                                bottom = 72.dp
                            )
                            .width(48.dp)
                            .fillMaxHeight()
                            .zIndex(2000f)
                            .pointerInput(
                                isEditMode,
                                editablePages,
                                isSaving
                            ) {

                                detectDragGesturesAfterLongPress(

                                    /*
                                     * --------------------------------
                                     * LONG PRESS + DRAG START
                                     * --------------------------------
                                     */
                                    onDragStart = { offset ->

                                        if (
                                            isSaving ||
                                            !isEditMode ||
                                            editablePages.isEmpty()
                                        ) {
                                            return@detectDragGesturesAfterLongPress
                                        }

                                        val itemInfo =
                                            editListState
                                                .layoutInfo
                                                .visibleItemsInfo
                                                .firstOrNull { info ->

                                                    offset.y >=
                                                            info.offset &&

                                                            offset.y <=
                                                            info.offset +
                                                            info.size
                                                }

                                        if (itemInfo == null) {
                                            return@detectDragGesturesAfterLongPress
                                        }

                                        if (
                                            itemInfo.index !in
                                            editablePages.indices
                                        ) {
                                            return@detectDragGesturesAfterLongPress
                                        }

                                        val page =
                                            editablePages[
                                                itemInfo.index
                                            ]

                                        /*
                                         * Close any delete state.
                                         */
                                        deletingPageId = null

                                        /*
                                         * Start dragging.
                                         */
                                        draggingPageId =
                                            page.id

                                        autoScrollDirection = 0f

                                        /*
                                         * Position floating page.
                                         */
                                        draggedVisualY =
                                            editListTopY +
                                                    itemInfo.offset
                                    },

                                    /*
                                     * --------------------------------
                                     * DRAG
                                     * --------------------------------
                                     */
                                    onDrag = { change, dragAmount ->

                                        change.consume()

                                        val currentDraggedId =
                                            draggingPageId

                                        if (
                                            currentDraggedId == null ||
                                            isSaving
                                        ) {
                                            return@detectDragGesturesAfterLongPress
                                        }

                                        draggedVisualY +=
                                            dragAmount.y

                                        updateAutoScrollDirection()
                                    },

                                    /*
                                     * --------------------------------
                                     * DRAG END
                                     * --------------------------------
                                     */
                                    onDragEnd = {

                                        val currentDraggedId =
                                            draggingPageId

                                        if (
                                            currentDraggedId != null &&
                                            !isSaving
                                        ) {

                                            finishPageDrag(
                                                draggedId =
                                                    currentDraggedId
                                            )
                                        }
                                    },

                                    /*
                                     * --------------------------------
                                     * DRAG CANCEL
                                     * --------------------------------
                                     */
                                    onDragCancel = {

                                        cancelPageDrag()
                                    }
                                )
                            }
                    )
                }

                /*
                 * ------------------------------------------------
                 * RESET
                 * ------------------------------------------------
                 */
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                        .background(
                            color =
                                MaterialTheme.colorScheme
                                    .background,
                            shape =
                                RoundedCornerShape(50)
                        )
                        .clickable(
                            enabled =
                                !isSaving &&
                                        draggingPageId == null
                        ) {
                            showResetConfirmationDialog = true
                        }
                        .padding(
                            horizontal = 18.dp,
                            vertical = 10.dp
                        )
                ) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Refresh,
                            contentDescription =
                                "Reset",
                            tint =
                                MaterialTheme.colorScheme
                                    .primary
                        )

                        Text(
                            text = stringResource(R.string.reset),
                            modifier =
                                Modifier.padding(
                                    start = 6.dp
                                ),
                            color =
                                MaterialTheme.colorScheme
                                    .primary,
                            style =
                                MaterialTheme.typography
                                    .bodyMedium,
                            fontFamily = FontManrope
                        )
                    }
                }
            }

            /*
             * ----------------------------------------------------
             * SAVE LOADER
             * ----------------------------------------------------
             */
            if (isSaving) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Color.Black.copy(alpha = 0.35f)
                        ),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.surface,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(24.dp),
                        contentAlignment =
                            Alignment.Center
                    ) {

                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}