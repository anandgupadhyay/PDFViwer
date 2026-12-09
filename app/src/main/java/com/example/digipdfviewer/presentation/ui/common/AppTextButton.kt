package com.example.digipdfviewer.presentation.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.example.digipdfviewer.presentation.ui.theme.Dimen
import com.example.digipdfviewer.presentation.ui.theme.FontManrope

@Composable
fun AppTextButton(modifier: Modifier,
              text: String,
              bgColor: Color = MaterialTheme.colorScheme.background,
              textColor: Color = MaterialTheme.colorScheme.primary,
              horizontalPadding: Dp = Dimen.dimen10,
              onClick: () -> Unit){

    Box(
        modifier = modifier
            .height(Dimen.buttonHeight)
           /* .shadow(
                elevation = Dimen.dimen3,
                shape = RoundedCornerShape(Dimen.buttonCornerRadius),
                clip = false
            )
            .clip(RoundedCornerShape(Dimen.buttonCornerRadius))*/
            .clickable(
                enabled = true,
                onClick = onClick
            )
            /*.background(
                color = bgColor,
                shape = RoundedCornerShape(Dimen.buttonCornerRadius)
            )*/,
        contentAlignment = Alignment.Center
    ) {
        Text(
            modifier = Modifier
                .padding(horizontal = horizontalPadding),
            text = text,
            style = TextStyle(
                fontWeight = FontWeight.Medium,
                color = textColor,
                fontSize = Dimen.txt14,
                fontFamily = FontManrope
            )
        )
    }
}