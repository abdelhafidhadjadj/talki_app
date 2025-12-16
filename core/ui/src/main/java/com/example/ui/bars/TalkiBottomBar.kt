package com.example.ui.bars


import Screen
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import com.talki.core.ressources.R as Res

data class BottomItem(
    val screen: Screen,
    @DrawableRes val icon: Int,           // outline (non sélectionné)
    @DrawableRes val selectedIcon: Int,   // filled (sélectionné)
    val label: String
)

@Composable
fun TalkiBottomBar(
    currentDestination: NavDestination?,
    onNavigate: (Screen) -> Unit
) {
    val items = listOf(
        BottomItem(
            screen = Screen.Home,
            icon = Res.drawable.home_ic_outline,
            selectedIcon = Res.drawable.home_ic_filled,
            label = "Home"
        ),
        BottomItem(
            screen = Screen.Search,
            icon = Res.drawable.search_ic_outline,
            selectedIcon = Res.drawable.search_ic_filled,
            label = "Explorer"
        ),
        BottomItem(
            screen = Screen.ChatRoom,
            icon = Res.drawable.calendar_ic_outline,
            selectedIcon = Res.drawable.calendar_ic_filled,
            label = "Bookings"
        ),
        BottomItem(
            screen = Screen.Profile,
            icon = Res.drawable.save_ic_outline,
            selectedIcon = Res.drawable.save_ic_filled,
            label = "Saves"
        ),
        BottomItem(
            screen = Screen.Profile,
            icon = Res.drawable.profil_ic_outline,
            selectedIcon = Res.drawable.profil_ic_filled,
            label = "Profil"
        )
    )

    NavigationBar(
        tonalElevation = 0.dp // aspect plat comme sur ta capture
    ) {
        items.forEach { item ->
            val selected = currentDestination?.hierarchy?.any {
                it.route == item.screen.route ||
                        (it.route?.startsWith(item.screen.route) == true)
            } == true

            val painter = painterResource(
                if (selected) item.selectedIcon else item.icon
            )

            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.screen) },
                icon = { Icon(painter, contentDescription = item.label) },
                label = { LabelWithDot(text = item.label, selected = selected) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    // pas de pastille "pill" derrière l'icône
                    indicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                    selectedIconColor = MaterialTheme.colorScheme.onSurface,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun LabelWithDot(text: String, selected: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text)
        AnimatedVisibility(visible = selected) {
            androidx.compose.foundation.layout.Box(
                Modifier
                    .padding(top = 2.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface)
            )
        }
    }
}
