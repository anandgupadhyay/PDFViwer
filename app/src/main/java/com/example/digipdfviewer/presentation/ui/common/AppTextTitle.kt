package com.example.digipdfviewer.presentation.ui.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import com.example.digipdfviewer.presentation.ui.theme.Dimen

@Composable
fun AppTextTitle(
    modifier: Modifier,
    text: String,
    color: Color = MaterialTheme.colorScheme.onBackground,
    txtSize: TextUnit = Dimen.txt17,
) {

    Text(
        modifier = modifier,
        text = text,
        style = TextStyle(
            fontSize = txtSize,
            fontWeight = FontWeight.Bold,
            color = color,
        )
    )
}