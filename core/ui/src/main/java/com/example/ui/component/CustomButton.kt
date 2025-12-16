package com.example.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CustomButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,

    // colors (normal)
    container: Color = Color.White,
    content: Color = Color.Black,
    textColor: Color = Color.Black,

    // pressed colors (animated if animatePress = true)
    pressedContainer: Color = container.copy(alpha = 0.85f),
    pressedContent: Color = content,

    // border (normal + pressed)
    borderColor: Color = Color.Transparent,
    borderWidth: Dp = 0.dp,
    pressedBorderColor: Color = borderColor,
    pressedBorderWidth: Dp = borderWidth,

    // misc
    fontSize: TextUnit = 14.sp,
    animatePress: Boolean = true,
    iconSpacing: Dp = 8.dp,
    leadingIcon: (@Composable (() -> Unit))? = null,
    trailingIcon: (@Composable (() -> Unit))? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Animate bg/content colors on press
    val containerAnimated by animateColorAsState(
        targetValue = if (animatePress && isPressed) pressedContainer else container,
        animationSpec = tween(150),
        label = "btnContainer"
    )
    val contentAnimated by animateColorAsState(
        targetValue = if (animatePress && isPressed) pressedContent else content,
        animationSpec = tween(150),
        label = "btnContent"
    )

    // Animate border color/width on press
    val targetBorderColor = if (animatePress && isPressed) pressedBorderColor else borderColor
    val targetBorderWidth = if (animatePress && isPressed) pressedBorderWidth else borderWidth

    val borderColorAnimated by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(150),
        label = "btnBorderColor"
    )
    val borderWidthAnimated by animateDpAsState(
        targetValue = targetBorderWidth,
        animationSpec = tween(150),
        label = "btnBorderWidth"
    )

    // Build the stroke only when width > 0
    val borderStroke: BorderStroke? =
        if (borderWidthAnimated > 0.dp) BorderStroke(borderWidthAnimated, borderColorAnimated) else null

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = CircleShape,
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerAnimated,
            contentColor = contentAnimated,
            disabledContainerColor = container.copy(alpha = 0.4f),
            disabledContentColor = content.copy(alpha = 0.4f),
        ),
        border = borderStroke
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(iconSpacing))
            }
            Text(text, color = textColor, fontSize = fontSize)
            if (trailingIcon != null) {
                Spacer(Modifier.width(iconSpacing))
                trailingIcon()
            }
        }
    }
}
