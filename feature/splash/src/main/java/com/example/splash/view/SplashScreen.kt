package com.example.splash.view

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.splash.viewmodel.SplashState
import com.example.splash.viewmodel.SplashViewModel

import kotlinx.coroutines.delay
import com.talki.core.ressources.R as Res
import org.koin.androidx.compose.koinViewModel

@Composable
fun SplashScreen(
    onAuthenticated: () -> Unit,
    onUnauthenticated: () -> Unit,
    viewModel: SplashViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var showLogo by remember { mutableStateOf(false) }
    var showTitle by remember { mutableStateOf(false) }

    // Handle navigation based on auth state
    LaunchedEffect(state) {
        when (state) {
            is SplashState.Authenticated -> {
                delay(500) // Small delay to show animation
                onAuthenticated()
            }
            is SplashState.Unauthenticated -> {
                delay(500) // Small delay to show animation
                onUnauthenticated()
            }
            is SplashState.Loading -> {
                // Stay on splash screen while checking
            }
        }
    }

    // Animation triggers
    LaunchedEffect(Unit) {
        delay(100)
        showLogo = true
        delay(250)
        showTitle = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedVisibility(
            visible = showLogo,
            enter = fadeIn(tween(1000)) + slideInVertically(tween(1000)) { it / 3 },
            exit = fadeOut()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AnimatedVisibility(
                    visible = showTitle,
                    enter = slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = tween(1000)
                    )
                ) {
                    Image(
                        painter = painterResource(id = Res.drawable.talki_ic),
                        contentDescription = "Talki mark",
                        modifier = Modifier.size(72.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                AnimatedVisibility(
                    visible = showTitle,
                    enter = fadeIn(tween(1600))
                ) {
                    Text(
                        text = "Talki",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}