package com.example.digipdfviewer.presentation.ui.common

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.example.digipdfviewer.R
import com.example.digipdfviewer.framework.data.model.Compression
import com.example.digipdfviewer.framework.data.model.ImageQuality
import com.example.digipdfviewer.framework.data.model.PdfPageSize
import com.example.digipdfviewer.framework.data.model.PdfSaveOptions
import com.example.digipdfviewer.framework.data.model.SaveLocation
import com.example.digipdfviewer.framework.data.model.SavedPdfInfo
import com.example.digipdfviewer.presentation.ui.theme.Dimen
import com.example.digipdfviewer.presentation.ui.theme.FontManrope
import com.example.digipdfviewer.presentation.utils.Const
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min
import kotlin.math.roundToInt


/*
 * ============================================================
 * SAVE PDF BOTTOM SHEET
 * ============================================================
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavePdfBottomSheet(
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onSave: (PdfSaveOptions) -> Unit
) {

    var fileName by remember {
        mutableStateOf(
            Const.createDefaultPdfFileName()
        )
    }

    var selectedPageSize by remember {
        mutableStateOf(
            PdfPageSize.A4
        )
    }

    var selectedImageQuality by remember {
        mutableStateOf(
            ImageQuality.MEDIUM
        )
    }

    var selectedCompression by remember {
        mutableStateOf(
            Compression.BALANCED
        )
    }

    var selectedSaveLocation by remember {
        mutableStateOf(
            SaveLocation.DOWNLOADS
        )
    }

    ModalBottomSheet(

        onDismissRequest =
            onDismiss,

        sheetState =
            sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {

        Column(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(
                        horizontal = Dimen.dimen20
                    )
        ) {

            /*
             * ------------------------------------------------
             * TITLE
             * ------------------------------------------------
             */

            Text(

                text =
                    stringResource(R.string.save_pdf),

                color =
                    MaterialTheme.colorScheme.onSurface,

                fontWeight =
                    FontWeight.Bold,

                style =
                    MaterialTheme.typography.titleLarge,

                modifier =
                    Modifier.padding(
                        bottom = Dimen.dimen20
                    ),
                fontFamily = FontManrope
            )


            /*
             * ------------------------------------------------
             * FILE NAME
             * ------------------------------------------------
             */
            TxtSubtitles(
                modifier = Modifier.padding(
                    bottom = Dimen.dimen6
                ),
                txt = stringResource(R.string.file_name))


            OutlinedTextField(

                value =
                    fileName,

                onValueChange = { value ->

                    /*
                     * Remove the extension if the user
                     * tries to type it manually.
                     */
                    fileName =
                        value
                            .replace(
                                ".pdf",
                                "",
                                ignoreCase = true
                            )
                },

                singleLine = true,

                modifier =
                    Modifier.fillMaxWidth(),

                keyboardOptions =
                    KeyboardOptions(
                        keyboardType =
                            KeyboardType.Text
                    ),

                trailingIcon = {

                    Text(

                        text =
                            ".pdf",

                        color =
                            MaterialTheme.colorScheme.tertiary,

                        modifier =
                            Modifier.padding(
                                end = Dimen.dimen12
                            ),
                        fontFamily = FontManrope
                    )
                }
            )


            Spacer(
                modifier = Modifier.
                    height(Dimen.dimen20)
            )


            /*
             * ------------------------------------------------
             * PAGE SIZE
             * ------------------------------------------------
             */

            TxtSubtitles(
                modifier = Modifier.padding(bottom = Dimen.dimen10),
                txt = stringResource(R.string.page_size))


            PdfOptionRow(

                options =
                    listOf(
                        PdfPageSize.AUTO to stringResource(R.string.auto),
                        PdfPageSize.A4 to stringResource(R.string.a_four),
                        PdfPageSize.LETTER to stringResource(R.string.letter),
                        PdfPageSize.LEGAL to stringResource(R.string.legal),
                        PdfPageSize.A3 to stringResource(R.string.a_three)
                    ),

                selected =
                    selectedPageSize,

                onSelected = {
                    selectedPageSize = it
                }
            )


            Spacer(
                modifier = Modifier.height(Dimen.dimen20)
            )


            /*
             * ------------------------------------------------
             * IMAGE QUALITY
             * ------------------------------------------------
             */

            TxtSubtitles(
                modifier = Modifier.padding(
                    bottom = Dimen.dimen10
                ),
                txt = stringResource(R.string.image_quality)
            )


            PdfOptionRow(

                options =
                    listOf(
                        ImageQuality.LOW to stringResource(R.string.low),
                        ImageQuality.MEDIUM to stringResource(R.string.medium),
                        ImageQuality.HIGH to stringResource(R.string.high)
                    ),

                selected =
                    selectedImageQuality,

                onSelected = {
                    selectedImageQuality = it
                }
            )


            Spacer(
                modifier =Modifier.
                    height(Dimen.dimen20)
            )


            /*
             * ------------------------------------------------
             * COMPRESSION
             * ------------------------------------------------
             */
            TxtSubtitles(
                modifier = Modifier.padding(
                    bottom = Dimen.dimen10
                ),
                txt = stringResource(R.string.compression)
            )


            PdfOptionRow(

                options =
                    listOf(
                        Compression.OFF to stringResource(R.string.off),
                        Compression.BALANCED to stringResource(R.string.balanced),
                        Compression.STRONG to stringResource(R.string.strong)
                    ),

                selected =
                    selectedCompression,

                onSelected = {
                    selectedCompression = it
                }
            )


            Spacer(
                modifier =Modifier.
                    height(Dimen.dimen20)
            )


            /*
             * ------------------------------------------------
             * SAVE TO
             * ------------------------------------------------
             */
            TxtSubtitles(
                modifier =
                    Modifier.padding(
                        bottom = Dimen.dimen6
                    ),
                txt = stringResource(R.string.save_to)
            )


            SaveLocationRow(

                text =
                    stringResource(R.string.downloads_folder),

                selected =
                    selectedSaveLocation ==
                            SaveLocation.DOWNLOADS,
                onClick = {
                    selectedSaveLocation =
                        SaveLocation.DOWNLOADS
                }
            )


            SaveLocationRow(

                text = stringResource(R.string.choose_location),

                selected =
                    selectedSaveLocation ==
                            SaveLocation.CHOOSE_LOCATION,

                onClick = {

                    selectedSaveLocation =
                        SaveLocation.CHOOSE_LOCATION
                }
            )


            Spacer(
                modifier =Modifier.
                    height(Dimen.dimen20)
            )


            HorizontalDivider()


            Spacer(
                modifier =Modifier.
                    height(Dimen.dimen16)
            )


            /*
             * ------------------------------------------------
             * BUTTONS
             * ------------------------------------------------
             */

            Row(

                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(Dimen.dimen12)
            ) {

                AppButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.cancel)
                ) {
                    onDismiss()
                }

                AppButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.save)
                ) {
                    if (fileName.trim().isNotEmpty()){
                        val cleanName = sanitizePdfFileName(fileName)
                        onSave(
                            PdfSaveOptions(
                                fileName = "$cleanName.pdf",
                                pageSize = selectedPageSize,
                                imageQuality = selectedImageQuality,
                                compression = selectedCompression,
                                saveLocation = selectedSaveLocation
                            )
                        )
                    }
                }
            }


            Spacer(
                modifier =Modifier.
                    height(Dimen.dimen16)
            )
        }
    }
}


