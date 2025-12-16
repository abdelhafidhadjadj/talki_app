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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.presentation.forgotPassword.ForgotPasswordUiState
import com.example.auth.presentation.forgotPassword.ForgotPasswordViewModel
import com.example.ui.component.*
import com.talki.core.ressources.R as Res
import org.koin.androidx.compose.koinViewModel

@Composable
fun ForgotPasswordScreen(
    onOTP: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: ForgotPasswordViewModel = koinViewModel()
) {
    val isDark = isSystemInDarkTheme()
    val logoTint = if (isDark) Color.White else Color.Black
    val textColor = if (isDark) Color.Black else Color.White
    val containerColor = if (isDark) Color.White else Color.Black

    // Collect UI state
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    // Handle success navigation
    LaunchedEffect(uiState) {
        if (uiState is ForgotPasswordUiState.Success) {
            val email = (uiState as ForgotPasswordUiState.Success).email
            onOTP(email)
            viewModel.resetUiState()
        }
    }

    // Show error dialog
    if (uiState is ForgotPasswordUiState.Error) {
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Error") },
            text = { Text((uiState as ForgotPasswordUiState.Error).message) },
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
        // Main scrollable content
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
                    Text("Forgot Password", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Enter your registered email. We'll send you a 6-digit code to reset your password.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }

                CustomInput(
                    type = NInputType.Email,
                    value = formState.email,
                    onValueChange = { viewModel.onEmailChange(it) },
                    label = "Email",
                    placeholder = "example@gmail.com",
                    errorText = formState.emailError,
                    enabled = uiState !is ForgotPasswordUiState.Loading,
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

                // Loading indicator
                if (uiState is ForgotPasswordUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            CustomButton(
                text = if (uiState is ForgotPasswordUiState.Loading) "Sending..." else "Send Code",
                onClick = { viewModel.requestPasswordReset() },
                enabled = formState.isFormValid && uiState !is ForgotPasswordUiState.Loading,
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