package com.example.talki

import android.animation.ObjectAnimator
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.talki.MainScreen
import com.talki.core.ressources.theme.TalkiTheme



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Phase 1: OS splash
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        val isDark =
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                    Configuration.UI_MODE_NIGHT_YES
        enableEdgeToEdge(
            statusBarStyle = if (isDark)
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)   // light icons
            else
                SystemBarStyle.light(                                     // dark icons
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                ),
            navigationBarStyle = if (isDark)
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else
                SystemBarStyle.light(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                )
        )
        var keep = true
        splash.setKeepOnScreenCondition { keep }
        window.decorView.postDelayed({ keep = false }, 350)

        splash.setOnExitAnimationListener { provider ->
            ObjectAnimator.ofFloat(provider.view, "alpha", 1f, 0f).apply {
                duration = 180
                start()
                doOnEnd { provider.remove() }
            }
        }

        setContent {
            TalkiTheme {
                val darkIcons = !androidx.compose.foundation.isSystemInDarkTheme()
                MainScreen()
            }
        }
    }
}