/*
 * ============================================================
 * OPTION ROW
 * ============================================================
 */

@Composable
private fun <T> PdfOptionRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelected: (T) -> Unit
) {

    Row(

        modifier =
            Modifier
                .fillMaxWidth()
                .horizontalScroll(
                    rememberScrollState()
                ),

        horizontalArrangement =
            Arrangement.spacedBy(Dimen.dimen8)
    ) {

        options.forEach { (value, label) ->

            val isSelected =
                selected == value

            Box(

                modifier =
                    Modifier
                        .clip(
                            RoundedCornerShape(Dimen.dimen8)
                        )
                        .border(

                            width =
                                Dimen.dimen1,

                            color =
                                if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.tertiary
                                },

                            shape =
                                RoundedCornerShape(Dimen.dimen8)
                        )
                        .clickable {
                            onSelected(value)
                        }
                        .padding(
                            horizontal = Dimen.dimen16,
                            vertical = Dimen.dimen11
                        ),

                contentAlignment =
                    Alignment.Center
            ) {

                Text(

                    text =
                        label,

                    color =
                        if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.tertiary
                        },

                    fontWeight =
                        if (isSelected) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Normal
                        },

                    textAlign =
                        TextAlign.Center
                )
            }
        }
    }
}


/*
 * ============================================================
 * SAVE LOCATION
 * ============================================================
 */

