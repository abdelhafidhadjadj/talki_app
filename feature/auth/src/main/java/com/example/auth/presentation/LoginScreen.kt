package com.example.auth.presentation

import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.presentation.login.LoginUiState
import com.example.auth.presentation.login.LoginViewModel
import com.example.ui.component.CustomButton
import com.example.ui.component.OrDivider
import com.talki.core.ressources.R as Res
import org.koin.androidx.compose.koinViewModel

@Composable
fun LoginScreen(
    onSignUp: () -> Unit,
    onForgotPassword: () -> Unit,
    onHome: () -> Unit,
    viewModel: LoginViewModel = koinViewModel()
) {
    val isDark = isSystemInDarkTheme()
    val logoTint = if (isDark) Color.White else Color.Black

    // Collect UI state
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    // Handle success navigation
    LaunchedEffect(uiState) {
        if (uiState is LoginUiState.Success) {
            onHome()
            viewModel.resetUiState()
        }
    }

    // Show error dialog
    if (uiState is LoginUiState.Error) {
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Login Failed") },
            text = { Text((uiState as LoginUiState.Error).message) },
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
    val base = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)

    Box(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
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
                Text("Welcome back", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Log in to continue chatting securely",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }

            // Form - Now integrated with ViewModel
            Column(Modifier.padding(top = 24.dp)) {
                LoginForm(
                    formState = formState,
                    isLoading = uiState is LoginUiState.Loading,
                    onEmailChange = viewModel::onEmailChange,
                    onPasswordChange = viewModel::onPasswordChange,
                    onSubmit = viewModel::login,
                    onForgotPassword = onForgotPassword
                )
            }
        }

        // Bottom social area (hidden when IME visible)
        AnimatedVisibility(
            visible = !imeVisible,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(200, easing = LinearOutSlowInEasing)
            ) + fadeIn(tween(160)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(180, easing = FastOutLinearInEasing)
            ) + fadeOut(tween(100)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { bottomBarHeightPx = it.size.height }
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OrDivider(
                    text = "OR",
                    lineThickness = 1.dp,
                    lineColor = Color(0xFFBDBDBD),
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                val socialButtonsEnabled = uiState !is LoginUiState.Loading

                CustomButton(
                    text = "Continue with Google",
                    onClick = {},
                    enabled = socialButtonsEnabled,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(Res.drawable.google_ic),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                )

                CustomButton(
                    text = "Continue with Facebook",
                    onClick = {},
                    enabled = socialButtonsEnabled,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(Res.drawable.fb_ic),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                )

                CustomButton(
                    text = "Continue with Apple",
                    onClick = {},
                    enabled = socialButtonsEnabled,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(Res.drawable.apple_ic),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    container = Color.Black,
                    textColor = Color.White,
                    borderColor = Color.Gray.copy(alpha = 0.4f),
                    borderWidth = 1.dp,
                )

                val signInAnnotated = buildAnnotatedString {
                    withStyle(SpanStyle(color = base)) {
                        append("Don't have an account? ")
                    }
                    val linkStyle = SpanStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    withLink(
                        LinkAnnotation.Clickable(
                            tag = "signup",
                            styles = TextLinkStyles(style = linkStyle),
                            linkInteractionListener = { _ -> onSignUp() }
                        )
                    ) {
                        append("Sign up")
                    }
                }
                Text(
                    text = signInAnnotated,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}