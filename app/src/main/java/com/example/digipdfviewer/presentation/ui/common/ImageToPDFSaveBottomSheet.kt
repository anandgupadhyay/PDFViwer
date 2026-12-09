package com.example.digipdfviewer.presentation.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.digipdfviewer.R
import com.example.digipdfviewer.presentation.ui.theme.Dimen
import com.example.digipdfviewer.presentation.ui.theme.FontManrope

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageToPDFSaveBottomSheet(
    defaultFileName: String,
    onDismiss: () -> Unit,
    onSave: (
        fileName: String,
        saveLocation: ImagePdfSaveLocation
    ) -> Unit
) {

    var fileName by remember {
        mutableStateOf(
            defaultFileName
                .removeSuffix(".pdf")
                .removeSuffix(".PDF")
        )
    }

    var saveLocation by remember {
        mutableStateOf(
            ImagePdfSaveLocation.DOWNLOADS
        )
    }

    val sheetState =
        rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(20.dp)
        ) {

            Text(
                text = stringResource(R.string.save_file),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontFamily = FontManrope
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            OutlinedTextField(
                value = fileName,

                onValueChange = { value ->

                    fileName =
                        value.replace(
                            ".pdf",
                            "",
                            ignoreCase = true
                        )
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true,

                trailingIcon = {

                    Text(
                        text = ".pdf",
                        color = Color.Gray,
                        modifier = Modifier.padding(
                            end = 12.dp
                        )
                    )
                }
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Text(
                text = stringResource(R.string.save_to),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontManrope
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            /*
             * -------------------------------------------------------
             * DOWNLOADS
             * -------------------------------------------------------
             */

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        saveLocation =
                            ImagePdfSaveLocation.DOWNLOADS
                    },

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                RadioButton(
                    selected =
                        saveLocation ==
                                ImagePdfSaveLocation.DOWNLOADS,

                    onClick = {

                        saveLocation =
                            ImagePdfSaveLocation.DOWNLOADS
                    }
                )

                Text(
                    text = stringResource(R.string.download_folder),
                    fontFamily = FontManrope,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            /*
             * -------------------------------------------------------
             * CHOOSE LOCATION
             * -------------------------------------------------------
             */

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {

                        saveLocation =
                            ImagePdfSaveLocation.CHOOSE_LOCATION
                    },

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                RadioButton(
                    selected =
                        saveLocation ==
                                ImagePdfSaveLocation.CHOOSE_LOCATION,

                    onClick = {

                        saveLocation =
                            ImagePdfSaveLocation.CHOOSE_LOCATION
                    }
                )

                Text(
                    text = stringResource(R.string.choose_location),
                    fontFamily = FontManrope,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            /*
             * -------------------------------------------------------
             * BUTTONS
             * -------------------------------------------------------
             */

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimen.buttonHeight),
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                AppOutlineButton(
                    modifier = Modifier.weight(1f),
                    txt = stringResource(R.string.cancel),
                    onClick = onDismiss
                )

                Button(
                    onClick = {

                        val cleanName =
                            sanitizeImagePdfFileName(
                                fileName
                            )

                        onSave(
                            cleanName,
                            saveLocation
                        )
                    },

                    enabled =
                        fileName
                            .trim()
                            .isNotEmpty(),

                    modifier =
                        Modifier.weight(1f),
                    shape = RoundedCornerShape(Dimen.cornerRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {

                    Text(
                        text = stringResource(R.string.save),
                        style = TextStyle(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.surface,
                            fontSize = Dimen.txt14,
                            fontFamily = FontManrope
                        )
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )
        }
    }
}


/*
 * ================================================================
 * SANITIZE FILE NAME
 * ================================================================
 */

fun sanitizeImagePdfFileName(
    name: String
): String {

    return name
        .trim()
        .removeSuffix(".pdf")
        .removeSuffix(".PDF")
        .replace(
            Regex("""[\\/:*?"<>|]"""),
            "_"
        )
        .trim()
        .ifBlank {
            "Image_To_PDF"
        }
}