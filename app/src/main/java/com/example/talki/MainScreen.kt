package com.example.talki

import NavigationRouterImpl
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.bars.TalkiBottomBar


@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val router = remember(navController) { NavigationRouterImpl(navController) }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (shouldShowBottomBar(currentDestination)) {
                TalkiBottomBar(
                    currentDestination = currentDestination,
                    onNavigate = { tab -> router.toTab(tab) }
                )
            }
        }
    ) { padding ->
        NavigationHost(
            navController = navController,
            router = router,
            modifier = Modifier.padding(padding)
        )
    }
}

private fun shouldShowBottomBar(dest: NavDestination?): Boolean {
    val tabRoots = listOf(
        Screen.Home.route,
        Screen.Search.route,
        Screen.Profile.route
    )
    return dest?.hierarchy?.any { it.route in tabRoots } == true
}
