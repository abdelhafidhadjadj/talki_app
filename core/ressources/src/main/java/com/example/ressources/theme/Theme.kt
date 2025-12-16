package com.talki.core.ressources.theme

import TalkiTypography
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.talki.core.resources.theme.*

private val LightColors: ColorScheme = lightColorScheme(
    primary = Black,
    onPrimary = White,
    secondary = Teal400,
    onSecondary = Black,
    error = Red400,
    background = GhostWhite,
    onBackground = Gray900,
    surface = White,
    onSurface = Gray900
)

private val DarkColors: ColorScheme = darkColorScheme(
    primary = White,
    onPrimary = Black,
    secondary = Teal400,
    onSecondary = Black,
    error = Red400,
    background = Color.Black,
    onBackground = White,
    surface = Black,
    onSurface = White
)

@Composable
fun TalkiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors =
        if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        } else {
            if (darkTheme) DarkColors else LightColors
        }

    MaterialTheme(
        colorScheme = colors,
        typography  = TalkiTypography,
        content = content
    )
}
