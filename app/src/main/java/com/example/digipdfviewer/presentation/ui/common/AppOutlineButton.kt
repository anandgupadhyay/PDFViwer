package com.example.digipdfviewer.presentation.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.example.digipdfviewer.presentation.ui.theme.Dimen
import com.example.digipdfviewer.presentation.ui.theme.FontManrope

@Composable
fun AppOutlineButton(
    modifier: Modifier,
    txt: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        modifier = modifier
            .height(Dimen.buttonHeight),
        onClick = onClick,
        shape = RoundedCornerShape(Dimen.extraSmallCornerRadius),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(
            width = Dimen.dimen1,
            color = MaterialTheme.colorScheme.primary
        )
    ) {

        Text(
            text = txt,
            style = TextStyle(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = Dimen.txt14,
                fontFamily = FontManrope
            )
        )
    }
}