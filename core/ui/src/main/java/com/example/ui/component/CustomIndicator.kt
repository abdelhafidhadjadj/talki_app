package com.example.ui.component


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CustomIndicator(
    count: Int,
    current: Int,
    modifier: Modifier = Modifier,
    dotSize: Dp = 8.dp,
    activeWidth: Dp = 34.dp,
    spacing: Dp = 8.dp,
    activeColor: Color = Color.White.copy(0.95f),
    inactiveColor: Color = Color.White.copy(0.4f)
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally),
        modifier = modifier
    ) {
        repeat(count) { i ->
            val active = i == current
            androidx.compose.foundation.layout.Box(
                Modifier
                    .height(dotSize)
                    .width(if (active) activeWidth else dotSize)
                    .background(
                        color = if (active) activeColor else inactiveColor,
                        shape = CircleShape
                    )
            )
        }
    }
}