@Composable
private fun SaveLocationRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    Row(

        modifier =
            Modifier
                .fillMaxWidth()
                .clip(
                    RoundedCornerShape(Dimen.dimen8)
                )
                .clickable(
                    onClick = onClick
                )
                .padding(
                    vertical = Dimen.dimen4
                ),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        RadioButton(

            selected =
                selected,

            onClick =
                onClick
        )

        Text(

            text =
                text,

            color =
                MaterialTheme.colorScheme.onSurface,

            modifier =
                Modifier.padding(
                    start = Dimen.dimen4
                )
        )
    }
}


/*
 * ============================================================
 * FILE NAME
 * ============================================================
 */

fun sanitizePdfFileName(
    name: String
): String {

    val cleaned =
        name
            .trim()
            .removeSuffix(".pdf")
            .removeSuffix(".PDF")
            .replace(
                Regex("""[\\/:*?"<>|]"""),
                "_"
            )
            .trim()

    return cleaned.ifBlank {
        Const.createDefaultPdfFileName()
    }
}


/*
 * ============================================================
 * MAIN PDF GENERATION
 * ============================================================
 */

suspend fun saveImagesAsPdf(
    context: Context,
    imageUris: List<Uri>,
    options: PdfSaveOptions,
    destinationUri: Uri?
): Result<SavedPdfInfo> {

    return runCatching {

        if (imageUris.isEmpty()) {
            error("No images available.")
        }

        val pdfDocument =
            PdfDocument()

        var outputUri: Uri? = null
        var legacyFile: File? = null
        var mediaStorePending = false

        try {

            /*
             * ------------------------------------------------
             * CREATE DESTINATION
             * ------------------------------------------------
             */

            if (destinationUri != null) {

                /*
                 * User selected "Choose location".
                 */
                outputUri = destinationUri

            } else {

                /*
                 * User selected Downloads.
                 */
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                    val values =
                        ContentValues().apply {

                            put(
                                MediaStore.Downloads.DISPLAY_NAME,
                                options.fileName
                            )

                            put(
                                MediaStore.Downloads.MIME_TYPE,
                                "application/pdf"
                            )

                            put(
                                MediaStore.Downloads.IS_PENDING,
                                1
                            )
                        }

                    outputUri =
                        context.contentResolver.insert(
                            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                            values
                        )
                            ?: error(
                                "Unable to create PDF in Downloads."
                            )

                    mediaStorePending = true

                } else {

                    @Suppress("DEPRECATION")
                    val downloadsDirectory =
                        Environment.getExternalStoragePublicDirectory(
                            Environment.DIRECTORY_DOWNLOADS
                        )

                    if (!downloadsDirectory.exists()) {
                        downloadsDirectory.mkdirs()
                    }

                    legacyFile =
                        createUniqueFile(
                            directory =
                                downloadsDirectory,

                            fileName =
                                options.fileName
                        )
                }
            }


            /*
             * ------------------------------------------------
             * CREATE PDF PAGES
             * ------------------------------------------------
             */

            imageUris.forEachIndexed { index, uri ->

                var bitmap =
                    loadBitmapForPdf(
                        context =
                            context,

                        uri =
                            uri,

                        quality =
                            options.imageQuality
                    )
                        ?: error(
                            "Unable to load image for page ${index + 1}."
                        )

                try {

                    /*
                     * Apply compression.
                     *
                     * PdfDocument itself does not expose a direct
                     * PDF JPEG compression setting, so we compress
                     * the source bitmap before drawing it.
                     */
                    bitmap =
                        compressBitmap(
                            bitmap =
                                bitmap,

                            compression =
                                options.compression
                        )

                    val pageSize =
                        calculatePdfPageSize(
                            bitmap =
                                bitmap,

                            pageSize =
                                options.pageSize
                        )

                    val pageInfo =
                        PdfDocument.PageInfo.Builder(

                            pageSize.width,

                            pageSize.height,

                            index + 1

                        ).create()

                    val page =
                        pdfDocument.startPage(
                            pageInfo
                        )

                    try {

                        val canvas =
                            page.canvas

                        canvas.drawColor(
                            Color.WHITE
                        )

                        val destinationRect =
                            calculateImageRect(

                                bitmapWidth =
                                    bitmap.width,

                                bitmapHeight =
                                    bitmap.height,

                                pageWidth =
                                    pageSize.width,

                                pageHeight =
                                    pageSize.height
                            )

                        val paint =
                            Paint(
                                Paint.ANTI_ALIAS_FLAG or
                                        Paint.FILTER_BITMAP_FLAG
                            )

                        canvas.drawBitmap(
                            bitmap,
                            null,
                            destinationRect,
                            paint
                        )

                    } finally {

                        pdfDocument.finishPage(
                            page
                        )
                    }

                } finally {

                    if (!bitmap.isRecycled) {
                        bitmap.recycle()
                    }
                }
            }


            /*
             * ------------------------------------------------
             * WRITE PDF
             * ------------------------------------------------
             */

            if (legacyFile != null) {

                FileOutputStream(
                    legacyFile
                ).use { outputStream ->

                    pdfDocument.writeTo(
                        outputStream
                    )
                }

                outputUri =
                    Uri.fromFile(
                        legacyFile
                    )

            } else {

                val uri =
                    outputUri
                        ?: error(
                            "PDF destination is unavailable."
                        )

                context.contentResolver
                    .openOutputStream(uri, "w")
                    .use { outputStream ->

                        requireNotNull(outputStream) {
                            "Unable to open PDF output stream."
                        }

                        pdfDocument.writeTo(
                            outputStream
                        )
                    }
            }


            /*
             * ------------------------------------------------
             * COMPLETE MEDIASTORE FILE
             * ------------------------------------------------
             */

            if (
                mediaStorePending &&
                outputUri != null &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
            ) {

                val values =
                    ContentValues().apply {

                        put(
                            MediaStore.Downloads.IS_PENDING,
                            0
                        )
                    }

                context.contentResolver.update(
                    outputUri,
                    values,
                    null,
                    null
                )
            }


            val finalUri =
                requireNotNull(outputUri)

            val savedFileSize =
                getSavedFileSize(
                    context = context,
                    uri = finalUri,
                    legacyFile = legacyFile
                )

            val savedPath =
                getSavedFilePath(
                    context = context,
                    uri = finalUri,
                    legacyFile = legacyFile,
                    saveLocation = options.saveLocation
                )

            SavedPdfInfo(
                uri = finalUri,
                fileName = options.fileName,
                sizeBytes = savedFileSize,
                pageCount = imageUris.size,
                savedPath = savedPath
            )

        } catch (e: Exception) {

            /*
             * Delete incomplete MediaStore file.
             */
            if (
                mediaStorePending &&
                outputUri != null
            ) {

                runCatching {
                    context.contentResolver.delete(
                        outputUri,
                        null,
                        null
                    )
                }
            }

            /*
             * Delete incomplete legacy file.
             */
            if (legacyFile != null) {

                runCatching {
                    legacyFile.delete()
                }
            }

            throw e

        } finally {

            pdfDocument.close()
        }
    }
}


