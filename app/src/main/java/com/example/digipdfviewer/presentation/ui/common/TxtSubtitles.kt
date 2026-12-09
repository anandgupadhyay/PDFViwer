package com.example.digipdfviewer.presentation.ui.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.example.digipdfviewer.presentation.ui.theme.Dimen
import com.example.digipdfviewer.presentation.ui.theme.FontManrope

@Composable
fun TxtSubtitles(
    modifier: Modifier = Modifier,
    txt: String
) {
    Text(
        text = txt,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
        fontFamily = FontManrope,
        fontSize = Dimen.txt15,
        modifier = modifier
    )
}