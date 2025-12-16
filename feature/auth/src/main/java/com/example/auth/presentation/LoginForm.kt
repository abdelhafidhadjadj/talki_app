package com.example.auth.presentation


import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.auth.presentation.login.LoginFormState
import com.example.ui.component.CustomButton
import com.example.ui.component.CustomInput
import com.example.ui.component.NInputType

/**
 * LoginForm integrated with ViewModel
 * Handles email and password inputs with validation
 *
 * @param formState The current form state from ViewModel
 * @param isLoading Whether login is in progress
 * @param onEmailChange Callback when email changes
 * @param onPasswordChange Callback when password changes
 * @param onSubmit Callback when form is submitted
 * @param onForgotPassword Callback when forgot password is clicked
 */
@Composable
fun LoginForm(
    formState: LoginFormState,
    isLoading: Boolean,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onForgotPassword: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val textColor = if (isDark) Color.Black else Color.White
    val containerColor = if (isDark) Color.White else Color.Black

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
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

            // Password Input with Forgot Password
            Column {
                CustomInput(
                    type = NInputType.Password,
                    value = formState.password,
                    onValueChange = onPasswordChange,
                    label = "Password",
                    placeholder = "••••••••",
                    errorText = formState.passwordError,
                    enabled = !isLoading,
                    imeAction = ImeAction.Done
                )

                Box(Modifier.fillMaxWidth()) {
                    TextButton(
                        onClick = onForgotPassword,
                        enabled = !isLoading,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Text(
                            text = "Forgot password?",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isLoading)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            else
                                MaterialTheme.colorScheme.primary,
                            textDecoration = TextDecoration.Underline
                        )
                    }
                }
            }
        }

        // Submit Button
        CustomButton(
            text = if (isLoading) "Signing In..." else "Sign In",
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