/*
 * ============================================================
 * UNIQUE FILE FOR ANDROID <= 9
 * ============================================================
 */

private fun createUniqueFile(
    directory: File,
    fileName: String
): File {

    val originalName =
        fileName.removeSuffix(".pdf")

    var file =
        File(
            directory,
            "$originalName.pdf"
        )

    var counter = 1

    while (file.exists()) {

        file =
            File(
                directory,
                "${originalName}_$counter.pdf"
            )

        counter++
    }

    return file
}


/*
 * ============================================================
 * PDF PAGE SIZE
 * ============================================================
 */

data class PdfPageDimensions(
    val width: Int,
    val height: Int
)


private fun calculatePdfPageSize(
    bitmap: Bitmap,
    pageSize: PdfPageSize
): PdfPageDimensions {

    val portraitSize =
        when (pageSize) {

            PdfPageSize.A4 ->
                PdfPageDimensions(
                    width = 595,
                    height = 842
                )

            PdfPageSize.LETTER ->
                PdfPageDimensions(
                    width = 612,
                    height = 792
                )

            PdfPageSize.LEGAL ->
                PdfPageDimensions(
                    width = 612,
                    height = 1008
                )

            PdfPageSize.A3 ->
                PdfPageDimensions(
                    width = 842,
                    height = 1191
                )

            PdfPageSize.AUTO -> {
                return calculateAutoPageSize(bitmap)
            }
        }

    /*
     * Automatically use landscape page orientation when
     * the scanned image itself is landscape.
     */
    return if (bitmap.width > bitmap.height) {

        PdfPageDimensions(
            width =
                portraitSize.height,

            height =
                portraitSize.width
        )

    } else {

        portraitSize
    }
}


