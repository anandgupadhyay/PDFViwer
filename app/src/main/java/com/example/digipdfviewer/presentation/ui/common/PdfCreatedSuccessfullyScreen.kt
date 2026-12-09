package com.example.digipdfviewer.presentation.ui.common

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.digipdfviewer.presentation.utils.Const.toast
import com.example.digipdfviewer.R
import com.example.digipdfviewer.framework.data.model.SavedPdfInfo
import com.example.digipdfviewer.presentation.ui.theme.Dimen
import com.example.digipdfviewer.presentation.ui.theme.FontManrope
import java.io.File
import java.util.Locale

@Composable
fun PdfCreatedSuccessfullyScreen(
    pdfInfo: SavedPdfInfo,
    onCancel: () -> Unit,
    onRename: (SavedPdfInfo) -> Unit,
    onSaveAs: () -> Unit,
    onHome: () -> Unit,
    extraContent: (@Composable () -> Unit)? = null,
    onOpenPdf: (Uri) -> Unit,
) {

    var showRenameDialog by remember {
        mutableStateOf(false)
    }

    val context =
        LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            top = 12.dp,
                            end = 8.dp
                        )
            ) {

                IconButton(

                    onClick =
                        onCancel,

                    modifier =
                        Modifier.align(
                            Alignment.TopEnd
                        )
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Close,

                        contentDescription =
                            "Close",

                        tint =
                            Color.Black
                    )
                }
            }
        }

    ) { paddingValues ->

        Column(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(
                        horizontal = 20.dp
                    ),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )

            AppSuccessMsg(
                modifier = Modifier
                    .fillMaxWidth(),
                txt = stringResource(R.string.pdf_created_successfully)
            )


            Spacer(
                modifier =
                    Modifier.height(28.dp)
            )


            /*
             * ------------------------------------------------
             * PDF INFORMATION CARD
             * ------------------------------------------------
             */
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(
                                RoundedCornerShape(16.dp)
                            )
                            .background(
                                MaterialTheme.colorScheme.surface
                            )
                            .padding(16.dp)
                ) {

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {



                        Box(

                            modifier =
                                Modifier
                                    .size(54.dp)
                                    .clip(
                                        RoundedCornerShape(10.dp)
                                    ),
                            contentAlignment =
                                Alignment.Center
                        ) {

                            Image(
                                modifier = Modifier
                                    .fillMaxSize(),
                                painter = painterResource(R.drawable.ic_pdf),
                                contentDescription = ""
                            )
                        }


                        Spacer(
                            modifier =
                                Modifier.size(12.dp)
                        )


                        Column(
                            modifier =
                                Modifier.weight(1f)
                        ) {

                            Text(

                                text =
                                    pdfInfo.fileName,

                                color = MaterialTheme.colorScheme.onSurface,

                                fontWeight =
                                    FontWeight.SemiBold,

                                maxLines = 2,
                                fontFamily = FontManrope,
                                fontSize = Dimen.txt12
                            )


                            Spacer(
                                modifier =
                                    Modifier.height(5.dp)
                            )


                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(

                                    text =
                                        formatFileSize(
                                            pdfInfo.sizeBytes
                                        ),

                                    color =
                                        MaterialTheme.colorScheme.tertiary,

                                    style =
                                        MaterialTheme.typography.bodySmall,
                                    fontFamily = FontManrope
                                )


                                Text(
                                    text = "  •  ",
                                    color = Color.Gray
                                )


                                Text(

                                    text =
                                        "${pdfInfo.pageCount} ${
                                            if (pdfInfo.pageCount == 1) {
                                                stringResource(R.string.page).lowercase()
                                            } else {
                                                stringResource(R.string.pages).lowercase()
                                            }
                                        }",

                                    color = MaterialTheme.colorScheme.tertiary,

                                    style =
                                        MaterialTheme.typography.bodySmall,
                                    fontFamily = FontManrope
                                )
                            }
                        }
                    }


                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )


                    /*
                     * ------------------------------------------------
                     * SAVED PATH
                     * ------------------------------------------------
                     */

                    Row(

                        modifier =
                            Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.Top
                    ) {

                        Image(
                            modifier =
                                Modifier.size(22.dp),
                            painter = painterResource(R.drawable.ic_save),
                            contentDescription = ""
                        )


                        Spacer(
                            modifier =
                                Modifier.size(10.dp)
                        )


                        Column(
                            modifier =
                                Modifier.weight(1f)
                        ) {

                            Text(

                                text =
                                    stringResource(R.string.saved_in),

                                color = MaterialTheme.colorScheme.tertiary,

                                style =
                                    MaterialTheme.typography.bodySmall,
                                fontFamily = FontManrope
                            )


                            Spacer(
                                modifier =
                                    Modifier.height(3.dp)
                            )


                            Text(

                                text =
                                    pdfInfo.savedPath,

                                color = MaterialTheme.colorScheme.onSurface,

                                style =
                                    MaterialTheme.typography.bodyMedium,
                                fontFamily = FontManrope
                            )
                        }
                    }
                }
            }


            /*
             * ------------------------------------------------
             * ACTIONS
             * ------------------------------------------------
             */

            Row(

                modifier =
                    Modifier
                        .padding(
                            top = Dimen.dimen20
                        )
                        .fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(Dimen.dimen20)
            ) {

                AppButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.rename),
                ) {
                    showRenameDialog = true
                }

                AppButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.home),
                ) {
                    onHome()
                }
            }


            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )


            Row(

                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(Dimen.dimen20)
            ) {

                AppButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.open)
                ) {
                    /*openPdf(
                        context,
                        pdfInfo.uri
                    )*/
                    onOpenPdf(pdfInfo.uri)
                }

                AppButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.share)
                ) {
                    sharePdf(
                        context,
                        pdfInfo.uri
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier
                        .height(20.dp)
                        .navigationBarsPadding()
            )
        }
    }


    if (showRenameDialog) {

        RenamePdfDialog(

            currentFileName =
                pdfInfo.fileName,

            onDismiss = {
                showRenameDialog = false
            },

            onRename = { newName ->

                val renamed =
                    renameSavedPdf(
                        context =
                            context,

                        pdfInfo =
                            pdfInfo,

                        newName =
                            newName
                    )

                renamed
                    .onSuccess { updatedInfo ->

                        showRenameDialog = false

                        onRename(updatedInfo)
                    }
                    .onFailure { error ->

                        context.toast(error.message ?: "Unable to rename PDF")
                    }
            }
        )
    }
}


