package com.example.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.talki.core.ressources.R as Res

sealed class NInputType {
    data object Email : NInputType()
    data object Password : NInputType()
    data object ConfirmPassword : NInputType()
    data object Phone : NInputType()
    data class Text(
        val capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences
    ) : NInputType()
}

private data class InputConfig(
    val keyboard: KeyboardOptions,
    val transform: VisualTransformation,
    val leading: (@Composable () -> Unit)? = null
)

@Composable
fun CustomInput(
    type: NInputType,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    shapeCorner: Dp = 14.dp,
    imeAction: ImeAction = ImeAction.Next,
    clearable: Boolean = true,
    keyboardActions: KeyboardActions = KeyboardActions.Default,

    // ---- NEW: Border + colors controls
    focusedBorderColor: Color = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
    errorBorderColor: Color = MaterialTheme.colorScheme.error,
    focusedBorderWidth: Dp = 1.5.dp,
    unfocusedBorderWidth: Dp = 1.dp,

    // Label colors
    focusedLabelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    unfocusedLabelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),

    // Placeholder colors
    focusedPlaceholderColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
    unfocusedPlaceholderColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),

    // Optional icon overrides
    leadingIcon: (@Composable (() -> Unit))? = null,
    trailingIcon: (@Composable (() -> Unit))? = null
) {
    var passwordVisible by rememberSaveable(type) { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }

    val cfg = remember(type, passwordVisible, imeAction) {
        when (type) {
            is NInputType.Email -> InputConfig(
                keyboard = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    keyboardType = KeyboardType.Email,
                    imeAction = imeAction
                ),
                transform = VisualTransformation.None,
                leading = { Icon(painterResource(Res.drawable.mail2_ic), contentDescription = null) }
            )

            is NInputType.Password, is NInputType.ConfirmPassword -> InputConfig(
                keyboard = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    keyboardType = KeyboardType.Password,
                    imeAction = imeAction
                ),
                transform = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                leading = { Icon(Icons.Outlined.Lock, contentDescription = null) }
            )

            is NInputType.Phone -> InputConfig(
                keyboard = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    keyboardType = KeyboardType.Phone,
                    imeAction = imeAction
                ),
                transform = VisualTransformation.None,
                leading = { Icon(Icons.Outlined.Phone, contentDescription = null) }
            )

            is NInputType.Text -> InputConfig(
                keyboard = KeyboardOptions(
                    capitalization = type.capitalization,
                    keyboardType = KeyboardType.Text,
                    imeAction = imeAction
                ),
                transform = VisualTransformation.None,
                leading = null
            )
        }
    }

    val isError = !errorText.isNullOrBlank()
    val shape = RoundedCornerShape(shapeCorner)
    val showPasswordToggle = type is NInputType.Password || type is NInputType.ConfirmPassword

    // Border color/width depending on state
    val borderColor =
        when {
            isError -> errorBorderColor
            isFocused -> focusedBorderColor
            else -> unfocusedBorderColor
        }
    val borderWidth = if (isFocused) focusedBorderWidth else unfocusedBorderWidth

    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused }
            .border(borderWidth, borderColor, shape),
        enabled = enabled,
        readOnly = readOnly,
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it) } },

        leadingIcon = leadingIcon ?: cfg.leading,
        trailingIcon = trailingIcon ?: run {
            if (showPasswordToggle) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        if (passwordVisible)
                            Icon(painterResource(Res.drawable.hide_ic), contentDescription = "Hide password")
                        else
                            Icon(painterResource(Res.drawable.visibility), contentDescription = "Show password")
                    }
                }
            } else if (clearable && value.isNotEmpty()) {
                {
                    IconButton(onClick = { onValueChange("") }) {
                        Icon(Icons.Rounded.Clear, contentDescription = "Clear")
                    }
                }
            } else null
        },

        singleLine = true,
        shape = shape,
        visualTransformation = cfg.transform,
        keyboardActions = keyboardActions,
        keyboardOptions = cfg.keyboard,
        isError = isError,
        colors = TextFieldDefaults.colors(
            // container
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface,
            errorContainerColor = MaterialTheme.colorScheme.surface,

            // label
            focusedLabelColor = focusedLabelColor,
            unfocusedLabelColor = unfocusedLabelColor,
            errorLabelColor = MaterialTheme.colorScheme.error,

            // placeholder
            focusedPlaceholderColor = focusedPlaceholderColor,
            unfocusedPlaceholderColor = unfocusedPlaceholderColor,

            // underline indicator (we keep it hidden: using our border)
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent,

            // icons (optional tweak)
            focusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )

    AnimatedVisibility(visible = !errorText.isNullOrBlank() || !helperText.isNullOrBlank()) {
        Text(
            text = (errorText ?: helperText).orEmpty(),
            color = if (isError) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