/*
 * ============================================================
 * AUTO PAGE SIZE
 * ============================================================
 */

private fun calculateAutoPageSize(
    bitmap: Bitmap
): PdfPageDimensions {

    val maxDimension =
        842f

    val imageWidth =
        bitmap.width.toFloat()

    val imageHeight =
        bitmap.height.toFloat()

    return if (imageWidth >= imageHeight) {

        val width =
            maxDimension

        val height =
            maxDimension *
                    imageHeight /
                    imageWidth

        PdfPageDimensions(

            width =
                width.roundToInt()
                    .coerceAtLeast(1),

            height =
                height.roundToInt()
                    .coerceAtLeast(1)
        )

    } else {

        val height =
            maxDimension

        val width =
            maxDimension *
                    imageWidth /
                    imageHeight

        PdfPageDimensions(

            width =
                width.roundToInt()
                    .coerceAtLeast(1),

            height =
                height.roundToInt()
                    .coerceAtLeast(1)
        )
    }
}


/*
 * ============================================================
 * IMAGE FIT
 * ============================================================
 */

private fun calculateImageRect(
    bitmapWidth: Int,
    bitmapHeight: Int,
    pageWidth: Int,
    pageHeight: Int
): Rect {

    val scale =
        min(

            pageWidth.toFloat() /
                    bitmapWidth.toFloat(),

            pageHeight.toFloat() /
                    bitmapHeight.toFloat()
        )

    val scaledWidth =
        (
                bitmapWidth * scale
                ).roundToInt()

    val scaledHeight =
        (
                bitmapHeight * scale
                ).roundToInt()

    val left =
        (
                pageWidth -
                        scaledWidth
                ) / 2

    val top =
        (
                pageHeight -
                        scaledHeight
                ) / 2

    return Rect(

        left,

        top,

        left + scaledWidth,

        top + scaledHeight
    )
}