@Composable
private fun PdfActionButton(
    text: String,
    modifier: Modifier,
    onClick: () -> Unit
) {

    Button(

        onClick =
            onClick,

        modifier =
            modifier
    ) {

        Text(
            text = text,
            maxLines = 1
        )
    }
}

private fun openPdf(
    context: Context,
    uri: Uri
) {

    val intent =
        Intent(
            Intent.ACTION_VIEW
        ).apply {

            setDataAndType(
                uri,
                "application/pdf"
            )

            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }

    runCatching {

        context.startActivity(intent)

    }.onFailure {

        context.toast("No PDF viewer app found.")
    }
}

private fun sharePdf(
    context: Context,
    uri: Uri
) {

    val shareIntent =
        Intent(
            Intent.ACTION_SEND
        ).apply {

            type =
                "application/pdf"

            putExtra(
                Intent.EXTRA_STREAM,
                uri
            )

            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }

    context.startActivity(
        Intent.createChooser(
            shareIntent,
            "Share PDF"
        )
    )
}

@Composable
private fun RenamePdfDialog(
    currentFileName: String,
    onDismiss: () -> Unit,
    onRename: (String) -> Unit
) {

    var fileName by remember {

        mutableStateOf(
            currentFileName
                .removeSuffix(".pdf")
        )
    }


    AlertDialog(

        onDismissRequest =
            onDismiss,

        title = {

            Text(

                text =
                    "Rename PDF",

                color =
                    Color.Black,

                fontWeight =
                    FontWeight.Bold
            )
        },

        text = {

            OutlinedTextField(

                value =
                    fileName,

                onValueChange = { value ->

                    fileName =
                        value
                            .removeSuffix(".pdf")
                            .removeSuffix(".PDF")
                },

                singleLine = true,

                modifier =
                    Modifier.fillMaxWidth(),

                trailingIcon = {

                    Text(

                        text =
                            ".pdf",

                        color =
                            Color.Gray,

                        modifier =
                            Modifier.padding(
                                end = 8.dp
                            )
                    )
                }
            )
        },

        dismissButton = {

            TextButton(
                onClick =
                    onDismiss
            ) {

                Text(
                    text = "Cancel"
                )
            }
        },

        confirmButton = {

            TextButton(

                enabled =
                    fileName.trim().isNotEmpty(),

                onClick = {

                    onRename(
                        sanitizePdfFileName(
                            fileName
                        )
                    )
                }
            ) {

                Text(
                    text = "Rename"
                )
            }
        }
    )
}

private fun renameSavedPdf(
    context: Context,
    pdfInfo: SavedPdfInfo,
    newName: String
): Result<SavedPdfInfo> {

    return runCatching {

        val cleanName =
            sanitizePdfFileName(
                newName
            )

        val finalName =
            "$cleanName.pdf"


        /*
         * ----------------------------------------------------
         * LEGACY FILE URI
         * ----------------------------------------------------
         */

        if (
            pdfInfo.uri.scheme ==
            "file"
        ) {

            val oldFile =
                File(
                    requireNotNull(
                        pdfInfo.uri.path
                    )
                )

            val newFile =
                File(
                    oldFile.parentFile,
                    finalName
                )

            if (
                newFile.exists() &&
                newFile.absolutePath !=
                oldFile.absolutePath
            ) {

                error(
                    "A PDF with this name already exists."
                )
            }

            if (!oldFile.renameTo(newFile)) {

                error(
                    "Unable to rename PDF."
                )
            }

            return@runCatching SavedPdfInfo(

                uri =
                    Uri.fromFile(
                        newFile
                    ),

                fileName =
                    finalName,

                sizeBytes =
                    newFile.length(),

                pageCount =
                    pdfInfo.pageCount,

                savedPath =
                    newFile.parentFile?.absolutePath
                        ?: "Downloads"
            )
        }


        /*
         * ----------------------------------------------------
         * CONTENT URI / MEDIASTORE / DOCUMENT PROVIDER
         * ----------------------------------------------------
         */

        val values =
            ContentValues().apply {

                put(
                    MediaStore.MediaColumns.DISPLAY_NAME,
                    finalName
                )
            }

        val updatedRows =
            context.contentResolver.update(
                pdfInfo.uri,
                values,
                null,
                null
            )

        if (updatedRows <= 0) {

            error(
                "Unable to rename PDF."
            )
        }


        SavedPdfInfo(

            uri =
                pdfInfo.uri,

            fileName =
                finalName,

            sizeBytes =
                pdfInfo.sizeBytes,

            pageCount =
                pdfInfo.pageCount,

            savedPath =
                pdfInfo.savedPath
        )
    }

}

