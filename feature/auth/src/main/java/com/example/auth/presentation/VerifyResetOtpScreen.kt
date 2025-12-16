package com.example.auth.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.presentation.verifyResetOtp.VerifyResetOtpUiState
import com.example.auth.presentation.verifyResetOtp.VerifyResetOtpViewModel
import com.example.ui.component.CustomButton
import com.example.ui.component.OtpCodeField
import kotlinx.coroutines.delay
import com.talki.core.ressources.R as Res
import org.koin.androidx.compose.koinViewModel

@Composable
fun VerifyResetOtpScreen(
    email: String,
    onBack: () -> Unit = {},
    onVerified: (String, String) -> Unit = { _, _ -> }, // Pass email and OTP to reset screen
    viewModel: VerifyResetOtpViewModel = koinViewModel()
) {
    val isDark = isSystemInDarkTheme()
    val logoTint = if (isDark) Color.White else Color.Black
    val textOnDark = if (isDark) Color.Black else Color.White
    val containerOnDark = if (isDark) Color.White else Color.Black

    // Collect UI state
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    // Set email when screen opens
    LaunchedEffect(email) {
        viewModel.setEmail(email)
    }

    // Handle success navigation
    LaunchedEffect(uiState) {
        if (uiState is VerifyResetOtpUiState.Success) {
            val successState = uiState as VerifyResetOtpUiState.Success
            onVerified(successState.email, successState.otp)
            viewModel.resetUiState()
        }
    }

    // Show error dialog
    if (uiState is VerifyResetOtpUiState.Error) {
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Verification Failed") },
            text = { Text((uiState as VerifyResetOtpUiState.Error).message) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearError() }) {
                    Text("OK")
                }
            }
        )
    }

    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0

    var secondsLeft by remember { mutableIntStateOf(60) }
    val canResend by remember { derivedStateOf { secondsLeft == 0 } }

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            while (secondsLeft > 0) {
                delay(1_000)
                secondsLeft--
            }
        }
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
                .padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(Res.drawable.back),
                            contentDescription = "Back"
                        )
                    }
                    Image(
                        painter = painterResource(Res.drawable.ic_talki),
                        contentDescription = "App logo",
                        modifier = Modifier.size(width = 140.dp, height = 44.dp),
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(logoTint)
                    )
                    Spacer(Modifier.width(24.dp))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Verify Reset Code", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(6.dp))
                    val subtitle = buildAnnotatedString {
                        append("We sent a 6-digit code to ")
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface)) {
                            append(email)
                        }
                    }
                    Text(
                        subtitle,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))

                    OtpCodeField(
                        code = formState.code,
                        onCodeChange = { viewModel.onCodeChange(it) },
                        length = 6,
                        onFilled = { filled ->
                            // Auto-verify when 6 digits entered
                            viewModel.verifyOtp()
                        }
                    )

                    // Show error under OTP field
                    if (formState.codeError != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = formState.codeError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    // Loading indicator
                    if (uiState is VerifyResetOtpUiState.Loading) {
                        Spacer(Modifier.height(16.dp))
                        CircularProgressIndicator()
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                CustomButton(
                    text = when (uiState) {
                        is VerifyResetOtpUiState.Resending -> "Sending..."
                        is VerifyResetOtpUiState.ResendSuccess -> "Code Sent!"
                        else -> "Resend"
                    },
                    onClick = {
                        if (canResend && uiState !is VerifyResetOtpUiState.Resending) {
                            secondsLeft = 60
                            viewModel.resendOtp()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    container = if (canResend && uiState !is VerifyResetOtpUiState.Resending)
                        containerOnDark
                    else
                        containerOnDark.copy(alpha = 0.5f),
                    content = Color.White,
                    textColor = textOnDark,
                    enabled = canResend && uiState !is VerifyResetOtpUiState.Resending
                )

                val mm = secondsLeft / 60
                val ss = secondsLeft % 60
                val timer = String.format("%d:%02d", mm, ss)

                Text(
                    text = if (canResend) "You can request a new code." else "Resend code in $timer",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}