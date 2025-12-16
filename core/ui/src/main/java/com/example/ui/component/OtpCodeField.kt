package com.example.ui.component

// core/ui/src/main/java/com/example/ui/component/OtpCodeField.kt

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

@Composable
fun OtpCodeField(
    code: String,
    onCodeChange: (String) -> Unit,
    length: Int = 6,
    boxSize: Dp = 56.dp,
    corner: Dp = 12.dp,
    gap: Dp = 12.dp,
    textStyle: TextStyle = MaterialTheme.typography.headlineSmall.copy(
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurface
    ),
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
    focusedBorderColor: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    onFilled: (String) -> Unit = {}
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    // sanitize: keep only digits and max length
    fun sanitize(input: String): String =
        input.filter { it.isDigit() }.take(length)

    val isFilled by remember(code, length) { derivedStateOf { code.length == length } }
    LaunchedEffect(isFilled) { if (isFilled) onFilled(code) }

    Box(
        modifier = Modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = code,
            onValueChange = { onCodeChange(sanitize(it)) },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword, // hides suggestions, numeric
                imeAction = ImeAction.Done
            ),
            singleLine = true,
            decorationBox = {
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    repeat(length) { index ->
                        val char = code.getOrNull(index)?.toString() ?: ""
                        val focused = code.length == index // next empty slot
                        val border = if (focused) focusedBorderColor else borderColor

                        Box(
                            modifier = Modifier
                                .size(boxSize)
                                .clip(RoundedCornerShape(corner))
                                .background(containerColor)
                                .border(1.dp, border, RoundedCornerShape(corner))
                                .clickable {
                                    focusRequester.requestFocus()
                                },
                            contentAlignment = Alignment.Center,


                        ) {
                            Text(
                                text = char,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 20.sp
                                )
                            )
                        }
                    }
                }
            },
            modifier = Modifier
                .focusRequester(focusRequester)
                .width((boxSize * length) + (gap * (length - 1)))
        )
    }
}
