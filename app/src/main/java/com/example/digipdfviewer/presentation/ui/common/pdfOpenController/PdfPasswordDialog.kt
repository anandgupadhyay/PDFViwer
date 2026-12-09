package com.example.digipdfviewer.presentation.ui.common.pdfOpenController

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun PdfPasswordDialog(
    pdfName: String,
    isCheckingPassword: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onOpen: (String) -> Unit
) {

    var password by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    Dialog(
        onDismissRequest = {
            if (!isCheckingPassword) {
                onDismiss()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !isCheckingPassword,
            dismissOnClickOutside = !isCheckingPassword
        )
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp)
                )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                /*
                 * ----------------------------------------------------
                 * LOCK ICON
                 * ----------------------------------------------------
                 */
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            color = MaterialTheme
                                .colorScheme
                                .primary
                                .copy(alpha = 0.10f),
                            shape = RoundedCornerShape(26.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Password protected",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(
                    modifier = Modifier.size(16.dp)
                )

                /*
                 * ----------------------------------------------------
                 * TITLE
                 * ----------------------------------------------------
                 */
                Text(
                    text = "Password Required",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(
                    modifier = Modifier.size(8.dp)
                )

                /*
                 * ----------------------------------------------------
                 * DESCRIPTION
                 * ----------------------------------------------------
                 */
                Text(
                    text = "$pdfName is protected. Enter its password to open it",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )

                Spacer(
                    modifier = Modifier.size(20.dp)
                )

                /*
                 * ----------------------------------------------------
                 * PASSWORD FIELD
                 * ----------------------------------------------------
                 */
                OutlinedTextField(
                    value = password,

                    onValueChange = {
                        password = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    singleLine = true,

                    enabled = !isCheckingPassword,

                    label = {
                        Text("Enter password")
                    },

                    visualTransformation =
                        if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },

                    trailingIcon = {

                        IconButton(
                            enabled = !isCheckingPassword,
                            onClick = {
                                passwordVisible =
                                    !passwordVisible
                            }
                        ) {

                            Icon(
                                imageVector =
                                    if (passwordVisible) {
                                        Icons.Default.VisibilityOff
                                    } else {
                                        Icons.Default.Visibility
                                    },
                                contentDescription =
                                    if (passwordVisible) {
                                        "Hide password"
                                    } else {
                                        "Show password"
                                    }
                            )
                        }
                    },

                    isError = errorMessage != null
                )

                /*
                 * ----------------------------------------------------
                 * ERROR
                 * ----------------------------------------------------
                 */
                if (errorMessage != null) {

                    Text(
                        text = errorMessage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 6.dp,
                                start = 4.dp
                            ),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(
                    modifier = Modifier.size(24.dp)
                )

                /*
                 * ----------------------------------------------------
                 * CANCEL / OPEN
                 * ----------------------------------------------------
                 */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Button(
                        modifier = Modifier.weight(1f),

                        enabled = !isCheckingPassword,

                        onClick = {
                            onDismiss()
                        },

                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                MaterialTheme
                                    .colorScheme
                                    .surfaceVariant,
                            contentColor =
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant
                        )
                    ) {

                        Text("Cancel")
                    }

                    Button(
                        modifier = Modifier.weight(1f),

                        enabled =
                            password.isNotEmpty() &&
                                    !isCheckingPassword,

                        onClick = {
                            onOpen(password)
                        }
                    ) {

                        Text(
                            text =
                                if (isCheckingPassword) {
                                    "Opening..."
                                } else {
                                    "Open"
                                }
                        )
                    }
                }
            }
        }
    }
}