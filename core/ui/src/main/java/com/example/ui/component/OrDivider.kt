package com.example.ui.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun OrDivider(
    text: String = "OR",
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
    lineThickness: Dp = 1.dp,
    textPaddingHorizontal: Dp = 12.dp,
    textStyle: TextStyle = MaterialTheme.typography.labelMedium.copy(
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    )
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = lineThickness,
            color = lineColor
        )
        Text(
            text = text,
            style = textStyle,
            modifier = Modifier.padding(horizontal = textPaddingHorizontal)
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = lineThickness,
            color = lineColor
        )
    }
}
