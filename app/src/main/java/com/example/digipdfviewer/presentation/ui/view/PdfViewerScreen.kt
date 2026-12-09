package com.example.digipdfviewer.presentation.ui.view

import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.LoadParams
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.digipdfviewer.R
import com.example.digipdfviewer.presentation.ui.common.ImageToPDFSaveBottomSheet

import com.example.digipdfviewer.presentation.ui.common.pdfOpenController.PdfPasswordDialog
import com.example.digipdfviewer.presentation.ui.common.pdfOpenController.PdfPasswordRequiredException

import com.example.digipdfviewer.presentation.ui.common.getFileSize
import com.example.digipdfviewer.presentation.ui.common.saveSplitPdfToDownloads
import com.example.digipdfviewer.presentation.ui.common.splitPdf
import com.example.digipdfviewer.presentation.ui.theme.Dimen
import com.example.digipdfviewer.presentation.ui.theme.FontManrope
import com.example.digipdfviewer.framework.data.model.SavedPdfInfo
import com.example.digipdfviewer.presentation.ui.common.ImagePdfSaveLocation
import com.example.digipdfviewer.presentation.ui.common.PdfCreatedSuccessfullyScreen
import com.example.digipdfviewer.presentation.ui.common.SplitPdfPopup
import com.example.digipdfviewer.presentation.ui.common.createDefaultSplitFileName
import com.example.digipdfviewer.presentation.utils.Const
import com.example.digipdfviewer.presentation.utils.Const.toast
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerScreen(
    pdfUri: Uri,
    openedDocuments: List<OpenPdfDocument>,
    bookmarkedPages: Set<Int>,
    onBookmarksChanged: (Set<Int>) -> Unit,
    onBack: () -> Unit,
    onOpenDocument: (Uri) -> Unit,
    onCloseAllDocuments: () -> Unit,
    onOpenPdf: (Uri) -> Unit,
) {

    val context = LocalContext.current

    val unableToSearchThisPDF = stringResource(R.string.unable_to_search_this_pdf)

    val appName = stringResource(R.string.app_name)
    var pdfTitle by remember(pdfUri) {
        mutableStateOf(appName)
    }

    LaunchedEffect(pdfUri) {
        pdfTitle = withContext(Dispatchers.IO) {
            getPdfDisplayName(
                context = context,
                uri = pdfUri
            )
        }
    }

    /*
 * ------------------------------------------------------------
 * OPEN DOCUMENTS
 * ------------------------------------------------------------
 */
    var showOpenDocuments by remember {
        mutableStateOf(false)
    }


    val coroutineScope = rememberCoroutineScope()

    var pages by remember(pdfUri) {
        mutableStateOf<List<Bitmap>>(emptyList())
    }

    var errorMessage by remember(pdfUri) {
        mutableStateOf<String?>(null)
    }

    var isLoading by remember(pdfUri) {
        mutableStateOf(true)
    }

    var pdfPassword by remember(pdfUri) {
        mutableStateOf<String?>(null)
    }

    /*
     * ------------------------------------------------------------
     * SCROLL DIRECTION
     * ------------------------------------------------------------
     *
     * false = Vertical
     * true  = Horizontal
     */
    var isHorizontal by remember {
        mutableStateOf(false)
    }

    /*
     * ------------------------------------------------------------
     * OVERFLOW MENU
     * ------------------------------------------------------------
     */
    var showMenu by remember {
        mutableStateOf(false)
    }

    /*
     * ------------------------------------------------------------
     * SCROLL STATES
     * ------------------------------------------------------------
     */
    val verticalListState = rememberLazyListState()

    val horizontalListState = rememberLazyListState()

    /*
     * ------------------------------------------------------------
     * CURRENT PAGE
     * ------------------------------------------------------------
     */
    val currentPage by remember {
        derivedStateOf {

            if (pages.isEmpty()) {

                0

            } else if (isHorizontal) {

                horizontalListState.firstVisibleItemIndex + 1

            } else {

                verticalListState.firstVisibleItemIndex + 1
            }
        }
    }

    /*
     * ------------------------------------------------------------
     * PAGE NAVIGATION
     * ------------------------------------------------------------
     */

    fun goToPage(pageIndex: Int) {

        if (pages.isEmpty()) {
            return
        }

        val targetPage = pageIndex.coerceIn(
            0,
            pages.lastIndex
        )

        coroutineScope.launch {

            if (isHorizontal) {

                horizontalListState.animateScrollToItem(
                    index = targetPage
                )

            } else {

                verticalListState.animateScrollToItem(
                    index = targetPage
                )
            }
        }
    }

    fun goToFirstPage() {

        goToPage(0)
    }

    fun goToPreviousPage() {

        val currentIndex =
            if (isHorizontal) {
                horizontalListState.firstVisibleItemIndex
            } else {
                verticalListState.firstVisibleItemIndex
            }

        if (currentIndex > 0) {

            goToPage(
                currentIndex - 1
            )
        }
    }

    fun goToNextPage() {

        val currentIndex =
            if (isHorizontal) {
                horizontalListState.firstVisibleItemIndex
            } else {
                verticalListState.firstVisibleItemIndex
            }

        if (currentIndex < pages.lastIndex) {

            goToPage(
                currentIndex + 1
            )
        }
    }

    fun goToLastPage() {

        goToPage(
            pages.lastIndex
        )
    }

    /*
     * ------------------------------------------------------------
     * THUMBNAILS
     * ------------------------------------------------------------
     */
    var showThumbnails by remember {
        mutableStateOf(false)
    }

    /*
     * ------------------------------------------------------------
     * GO TO PAGE
     * ------------------------------------------------------------
     */
    var showGoToPage by remember {
        mutableStateOf(false)
    }

    /*
     * ------------------------------------------------------------
     * DOCUMENT INFO
     * ------------------------------------------------------------
     */
    var showDocumentInfo by remember {
        mutableStateOf(false)
    }

    var documentInfo by remember {
        mutableStateOf<PdfDocumentInfo?>(null)
    }

    /*
 * ------------------------------------------------------------
 * SPLIT PDF
 * ------------------------------------------------------------
 */
    var showSplitPDF by remember {
        mutableStateOf(false)
    }

    var selectedSplitPages by remember {
        mutableStateOf<List<Int>>(emptyList())
    }

    var showSplitSaveSheet by remember {
        mutableStateOf(false)
    }

    var isSplitSaving by remember {
        mutableStateOf(false)
    }

    var pendingSplitFileName by remember {
        mutableStateOf("")
    }

    var pendingSplitPages by remember {
        mutableStateOf<List<Int>>(emptyList())
    }

    var splitSavedPdfInfo by remember {
        mutableStateOf<SavedPdfInfo?>(null)
    }

    /*
     * ------------------------------------------------------------
     * ZOOM
     * ------------------------------------------------------------
     *
     * 1.0x = normal PDF size.
     *
     * Zoom Out can go below 1.0x.
     */
    var zoomScale by remember {
        mutableStateOf(1.0f)
    }

    val zoomStep = 0.25f
    val minZoom = 0.25f
    val maxZoom = 5.0f

    /*
     * ------------------------------------------------------------
     * PDF SEARCH
     * ------------------------------------------------------------
     */
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<PdfSearchPageResult>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

    /* * Highlighted matches on the currently selected page. */
    var highlightedPageIndex by remember { mutableStateOf<Int?>(null) }

    var highlightedMatches by remember { mutableStateOf<List<PdfHighlightRect>>(emptyList()) }

    /*
 * ------------------------------------------------------------
 * BOOKMARKS
 * ------------------------------------------------------------
 *
 * Stores zero-based PDF page indexes.
 *
 * Example:
 *
 * 0 -> Page 1
 * 2 -> Page 3
 * 5 -> Page 6
 */

    var showBookmarks by remember {
        mutableStateOf(false)
    }


    var showPasswordDialog by remember(pdfUri) {
        mutableStateOf(false)
    }

    var passwordError by remember(pdfUri) {
        mutableStateOf<String?>(null)
    }

    var isCheckingPassword by remember(pdfUri) {
        mutableStateOf(false)
    }

    /*
     * ------------------------------------------------------------
     * LOAD PDF
     * ------------------------------------------------------------
     */
    LaunchedEffect(pdfUri) {

        isLoading = true
        errorMessage = null
        passwordError = null
        pages = emptyList()

        try {

            val result =
                withContext(Dispatchers.IO) {

                    renderPdf(
                        context = context,
                        uri = pdfUri
                    )
                }

            pages = result

        } catch (e: PdfPasswordRequiredException) {

            /*
             * PDF requires a password.
             *
             * Do not show this as a normal error.
             */
            showPasswordDialog = true

        } catch (e: Exception) {

            e.printStackTrace()

            errorMessage =
                "${e.javaClass.simpleName}: ${e.message}"

        } finally {

            isLoading = false
        }
    }

    /*
     * ------------------------------------------------------------
     * LOAD DOCUMENT INFO
     * ------------------------------------------------------------
     */
    LaunchedEffect(
        showDocumentInfo,
        pdfUri,
        pages.size
    ) {

        if (showDocumentInfo && pages.isNotEmpty()) {

            documentInfo = withContext(Dispatchers.IO) {

                readPdfDocumentInfo(
                    context = context,
                    uri = pdfUri,
                    totalPages = pages.size
                )
            }
        }
    }

    if (showPasswordDialog) {

        PdfPasswordDialog(
            pdfName = pdfTitle,

            isCheckingPassword = isCheckingPassword,

            errorMessage = passwordError,

            onDismiss = {

                showPasswordDialog = false
                passwordError = null

                /*
                 * User cancelled opening the protected PDF.
                 */
                onBack()
            },

            onOpen = { password ->

                isCheckingPassword = true
                passwordError = null

                coroutineScope.launch {

                    try {

                        val renderedPages =
                            withContext(Dispatchers.IO) {

                                renderPdf(
                                    context = context,
                                    uri = pdfUri,
                                    password = password
                                )
                            }

                        /*
                         * Password is correct.
                         *
                         * Display PDF.
                         */
                        pages = renderedPages
                        pdfPassword = password

                        /*
                         * Close password dialog.
                         */
                        showPasswordDialog = false

                        /*
                         * Clear any previous error.
                         */
                        passwordError = null

                    } catch (e: PdfPasswordRequiredException) {

                        /*
                         * Password is incorrect.
                         */
                        passwordError =
                            "Incorrect password"

                    } catch (e: SecurityException) {

                        /*
                         * Defensive handling for PDF security errors.
                         */
                        passwordError =
                            "Incorrect password"

                    } catch (e: Exception) {

                        e.printStackTrace()

                        passwordError =
                            e.message ?: "Unable to open PDF"

                    } finally {

                        isCheckingPassword = false
                    }
                }
            }
        )
    }

    val createSplitDocumentLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument(
                "application/pdf"
            )
        ) { uri ->

            if (uri != null) {

                isSplitSaving = true

                coroutineScope.launch {

                    val result =
                        withContext(Dispatchers.IO) {

                            splitPdf(
                                context = context,
                                sourceUri = pdfUri,
                                selectedPageIndexes =
                                    pendingSplitPages,
                                destinationUri = uri
                            )
                        }

                    isSplitSaving = false

                    result
                        .onSuccess {

                            val savedSize =
                                getFileSize(
                                    context = context,
                                    uri = uri
                                )

                            val folderName =
                                Const.getFolderNameFromUri(uri)

                            splitSavedPdfInfo =
                                SavedPdfInfo(
                                    uri = uri,
                                    fileName = pendingSplitFileName,
                                    sizeBytes = savedSize,
                                    pageCount =
                                        pendingSplitPages.size,
                                    savedPath = folderName
                                )

                            showSplitSaveSheet = false
                        }
                        .onFailure { error ->

                            context.toast(error.message
                                ?: "Unable to save PDF.")
                        }
                }
            }
        }



    if (showSplitSaveSheet) {

        ImageToPDFSaveBottomSheet(

            defaultFileName =
                pendingSplitFileName,

            onDismiss = {

                if (!isSplitSaving) {

                    showSplitSaveSheet = false
                }
            },

            onSave = { fileName, saveLocation ->

                val finalFileName =
                    "$fileName.pdf"

                pendingSplitFileName =
                    finalFileName

                when (saveLocation) {

                    ImagePdfSaveLocation.DOWNLOADS -> {

                        isSplitSaving = true

                        coroutineScope.launch {

                            val result =
                                withContext(Dispatchers.IO) {

                                    saveSplitPdfToDownloads(
                                        context = context,
                                        sourceUri = pdfUri,
                                        selectedPageIndexes =
                                            pendingSplitPages,
                                        fileName = finalFileName
                                    )
                                }

                            isSplitSaving = false

                            result
                                .onSuccess { savedUri ->

                                    val savedSize =
                                        getFileSize(
                                            context = context,
                                            uri = savedUri
                                        )

                                    splitSavedPdfInfo =
                                        SavedPdfInfo(
                                            uri = savedUri,
                                            fileName =
                                                finalFileName,
                                            sizeBytes =
                                                savedSize,
                                            pageCount =
                                                pendingSplitPages.size,
                                            savedPath =
                                                "Downloads"
                                        )

                                    showSplitSaveSheet = false
                                }
                                .onFailure { error ->

                                    context.toast(error.message
                                        ?: "Unable to save PDF.")
                                }
                        }
                    }

                    ImagePdfSaveLocation.CHOOSE_LOCATION -> {

                        pendingSplitFileName =
                            finalFileName

                        createSplitDocumentLauncher.launch(
                            finalFileName
                        )
                    }
                }
            }
        )
    }

    if (splitSavedPdfInfo != null) {

        PdfCreatedSuccessfullyScreen(

            pdfInfo = splitSavedPdfInfo!!,

            onCancel = {

                splitSavedPdfInfo = null
            },

            onRename = { updatedInfo ->

                splitSavedPdfInfo = updatedInfo
            },

            onSaveAs = {

                splitSavedPdfInfo = null

                showSplitSaveSheet = true
            },

            onHome = {
                onBack()
            },
            onOpenPdf = { uri ->
                splitSavedPdfInfo = null
                onOpenPdf(uri)
            }
        )

    }else{
        Scaffold(
           modifier = Modifier
               .background(MaterialTheme.colorScheme.background),
            topBar = {

                TopAppBar(

                    title = {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = pdfTitle,
                                style = TextStyle(
                                    fontFamily = FontManrope,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = Dimen.txt14,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                maxLines = 1
                            )
                        }
                    },


                    navigationIcon = {

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            /*
                             * --------------------------------------------------------
                             * BACK
                             * --------------------------------------------------------
                             */
                            IconButton(
                                onClick = onBack
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_back),
                                    contentDescription = ""
                                )
                            }
                        }
                    },


                    actions = {

                        /*
         * --------------------------------------------------------
         * BOOKMARK CURRENT PAGE
         * --------------------------------------------------------
         */
                        IconButton(
                            onClick = {

                                if (pages.isNotEmpty()) {

                                    val pageIndex =
                                        (currentPage - 1)
                                            .coerceIn(
                                                0,
                                                pages.lastIndex
                                            )

                                    val updatedBookmarks =
                                        if (bookmarkedPages.contains(pageIndex)) {

                                            bookmarkedPages - pageIndex

                                        } else {

                                            bookmarkedPages + pageIndex
                                        }

                                    onBookmarksChanged(
                                        updatedBookmarks
                                    )
                                }
                            }
                        ) {

                            Icon(
                                imageVector =
                                    if (
                                        bookmarkedPages.contains(
                                            (currentPage - 1)
                                                .coerceAtLeast(0)
                                        )
                                    ) {
                                        Icons.Default.Bookmark
                                    } else {
                                        Icons.Outlined.BookmarkBorder
                                    },

                                contentDescription =
                                    if (
                                        bookmarkedPages.contains(
                                            (currentPage - 1)
                                                .coerceAtLeast(0)
                                        )
                                    ) {
                                        stringResource(R.string.remove_bookmark)
                                    } else {
                                        stringResource(R.string.bookmark_page)
                                    },
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }

                        /*
         * --------------------------------------------------------
         * SEARCH
         * --------------------------------------------------------
         */
                        IconButton(
                            onClick = {
                                if (pages.isNotEmpty()) {
                                    showSearch = true
                                    searchQuery = ""
                                    searchResults = emptyList()
                                    searchError = null
                                    highlightedPageIndex = null
                                    highlightedMatches = emptyList()
                                }
                            } ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_search),
                                contentDescription = "Search PDF" )
                        }


                        Box {

                            IconButton(
                                onClick = {
                                    showMenu = true
                                }
                            ) {

                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More options",
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            }

                            PdfOverflowMenu(

                                expanded = showMenu,

                                onDismiss = {
                                    showMenu = false
                                },

                                /*
                                 * First Page
                                 */
                                onFirstPage = {

                                    showMenu = false

                                    goToFirstPage()
                                },

                                /*
                                 * Previous Page
                                 */
                                onPreviousPage = {

                                    showMenu = false

                                    goToPreviousPage()
                                },

                                /*
                                 * Next Page
                                 */
                                onNextPage = {

                                    showMenu = false

                                    goToNextPage()
                                },

                                /*
                                 * Last Page
                                 */
                                onLastPage = {

                                    showMenu = false

                                    goToLastPage()
                                },

                                /*
                                 * Bookmark
                                 */
                                onBookmark = {

                                    showMenu = false

                                    showMenu = false

                                    if (pages.isNotEmpty()) {
                                        showBookmarks = true
                                    }


                                },

                                /*
                                 * Thumbnails
                                 */
                                onThumbnails = {

                                    showMenu = false

                                    if (pages.isNotEmpty()) {

                                        showThumbnails = true
                                    }
                                },

                                /*
                                 * Go To Page
                                 */
                                onGoToPage = {

                                    showMenu = false

                                    if (pages.isNotEmpty()) {

                                        showGoToPage = true
                                    }
                                },

                                /*
                                 * Vertical
                                 */
                                onVertical = {

                                    isHorizontal = false

                                    showMenu = false
                                },

                                /*
                                 * Horizontal
                                 */
                                onHorizontal = {

                                    isHorizontal = true

                                    showMenu = false
                                },

                                /*
                                 * Zoom In
                                 */
                                onZoomIn = {

                                    showMenu = false

                                    zoomScale =
                                        (zoomScale + zoomStep)
                                            .coerceAtMost(maxZoom)
                                },

                                /*
                                 * Zoom Out
                                 */
                                onZoomOut = {

                                    showMenu = false

                                    zoomScale =
                                        (zoomScale - zoomStep)
                                            .coerceAtLeast(minZoom)
                                },

                                /*
                                 * Reset Zoom
                                 */
                                onResetZoom = {

                                    showMenu = false

                                    zoomScale = 1.0f
                                },

                                /*
                                 * Document Info
                                 */
                                onDocumentInfo = {

                                    showMenu = false

                                    if (pages.isNotEmpty()) {

                                        showDocumentInfo = true
                                    }
                                },

                                /*
                                 * Share
                                 */
                                onShare = {

                                    showMenu = false

                                    sharePdf(
                                        context = context,
                                        uri = pdfUri
                                    )
                                },

                                onSplitPDF = {
                                    showMenu = false

                                    if (pages.isNotEmpty()) {
                                        selectedSplitPages = emptyList()
                                        showSplitPDF = true
                                    }
                                }
                            )
                        }
                    }
                )
            }

        ) { innerPadding ->

            when {

                /*
                 * ----------------------------------------------------
                 * LOADING
                 * ----------------------------------------------------
                 */
                isLoading -> {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),

                        contentAlignment = Alignment.Center
                    ) {

                        Text(stringResource(R.string.loading_pdf))
                    }
                }

                /*
                 * ----------------------------------------------------
                 * ERROR
                 * ----------------------------------------------------
                 */
                errorMessage != null -> {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {

                        Text(
                            text = errorMessage!!,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                /*
                 * ----------------------------------------------------
                 * EMPTY PDF
                 * ----------------------------------------------------
                 */
                pages.isEmpty() -> {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),

                        contentAlignment = Alignment.Center
                    ) {

                        Text(stringResource(R.string.pdf_contains_no_pages))
                    }
                }

                /*
                 * ----------------------------------------------------
                 * PDF CONTENT
                 * ----------------------------------------------------
                 */
                else -> {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {

                        /*
                         * =================================================
                         * HORIZONTAL MODE
                         * =================================================
                         */
                        if (isHorizontal) {

                            LazyRow(
                                state = horizontalListState,
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(0.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {

                                itemsIndexed(
                                    items = pages,
                                    key = { index, _ ->
                                        index
                                    }
                                ) { index,bitmap ->

                                    Box(
                                        modifier = Modifier
                                            .fillParentMaxHeight()
                                            .wrapContentWidth()
                                            .padding(8.dp),

                                        contentAlignment = Alignment.Center
                                    ) {

                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .aspectRatio( bitmap.width.toFloat() / bitmap.height.toFloat() )
                                                .graphicsLayer {

                                                    scaleX = zoomScale
                                                    scaleY = zoomScale
                                                },

                                            contentAlignment = Alignment.Center
                                        ) {

                                            PdfPageView(
                                                bitmap = bitmap,
                                                pageIndex = index,
                                                highlightedPageIndex = highlightedPageIndex,
                                                highlightedMatches = highlightedMatches,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                            }

                        } else {

                            /*
                             * =================================================
                             * VERTICAL MODE
                             * =================================================
                             */
                            LazyColumn(
                                state = verticalListState,
                                modifier = Modifier.fillMaxSize()
                            ) {

                                itemsIndexed(
                                    items = pages,
                                    key = { index, _ ->
                                        index
                                    }
                                ) { index, bitmap ->

                                    Box(
                                        modifier = Modifier
                                            .fillParentMaxSize()
                                            .padding(8.dp),

                                        contentAlignment = Alignment.Center
                                    ) {

                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .graphicsLayer {

                                                    scaleX = zoomScale
                                                    scaleY = zoomScale
                                                },

                                            contentAlignment = Alignment.Center
                                        ) {

                                            PdfPageView(
                                                bitmap = bitmap,
                                                pageIndex = index,
                                                highlightedPageIndex = highlightedPageIndex,
                                                highlightedMatches = highlightedMatches,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        /*
                         * ----------------------------------------------------
                         * PAGE INDICATOR
                         * ----------------------------------------------------
                         */
                        PageIndicator(
                            currentPage = currentPage,
                            totalPages = pages.size,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 16.dp)
                        )

                        /*
                         * ----------------------------------------------------
                         * THUMBNAIL OVERLAY
                         * ----------------------------------------------------
                         */
                        if (showThumbnails) {
                            PdfThumbnailView(
                                pages = pages,
                                currentPage = currentPage,

                                onDismiss = {
                                    showThumbnails = false
                                },

                                onPageSelected = { pageIndex ->

                                    showThumbnails = false

                                    goToPage(
                                        pageIndex
                                    )
                                },

                                onPagesChanged = { updatedPages, originalIndexes ->

                                    pages = updatedPages

                                    /*
                                     * Remap bookmarks from old PDF indexes to the
                                     * new page indexes.
                                     */
                                    val updatedBookmarks =
                                        bookmarkedPages.mapNotNull { oldIndex ->

                                            val newIndex =
                                                originalIndexes.indexOf(oldIndex)

                                            if (newIndex >= 0) {
                                                newIndex
                                            } else {
                                                null
                                            }
                                        }.toSet()

                                    onBookmarksChanged(
                                        updatedBookmarks
                                    )

                                    /*
                                     * Keep current page valid.
                                     */
                                    if (updatedPages.isNotEmpty()) {

                                        val safePageIndex =
                                            (currentPage - 1)
                                                .coerceIn(
                                                    0,
                                                    updatedPages.lastIndex
                                                )

                                        coroutineScope.launch {

                                            if (isHorizontal) {

                                                horizontalListState.scrollToItem(
                                                    safePageIndex
                                                )

                                            } else {

                                                verticalListState.scrollToItem(
                                                    safePageIndex
                                                )
                                            }
                                        }
                                    }
                                }
                            )
                        }

                        /*
                         * ----------------------------------------------------
                         * GO TO PAGE OVERLAY
                         * ----------------------------------------------------
                         */
                        if (showGoToPage) {

                            PdfGoToPageView(
                                totalPages = pages.size,

                                onDismiss = {
                                    showGoToPage = false
                                },

                                onPageSelected = { pageIndex ->

                                    showGoToPage = false

                                    goToPage(pageIndex)
                                }
                            )
                        }

                        /*
                         * ----------------------------------------------------
                         * DOCUMENT INFO OVERLAY
                         * ----------------------------------------------------
                         */
                        if (showDocumentInfo) {

                            PdfDocumentInfoView(
                                documentInfo = documentInfo,

                                onDismiss = {
                                    showDocumentInfo = false
                                }
                            )
                        }

                        /*
                        * ------------------------------------------------------------
                        * SEARCH OVERLAY
                        * ------------------------------------------------------------
                        */
                        if (showSearch) {
                            PdfSearchView(
                                query = searchQuery,
                                results = searchResults,
                                isSearching = isSearching,
                                errorMessage = searchError,
                                totalPages = pages.size,
                                onQueryChanged = { query ->
                                    searchQuery = query

                                    /*
                                     * Typing a new query removes the previous
                                     * search results/highlight.
                                     */
                                    searchResults = emptyList()
                                    searchError = null
                                    highlightedPageIndex = null
                                    highlightedMatches = emptyList()
                                },
                                onSearch = {
                                    if (searchQuery.isBlank()) {
                                        return@PdfSearchView
                                    }

                                    searchError = null
                                    isSearching = true

                                    coroutineScope.launch {

                                        try {

                                            val results =
                                                withContext(Dispatchers.IO) {

                                                    searchPdf(
                                                        context = context,
                                                        uri = pdfUri,
                                                        query = searchQuery.trim(),
                                                        password = pdfPassword
                                                    )
                                                }

                                            searchResults = results

                                        } catch (e: Exception) {

                                            e.printStackTrace()

                                            searchResults = emptyList()

                                            searchError =
                                                e.message
                                                    ?: unableToSearchThisPDF

                                        } finally {

                                            isSearching = false
                                        }
                                    }
                                },
                                onClear = {
                                    searchQuery = ""
                                    searchResults = emptyList()
                                    searchError = null
                                    highlightedPageIndex = null
                                    highlightedMatches = emptyList()
                                },
                                onDismiss = {
                                    showSearch = false
                                    searchQuery = ""
                                    searchResults = emptyList()
                                    searchError = null
                                },
                                onPageSelected = { result ->
                                    highlightedPageIndex = result.pageIndex
                                    highlightedMatches = result.matches
                                    showSearch = false

                                    goToPage(result.pageIndex)
                                }
                            )
                        }

                        /*
     * ------------------------------------------------------------
     * BOOKMARKS OVERLAY
     * ------------------------------------------------------------
     */
                        if (showBookmarks) {

                            PdfBookmarksView(
                                bookmarkedPages = bookmarkedPages,

                                onDismiss = {
                                    showBookmarks = false
                                },

                                onPageSelected = { pageIndex ->

                                    showBookmarks = false

                                    goToPage(pageIndex)
                                }
                            )
                        }

                        /*
     * ------------------------------------------------------------
     * OPEN DOCUMENTS OVERLAY
     * ------------------------------------------------------------
     */
                        if (showOpenDocuments) {

                            PdfOpenDocumentsView(
                                documents = openedDocuments,

                                /*
                                 * This is the PDF currently displayed on screen.
                                 *
                                 * The matching row will show the blue check mark.
                                 */
                                currentUri = pdfUri,

                                /*
                                 * Done / outside tap.
                                 *
                                 * Only close the dialog.
                                 */
                                onDismiss = {

                                    showOpenDocuments = false
                                },

                                /*
                                 * User selected another opened PDF.
                                 */
                                onDocumentSelected = { document ->

                                    showOpenDocuments = false

                                    onOpenDocument(
                                        document.uri
                                    )
                                },

                                /*
                                 * Close All.
                                 *
                                 * The actual list and viewer are owned by PDFViewerApp,
                                 * so delegate the operation to the parent.
                                 */
                                onCloseAll = {

                                    showOpenDocuments = false

                                    onCloseAllDocuments()
                                }
                            )
                        }


                        /*
     * ------------------------------------------------------------
     * SPLIT PDF OVERLAY
     * ------------------------------------------------------------
     */
                        if (showSplitPDF) {

                            SplitPdfPopup(
                                pages = pages,
                                selectedPages = selectedSplitPages,

                                onDismiss = {

                                    if (!isSplitSaving) {

                                        showSplitPDF = false
                                        selectedSplitPages = emptyList()
                                    }
                                },

                                onPageSelected = { pageIndex ->

                                    selectedSplitPages =
                                        if (selectedSplitPages.contains(pageIndex)) {

                                            /*
                                             * Page was already selected.
                                             *
                                             * Remove it while preserving the order
                                             * of all remaining selected pages.
                                             */
                                            selectedSplitPages - pageIndex

                                        } else {

                                            /*
                                             * New page selection.
                                             *
                                             * Add it to the END of the list.
                                             *
                                             * Example:
                                             *
                                             * [4, 0, 1] + 6
                                             *
                                             * = [4, 0, 1, 6]
                                             */
                                            selectedSplitPages + pageIndex
                                        }
                                },

                                onSplit = {

                                    if (selectedSplitPages.isEmpty()) {

                                        context.toast("Please select at least one page.")

                                    } else {

                                        pendingSplitPages = selectedSplitPages

                                        pendingSplitFileName =
                                            createDefaultSplitFileName(
                                                pdfTitle
                                            )

                                        showSplitPDF = false

                                        showSplitSaveSheet = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * ------------------------------------------------------------
 * PDF DOCUMENT INFO MODEL
 * ------------------------------------------------------------
 */
data class PdfDocumentInfo(
    val title: String,
    val author: String,
    val creator: String,
    val pageCount: Int
)

/**
 * ------------------------------------------------------------
 * PDF SEARCH RESULT
 * ------------------------------------------------------------
 */
data class PdfSearchPageResult(
    val pageIndex: Int,
    val matchCount: Int,
    val matches: List<PdfHighlightRect>
)

/**
 * Immutable representation of a PDF search rectangle.
 *
 * PdfRenderer returns RectF objects. We copy their values so
 * our Compose UI is independent from the renderer objects.
 */
data class PdfHighlightRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

/**
 * ------------------------------------------------------------
 * DOCUMENT INFO VIEW
 * ------------------------------------------------------------
 *
 * Custom overlay.
 *
 * - Tap outside -> close
 * - Done -> close
 * - Title centered
 * - Information displayed as label/value rows
 */
@Composable
private fun PdfDocumentInfoView(
    documentInfo: PdfDocumentInfo?,
    onDismiss: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f)
            )
            .clickable(
                onClick = onDismiss
            )
    ) {

        /*
         * Dialog container.
         */
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 24.dp,
                    vertical = 40.dp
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
                    .fillMaxWidth()
                    .padding(
                        top = 52.dp,
                        bottom = 24.dp
                    )
            ) {

                if (documentInfo == null) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = stringResource(R.string.loading_document_information)
                        )
                    }

                } else {

                    /*
                     * Title
                     */
                    PdfDocumentInfoRow(
                        label = stringResource(R.string.title),
                        value = documentInfo.title
                    )

                    /*
                     * Author
                     */
                    PdfDocumentInfoRow(
                        label = stringResource(R.string.author),
                        value = documentInfo.author
                    )

                    /*
                     * Creator
                     */
                    PdfDocumentInfoRow(
                        label = stringResource(R.string.creator),
                        value = documentInfo.creator
                    )

                    /*
                     * Pages
                     */
                    PdfDocumentInfoRow(
                        label = stringResource(R.string.pages),
                        value = documentInfo.pageCount.toString()
                    )
                }
            }

            /*
             * --------------------------------------------------------
             * DONE BUTTON
             * --------------------------------------------------------
             */
            Text(
                text = stringResource(R.string.done),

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
             * --------------------------------------------------------
             * TITLE
             * --------------------------------------------------------
             */
            Text(
                text = stringResource(R.string.document_info),

                color = MaterialTheme.colorScheme.onSurface,

                style = MaterialTheme.typography.titleMedium,

                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            )
        }
    }
}

/**
 * One Document Info row.
 *
 * Left:
 *   grey label
 *
 * Right:
 *   black/current theme value
 */
@Composable
private fun PdfDocumentInfoRow(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 20.dp,
                vertical = 10.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = label,
            color = MaterialTheme.colorScheme.tertiary,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(0.35f)
        )

        Text(
            text = value.ifBlank {
                stringResource(R.string.not_available)
            },
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(0.65f)
        )
    }
}

/**
 * ------------------------------------------------------------
 * READ PDF DOCUMENT INFORMATION
 * ------------------------------------------------------------
 *
 * Uses only Android framework APIs.
 *
 * PDF metadata is normally stored in the PDF Info dictionary:
 *
 * /Title
 * /Author
 * /Creator
 *
 * Android PdfRenderer itself exposes page rendering/page count,
 * but does not expose these metadata fields directly.
 *
 * Therefore the PDF bytes are inspected for the standard
 * Info dictionary values.
 */
private fun readPdfDocumentInfo(
    context: Context,
    uri: Uri,
    totalPages: Int
): PdfDocumentInfo {

    val pdfBytes = readPdfBytes(
        context = context,
        uri = uri
    )

    val pdfText = String(
        pdfBytes,
        StandardCharsets.ISO_8859_1
    )

    val title = extractPdfMetadataValue(
        pdfText = pdfText,
        key = context.getString(R.string.title)
    )

    val author = extractPdfMetadataValue(
        pdfText = pdfText,
        key = context.getString(R.string.author)
    )

    val creator = extractPdfMetadataValue(
        pdfText = pdfText,
        key = context.getString(R.string.creator)
    )

    val pdfName = getPdfDisplayName(
        context = context,
        uri = uri
    )

    return PdfDocumentInfo(

        title = title.ifBlank {
            pdfName
        },

        author = author.ifBlank {
            context.getString(R.string.not_available)
        },

        creator = creator.ifBlank {
            context.getString(R.string.not_available)
        },

        pageCount = totalPages
    )
}

/**
 * ------------------------------------------------------------
 * READ PDF BYTES
 * ------------------------------------------------------------
 */
private fun readPdfBytes(
    context: Context,
    uri: Uri
): ByteArray {

    return context.contentResolver
        .openInputStream(uri)
        ?.use { inputStream ->

            val outputStream =
                ByteArrayOutputStream()

            val buffer = ByteArray(8192)

            while (true) {

                val count =
                    inputStream.read(buffer)

                if (count == -1) {
                    break
                }

                outputStream.write(
                    buffer,
                    0,
                    count
                )
            }

            outputStream.toByteArray()

        } ?: throw IllegalStateException(
        "${context.getString(R.string.unable_to_read_pdf)}: $uri"
    )
}

/**
 * ------------------------------------------------------------
 * EXTRACT PDF METADATA
 * ------------------------------------------------------------
 *
 * Supports standard PDF string forms:
 *
 * /Title (My PDF)
 *
 * /Title <4D7920504446>
 *
 * Also handles common PDF escape sequences.
 */
private fun extractPdfMetadataValue(
    pdfText: String,
    key: String
): String {

    val token = "/$key"

    var searchIndex = 0

    while (true) {

        val keyIndex = pdfText.indexOf(
            token,
            startIndex = searchIndex
        )

        if (keyIndex == -1) {
            return ""
        }

        /*
         * Make sure this is actually a PDF name token.
         *
         * For example:
         *
         * /Title
         *
         * rather than:
         *
         * /TitleSomething
         */
        val afterKeyIndex =
            keyIndex + token.length

        if (
            afterKeyIndex < pdfText.length &&
            !pdfText[afterKeyIndex].isWhitespace() &&
            pdfText[afterKeyIndex] != '(' &&
            pdfText[afterKeyIndex] != '<'
        ) {

            searchIndex = afterKeyIndex

            continue
        }

        var valueIndex = afterKeyIndex

        /*
         * Skip whitespace.
         */
        while (
            valueIndex < pdfText.length &&
            pdfText[valueIndex].isWhitespace()
        ) {

            valueIndex++
        }

        if (valueIndex >= pdfText.length) {
            return ""
        }

        /*
         * --------------------------------------------------------
         * Literal PDF string
         *
         * /Title (My PDF)
         * --------------------------------------------------------
         */
        if (pdfText[valueIndex] == '(') {

            val endIndex =
                findPdfLiteralStringEnd(
                    text = pdfText,
                    startIndex = valueIndex
                )

            if (endIndex != -1) {

                val rawValue =
                    pdfText.substring(
                        valueIndex + 1,
                        endIndex
                    )

                return decodePdfLiteralString(
                    rawValue
                ).trim()
            }
        }

        /*
         * --------------------------------------------------------
         * Hex PDF string
         *
         * /Title <4D7920504446>
         * --------------------------------------------------------
         */
        if (pdfText[valueIndex] == '<') {

            val endIndex =
                pdfText.indexOf(
                    '>',
                    startIndex = valueIndex + 1
                )

            if (endIndex != -1) {

                val hexValue =
                    pdfText.substring(
                        valueIndex + 1,
                        endIndex
                    )

                return decodePdfHexString(
                    hexValue
                ).trim()
            }
        }

        searchIndex = valueIndex + 1
    }
}

/**
 * ------------------------------------------------------------
 * FIND END OF PDF LITERAL STRING
 * ------------------------------------------------------------
 *
 * Handles escaped parentheses:
 *
 * (John \(Developer\))
 */
private fun findPdfLiteralStringEnd(
    text: String,
    startIndex: Int
): Int {

    var depth = 0
    var escaped = false

    for (
    index in startIndex until text.length
    ) {

        val character = text[index]

        if (escaped) {

            escaped = false

            continue
        }

        if (character == '\\') {

            escaped = true

            continue
        }

        if (character == '(') {

            depth++

        } else if (character == ')') {

            depth--

            if (depth == 0) {

                return index
            }
        }
    }

    return -1
}

/**
 * ------------------------------------------------------------
 * DECODE PDF LITERAL STRING
 * ------------------------------------------------------------
 */
private fun decodePdfLiteralString(
    value: String
): String {

    val output = StringBuilder()

    var index = 0

    while (index < value.length) {

        val character = value[index]

        if (character != '\\') {

            output.append(character)

            index++

            continue
        }

        /*
         * Backslash escape.
         */
        if (index + 1 >= value.length) {

            index++

            continue
        }

        val next = value[index + 1]

        when (next) {

            'n' -> {
                output.append('\n')
                index += 2
            }

            'r' -> {
                output.append('\r')
                index += 2
            }

            't' -> {
                output.append('\t')
                index += 2
            }

            'b' -> {
                output.append('\b')
                index += 2
            }

            'f' -> {
                output.append('\u000C')
                index += 2
            }

            '(' -> {
                output.append('(')
                index += 2
            }

            ')' -> {
                output.append(')')
                index += 2
            }

            '\\' -> {
                output.append('\\')
                index += 2
            }

            '\n' -> {
                /*
                 * PDF line continuation.
                 */
                index += 2
            }

            '\r' -> {

                index += 2

                if (
                    index < value.length &&
                    value[index] == '\n'
                ) {
                    index++
                }
            }

            else -> {

                /*
                 * PDF octal escape.
                 */
                if (next in '0'..'7') {

                    var octal = ""

                    var octalIndex = index + 1

                    while (
                        octalIndex < value.length &&
                        octal.length < 3 &&
                        value[octalIndex] in '0'..'7'
                    ) {

                        octal += value[octalIndex]

                        octalIndex++
                    }

                    try {

                        output.append(
                            octal.toInt(8).toChar()
                        )

                    } catch (_: Exception) {
                        output.append(octal)
                    }

                    index = octalIndex

                } else {

                    output.append(next)

                    index += 2
                }
            }
        }
    }

    return decodePdfUnicodeString(
        output.toString()
    )
}

/**
 * ------------------------------------------------------------
 * DECODE PDF HEX STRING
 * ------------------------------------------------------------
 */
private fun decodePdfHexString(
    value: String
): String {

    val cleanHex = value
        .filter { itFilter ->
            !itFilter.isWhitespace()
        }
        .let { itValue ->
            if (itValue.length % 2 == 0) {
                itValue
            } else {
                "$itValue 0"
            }
        }

    val bytes = ByteArray(
        cleanHex.length / 2
    )

    for (index in bytes.indices) {

        val byteString =
            cleanHex.substring(
                index * 2,
                index * 2 + 2
            )

        bytes[index] =
            byteString
                .toIntOrNull(16)
                ?.toByte()
                ?: 0
    }

    return decodePdfUnicodeBytes(
        bytes
    )
}

/**
 * ------------------------------------------------------------
 * PDF UNICODE DECODING
 * ------------------------------------------------------------
 *
 * PDF metadata may contain:
 *
 * UTF-16BE with BOM
 * UTF-8
 * ISO-8859-1
 */
private fun decodePdfUnicodeString(
    value: String
): String {

    val bytes = value
        .toByteArray(
            StandardCharsets.ISO_8859_1
        )

    return decodePdfUnicodeBytes(
        bytes
    )
}

private fun decodePdfUnicodeBytes(
    bytes: ByteArray
): String {

    if (
        bytes.size >= 2 &&
        bytes[0] == 0xFE.toByte() &&
        bytes[1] == 0xFF.toByte()
    ) {

        return String(
            bytes,
            2,
            bytes.size - 2,
            StandardCharsets.UTF_16BE
        )
    }

    if (
        bytes.size >= 3 &&
        bytes[0] == 0xEF.toByte() &&
        bytes[1] == 0xBB.toByte() &&
        bytes[2] == 0xBF.toByte()
    ) {

        return String(
            bytes,
            3,
            bytes.size - 3,
            StandardCharsets.UTF_8
        )
    }

    return String(
        bytes,
        StandardCharsets.ISO_8859_1
    )
}

/**
 * ------------------------------------------------------------
 * GET PDF FILE NAME
 * ------------------------------------------------------------
 *
 * Uses ContentResolver/OpenableColumns.
 *
 * Example:
 *
 * /storage/emulated/0/Download/MyFile.pdf
 *
 * returns:
 *
 * MyFile.pdf
 */
fun getPdfDisplayName(
    context: Context,
    uri: Uri
): String {

    var displayName: String? = null

    val cursor: Cursor? = context.contentResolver.query(
        uri,
        arrayOf(
            OpenableColumns.DISPLAY_NAME
        ),
        null,
        null,
        null
    )

    cursor?.use {

        if (it.moveToFirst()) {

            val nameIndex =
                it.getColumnIndex(
                    OpenableColumns.DISPLAY_NAME
                )

            if (nameIndex >= 0) {

                displayName =
                    it.getString(nameIndex)
            }
        }
    }

    return displayName
        ?.takeIf {
            it.isNotBlank()
        }
        ?: uri.lastPathSegment
            ?.substringAfterLast('/')
            ?.takeIf {
                it.isNotBlank()
            }
        ?: context.getString(R.string.unknown_pdf)
}

/**
 * ------------------------------------------------------------
 * RENDER PDF
 * ------------------------------------------------------------
 *
 * password = null
 *      -> open normal PDF
 *
 * password != null
 *      -> open password-protected PDF
 *
 * Android 15 / API 35+ provides:
 *
 * PdfRenderer(
 *     fileDescriptor,
 *     LoadParams.Builder()
 *         .setPassword(password)
 *         .build()
 * )
 *
 * Incorrect password results in SecurityException.
 */
fun renderPdf(
    context: Context,
    uri: Uri,
    password: String? = null
): List<Bitmap> {

    val result = mutableListOf<Bitmap>()

    val descriptor =
        try {

            context.contentResolver
                .openFileDescriptor(
                    uri,
                    "r"
                )
                ?: throw IllegalStateException(
                    "${context.getString(R.string.unable_to_open_pdf)}: $uri"
                )

        } catch (e: SecurityException) {

            throw PdfPasswordRequiredException(
                pdfUri = uri
            )
        }

    descriptor.use { parcelFileDescriptor ->

        try {

            /*
             * ----------------------------------------------------
             * CREATE PDF RENDERER
             * ----------------------------------------------------
             */
            val renderer =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {

                    val loadParams =
                        LoadParams.Builder()
                            .setPassword(password)
                            .build()

                    PdfRenderer(
                        parcelFileDescriptor,
                        loadParams
                    )

                } else {

                    /*
                     * Your PdfViewerScreen currently requires
                     * Android 15, so this branch is mainly here
                     * for completeness.
                     */
                    PdfRenderer(
                        parcelFileDescriptor
                    )
                }

            renderer.use {

                /*
                 * ------------------------------------------------
                 * RENDER ALL PAGES
                 * ------------------------------------------------
                 */
                for (
                pageIndex in 0 until renderer.pageCount
                ) {

                    renderer.openPage(
                        pageIndex
                    ).use { page ->

                        val scale = 2

                        val width =
                            page.width * scale

                        val height =
                            page.height * scale

                        val bitmap =
                            Bitmap.createBitmap(
                                width,
                                height,
                                Bitmap.Config.ARGB_8888
                            )

                        bitmap.eraseColor(
                            Color.WHITE
                        )

                        page.render(
                            bitmap,
                            null,
                            null,
                            PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                        )

                        result.add(bitmap)
                    }
                }
            }

        } catch (e: SecurityException) {

            /*
             * ----------------------------------------------------
             * PASSWORD REQUIRED / INCORRECT PASSWORD
             * ----------------------------------------------------
             *
             * This happens when:
             *
             * 1. PDF is password protected and password == null
             * 2. Password supplied by user is incorrect
             */
            throw PdfPasswordRequiredException(
                pdfUri = uri
            )
        }
    }

    return result
}

/**
 * ------------------------------------------------------------
 * SHARE PDF
 * ------------------------------------------------------------
 */
private fun sharePdf(
    context: Context,
    uri: Uri
) {

    val shareIntent = Intent(
        Intent.ACTION_SEND
    ).apply {

        type = "application/pdf"

        putExtra(
            Intent.EXTRA_STREAM,
            uri
        )

        addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }

    val chooser =
        Intent.createChooser(
            shareIntent,
            context.getString(R.string.share_pdf)
        )

    context.startActivity(chooser)
}

/**
 * ------------------------------------------------------------
 * SEARCH PDF
 * ------------------------------------------------------------
 *
 * Android 15 / API 35+
 *      -> Android native PdfRenderer.searchText()
 *
 * Android 14 / API 34 and below
 *      -> PDFBox Android
 *
 * This allows PDF search to work on old and new Android
 * versions without changing the Compose search UI.
 */
fun searchPdf(
    context: Context,
    uri: Uri,
    query: String,
    password: String? = null
): List<PdfSearchPageResult> {

    require(query.isNotBlank()) {
        context.getString(
            R.string.search_query_cannot_be_empty
        )
    }

    return if (
        Build.VERSION.SDK_INT >=
        Build.VERSION_CODES.VANILLA_ICE_CREAM
    ) {

        searchPdfNative(
            context = context,
            uri = uri,
            query = query,
            password = password
        )

    } else {

        searchPdfWithPdfBox(
            context = context,
            uri = uri,
            query = query,
            password = password
        )
    }
}

/**
 * ------------------------------------------------------------
 * NATIVE PDF SEARCH
 * ------------------------------------------------------------
 *
 * API 35+
 *
 * Uses:
 *
 * PdfRenderer.Page.searchText()
 *
 * This provides accurate PDF-coordinate highlight rectangles.
 */
@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
private fun searchPdfNative(
    context: Context,
    uri: Uri,
    query: String,
    password: String?
): List<PdfSearchPageResult> {

    val result =
        mutableListOf<PdfSearchPageResult>()

    val descriptor =
        context.contentResolver
            .openFileDescriptor(
                uri,
                "r"
            )
            ?: throw IllegalStateException(
                "${context.getString(
                    R.string.unable_to_open_pdf
                )}: $uri"
            )

    descriptor.use { parcelFileDescriptor ->

        val loadParams =
            LoadParams.Builder()
                .setPassword(password)
                .build()

        val renderer =
            PdfRenderer(
                parcelFileDescriptor,
                loadParams
            )

        renderer.use {

            for (
            pageIndex in 0 until renderer.pageCount
            ) {

                renderer
                    .openPage(pageIndex)
                    .use { page ->

                        val matches =
                            page.searchText(query)

                        if (matches.isNotEmpty()) {

                            val highlightRects =
                                matches.flatMap { match ->

                                    match.bounds.map { bounds ->

                                        PdfHighlightRect(
                                            left = bounds.left,
                                            top = bounds.top,
                                            right = bounds.right,
                                            bottom = bounds.bottom
                                        )
                                    }
                                }

                            result.add(
                                PdfSearchPageResult(
                                    pageIndex = pageIndex,
                                    matchCount = matches.size,
                                    matches = highlightRects
                                )
                            )
                        }
                    }
            }
        }
    }

    return result
}

/**
 * ------------------------------------------------------------
 * PDFBOX SEARCH
 * ------------------------------------------------------------
 *
 * Used on Android versions below API 35.
 *
 * PDFBox extracts the actual text and TextPosition information.
 *
 * We then:
 *
 * 1. Build the page text.
 * 2. Find the query inside that text.
 * 3. Convert matching TextPosition objects into rectangles.
 *
 * The rectangles use PDF coordinates (points), just like
 * PdfRenderer.searchText().
 */
private fun searchPdfWithPdfBox(
    context: Context,
    uri: Uri,
    query: String,
    password: String?
): List<PdfSearchPageResult> {

    val result =
        mutableListOf<PdfSearchPageResult>()

    val inputStream =
        context.contentResolver
            .openInputStream(uri)
            ?: throw IllegalStateException(
                "${context.getString(
                    R.string.unable_to_open_pdf
                )}: $uri"
            )

    inputStream.use { stream ->

        val document =
            if (password.isNullOrEmpty()) {

                PDDocument.load(
                    stream
                )

            } else {

                PDDocument.load(
                    stream,
                    password
                )
            }

        document.use {

            for (
            pageIndex in 0 until document.numberOfPages
            ) {

                val page =
                    document.getPage(pageIndex)

                val extractor =
                    PdfBoxSearchTextStripper(
                        query = query
                    )

                extractor.startPage =
                    pageIndex + 1

                extractor.endPage =
                    pageIndex + 1

                /*
                 * PDFBox performs extraction for this page.
                 */
                extractor.getText(document)

                if (extractor.matchCount > 0) {

                    result.add(
                        PdfSearchPageResult(
                            pageIndex = pageIndex,
                            matchCount =
                                extractor.matchCount,
                            matches =
                                extractor.matchRects
                        )
                    )
                }
            }
        }
    }

    return result
}

/**
 * ------------------------------------------------------------
 * PDFBOX SEARCH TEXT STRIPPER
 * ------------------------------------------------------------
 *
 * Collects TextPosition objects while PDFBox extracts text.
 *
 * PDFBox TextPosition contains:
 *
 * - Unicode text
 * - X position
 * - Y position
 * - width
 * - height
 *
 * That allows us to create highlight rectangles.
 */
private class PdfBoxSearchTextStripper(
    private val query: String
) : PDFTextStripper() {

    private data class CharacterPosition(
        val character: Char,
        val x: Float,
        val y: Float,
        val width: Float,
        val height: Float
    )

    private val characters =
        mutableListOf<CharacterPosition>()

    var matchCount: Int = 0
        private set

    val matchRects =
        mutableListOf<PdfHighlightRect>()

    init {

        /*
         * We don't want PDFBox to add its own output
         * formatting because we are constructing the
         * searchable text ourselves.
         */
        sortByPosition = true
    }

    override fun processTextPosition(
        text: TextPosition
    ) {

        val unicode =
            text.unicode ?: return

        /*
         * PDFBox TextPosition normally represents one or
         * more characters.
         *
         * Add every character so that query matching can
         * work at character level.
         */
        for (character in unicode) {

            characters.add(
                CharacterPosition(
                    character = character,
                    x = text.xDirAdj,
                    y = text.yDirAdj,
                    width = text.widthDirAdj,
                    height = text.heightDir
                )
            )
        }

        super.processTextPosition(text)
    }

    override fun writeString(
        text: String,
        textPositions:
        MutableList<TextPosition>
    ) {

        /*
         * We intentionally don't use PDFBox's generated
         * string for searching.
         *
         * processTextPosition() already collected all
         * characters and their coordinates.
         */
    }

    override fun endPage(
        page: PDPage
    ) {

        performSearch()

        super.endPage(page)
    }

    private fun performSearch() {

        if (characters.isEmpty()) {
            return
        }

        val pageText =
            buildString {
                characters.forEach {
                    append(it.character)
                }
            }

        val normalizedPageText =
            pageText.lowercase()

        val normalizedQuery =
            query.trim().lowercase()

        if (normalizedQuery.isEmpty()) {
            return
        }

        var searchStart = 0

        while (true) {

            val matchIndex =
                normalizedPageText.indexOf(
                    normalizedQuery,
                    startIndex = searchStart
                )

            if (matchIndex == -1) {
                break
            }

            val matchEnd =
                matchIndex +
                        normalizedQuery.length

            if (
                matchIndex < characters.size &&
                matchEnd <= characters.size
            ) {

                val matchingCharacters =
                    characters.subList(
                        matchIndex,
                        matchEnd
                    )

                addMatchRectangles(
                    matchingCharacters
                )

                matchCount++
            }

            searchStart =
                matchIndex + 1
        }
    }

    /**
     * Creates one or more rectangles for a match.
     *
     * A search match can span multiple PDF lines.
     *
     * Therefore characters are grouped approximately by
     * their Y coordinate.
     */
    private fun addMatchRectangles(
        positions: List<CharacterPosition>
    ) {

        if (positions.isEmpty()) {
            return
        }

        val lineGroups =
            positions.groupBy { position ->

                /*
                 * PDF coordinates are floating point.
                 *
                 * Rounding to one decimal place groups
                 * characters belonging to the same line.
                 */
                (position.y * 10f).toInt()
            }

        lineGroups.values.forEach { line ->

            if (line.isEmpty()) {
                return@forEach
            }

            val left =
                line.minOf {
                    it.x
                }

            val top =
                line.minOf {
                    it.y
                }

            val right =
                line.maxOf {
                    it.x + it.width
                }

            val bottom =
                line.maxOf {
                    it.y + it.height
                }

            matchRects.add(
                PdfHighlightRect(
                    left = left,
                    top = top,
                    right = right,
                    bottom = bottom
                )
            )
        }
    }
}

/**
 * ------------------------------------------------------------
 * OPEN PDF DOCUMENT
 * ------------------------------------------------------------
 */
data class OpenPdfDocument(
    val uri: Uri,
    val title: String,
    val sizeBytes: Long = 0L,
    val lastModified: Long = 0L
)