/*
 * ============================================================
 * LOAD IMAGE
 * ============================================================
 */

private fun loadBitmapForPdf(
    context: Context,
    uri: Uri,
    quality: ImageQuality
): Bitmap? {

    val inputStream =
        context.contentResolver
            .openInputStream(uri)
            ?: return null

    inputStream.use {

        val original =
            BitmapFactory.decodeStream(it)
                ?: return null

        return when (quality) {

            ImageQuality.HIGH -> {

                original
            }

            ImageQuality.MEDIUM -> {

                scaleBitmap(
                    bitmap =
                        original,

                    maxDimension =
                        2400
                )
            }

            ImageQuality.LOW -> {

                scaleBitmap(
                    bitmap =
                        original,

                    maxDimension =
                        1400
                )
            }
        }
    }
}


/*
 * ============================================================
 * SCALE IMAGE
 * ============================================================
 */

private fun scaleBitmap(
    bitmap: Bitmap,
    maxDimension: Int
): Bitmap {

    if (
        bitmap.width <= maxDimension &&
        bitmap.height <= maxDimension
    ) {
        return bitmap
    }

    val scale =
        min(

            maxDimension.toFloat() /
                    bitmap.width.toFloat(),

            maxDimension.toFloat() /
                    bitmap.height.toFloat()
        )

    val width =
        (
                bitmap.width * scale
                ).roundToInt()

    val height =
        (
                bitmap.height * scale
                ).roundToInt()

    val scaled =
        Bitmap.createScaledBitmap(
            bitmap,
            width,
            height,
            true
        )

    if (scaled !== bitmap) {
        bitmap.recycle()
    }

    return scaled
}


/*
 * ============================================================
 * COMPRESSION
 * ============================================================
 */

private fun compressBitmap(
    bitmap: Bitmap,
    compression: Compression
): Bitmap {

    val jpegQuality =
        when (compression) {

            Compression.OFF ->
                100

            Compression.BALANCED ->
                80

            Compression.STRONG ->
                60
        }

    /*
     * No additional compression.
     */
    if (jpegQuality == 100) {
        return bitmap
    }

    val outputStream =
        ByteArrayOutputStream()

    bitmap.compress(
        Bitmap.CompressFormat.JPEG,
        jpegQuality,
        outputStream
    )

    val compressedBytes =
        outputStream.toByteArray()

    val compressedBitmap =
        BitmapFactory.decodeByteArray(
            compressedBytes,
            0,
            compressedBytes.size
        )
            ?: return bitmap

    if (compressedBitmap !== bitmap) {
        bitmap.recycle()
    }

    return compressedBitmap
}

private fun getSavedFileSize(
    context: Context,
    uri: Uri,
    legacyFile: File?
): Long {

    legacyFile?.let {
        if (it.exists()) {
            return it.length()
        }
    }

    return runCatching {

        context.contentResolver
            .query(
                uri,
                arrayOf(
                    OpenableColumns.SIZE
                ),
                null,
                null,
                null
            )
            ?.use { cursor ->

                val sizeIndex =
                    cursor.getColumnIndex(
                        OpenableColumns.SIZE
                    )

                if (
                    sizeIndex >= 0 &&
                    cursor.moveToFirst()
                ) {
                    cursor.getLong(sizeIndex)
                } else {
                    0L
                }
            }
            ?: 0L

    }.getOrDefault(0L)
}

private fun getSavedFilePath(
    context: Context,
    uri: Uri,
    legacyFile: File?,
    saveLocation: SaveLocation
): String {

    legacyFile?.let {
        return it.parentFile?.absolutePath
            ?: "Downloads"
    }

    if (
        saveLocation ==
        SaveLocation.DOWNLOADS
    ) {

        return "Downloads"
    }

    /*
     * ACTION_CREATE_DOCUMENT can use different document
     * providers, so there isn't always a real filesystem path.
     */
    return "Selected location"
}