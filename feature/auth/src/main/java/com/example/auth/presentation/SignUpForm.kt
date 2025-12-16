package com.example.auth.presentation

import com.example.ui.component.CustomButton
import com.example.ui.component.CustomInput
import com.example.ui.component.NInputType

import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.auth.presentation.register.RegisterFormState

/**
 * SignUpForm integrated with ViewModel
 * Handles email, username, password, and confirm password inputs with validation
 *
 * @param formState The current form state from ViewModel
 * @param isLoading Whether registration is in progress
 * @param onEmailChange Callback when email changes
 * @param onUsernameChange Callback when username changes
 * @param onPasswordChange Callback when password changes
 * @param onConfirmPasswordChange Callback when confirm password changes
 * @param onSubmit Callback when form is submitted
 */
@Composable
fun SignUpForm(
    formState: RegisterFormState,
    isLoading: Boolean,
    onEmailChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val textColor = if (isDark) Color.Black else Color.White
    val containerColor = if (isDark) Color.White else Color.Black

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

            // Email Input
            CustomInput(
                type = NInputType.Email,
                value = formState.email,
                onValueChange = onEmailChange,
                label = "Email",
                placeholder = "example@gmail.com",
                errorText = formState.emailError,
                enabled = !isLoading,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedBorderWidth = 2.dp,
                unfocusedBorderWidth = 1.dp,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )

            // Username Input - FIXED: Use NInputType.Text() with no capitalization
            CustomInput(
                type = NInputType.Text(capitalization = KeyboardCapitalization.None),
                value = formState.username,
                onValueChange = onUsernameChange,
                label = "Username",
                placeholder = "johndoe",
                errorText = formState.usernameError,
                enabled = !isLoading,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedBorderWidth = 2.dp,
                unfocusedBorderWidth = 1.dp
            )

            // Password Input
            CustomInput(
                type = NInputType.Password,
                value = formState.password,
                onValueChange = onPasswordChange,
                label = "Password",
                placeholder = "••••••••",
                errorText = formState.passwordError,
                enabled = !isLoading
            )

            // Confirm Password Input
            CustomInput(
                type = NInputType.ConfirmPassword,
                value = formState.confirmPassword,
                onValueChange = onConfirmPasswordChange,
                label = "Confirm your password",
                placeholder = "••••••••",
                errorText = formState.confirmPasswordError,
                enabled = !isLoading,
                imeAction = ImeAction.Done
            )
        }

        // Submit Button
        CustomButton(
            text = if (isLoading) "Creating Account..." else "Sign Up",
            onClick = onSubmit,
            enabled = formState.isFormValid && !isLoading,
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth()
                .height(54.dp)
                .border(1.dp, Color.Gray.copy(alpha = 0.4f), shape = CircleShape),
            container = containerColor,
            content = Color.White,
            textColor = textColor
        )

        // Loading indicator
        if (isLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}