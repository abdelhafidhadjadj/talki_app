package com.example.auth.presentation


import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.presentation.resetPassword.ResetPasswordUiState
import com.example.auth.presentation.resetPassword.ResetPasswordViewModel
import com.example.ui.component.*
import com.talki.core.ressources.R as Res
import org.koin.androidx.compose.koinViewModel

@Composable
fun ResetPasswordScreen(
    email: String,
    otp: String,
    onSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: ResetPasswordViewModel = koinViewModel()
) {
    val isDark = isSystemInDarkTheme()
    val logoTint = if (isDark) Color.White else Color.Black
    val textColor = if (isDark) Color.Black else Color.White
    val containerColor = if (isDark) Color.White else Color.Black

    // Collect UI state
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    // Set credentials when screen opens
    LaunchedEffect(email, otp) {
        viewModel.setCredentials(email, otp)
    }

    // Handle success navigation
    LaunchedEffect(uiState) {
        if (uiState is ResetPasswordUiState.Success) {
            onSuccess()
            viewModel.resetUiState()
        }
    }

    // Show error dialog
    if (uiState is ResetPasswordUiState.Error) {
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Reset Failed") },
            text = { Text((uiState as ResetPasswordUiState.Error).message) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearError() }) {
                    Text("OK")
                }
            }
        )
    }

    // Keyboard visibility
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0

    // Measure bottom area height
    var bottomBarHeightPx by remember { mutableIntStateOf(0) }
    val bottomPad = with(LocalDensity.current) {
        if (!imeVisible) bottomBarHeightPx.toDp() else 0.dp
    }

    Box(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Horizontal)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 24.dp)
                .padding(bottom = bottomPad),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = painterResource(Res.drawable.ic_talki),
                    contentDescription = "App logo",
                    modifier = Modifier.size(width = 140.dp, height = 44.dp),
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(logoTint)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Reset Password", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Enter your new password",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // New Password Input
                    CustomInput(
                        type = NInputType.Password,
                        value = formState.newPassword,
                        onValueChange = { viewModel.onNewPasswordChange(it) },
                        label = "New Password",
                        placeholder = "••••••••",
                        errorText = formState.newPasswordError,
                        enabled = uiState !is ResetPasswordUiState.Loading,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        errorBorderColor = MaterialTheme.colorScheme.error,
                        focusedBorderWidth = 2.dp,
                        unfocusedBorderWidth = 1.dp
                    )

                    // Confirm Password Input
                    CustomInput(
                        type = NInputType.ConfirmPassword,
                        value = formState.confirmPassword,
                        onValueChange = { viewModel.onConfirmPasswordChange(it) },
                        label = "Confirm Password",
                        placeholder = "••••••••",
                        errorText = formState.confirmPasswordError,
                        enabled = uiState !is ResetPasswordUiState.Loading,
                        imeAction = ImeAction.Done
                    )
                }

                // Loading indicator
                if (uiState is ResetPasswordUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            CustomButton(
                text = if (uiState is ResetPasswordUiState.Loading) "Resetting..." else "Reset Password",
                onClick = { viewModel.resetPassword() },
                enabled = formState.isFormValid && uiState !is ResetPasswordUiState.Loading,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .fillMaxWidth()
                    .height(54.dp)
                    .border(1.dp, Color.Gray.copy(alpha = 0.4f), shape = CircleShape),
                container = containerColor,
                content = Color.White,
                textColor = textColor
            )
        }
    }
}