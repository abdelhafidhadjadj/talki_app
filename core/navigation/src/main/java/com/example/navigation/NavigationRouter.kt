import Screen
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination


interface NavigationRouter {
    fun toChatDetails(chatId: String)
    fun toTab(tab: Screen)
    fun to(screen: Screen)
    fun navigateUp()
    fun popToRoot()

}

class NavigationRouterImpl (
    private val navController: NavController,
    private val resolver: (( String ) -> String)? = null
): NavigationRouter {


    override fun toTab(tab: Screen) {
        val target = resolver?.invoke(tab.route) ?: tab.route
        navController.navigate(target) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    override fun toChatDetails(chatId: String) {
        val t = Screen.ChatDetails.createRoute(chatId)
        navController.navigate(resolver?.invoke(t) ?: t)
    }

    override fun to(screen: Screen) {
        val t = resolver?.invoke(screen.route) ?: screen.route
        navController.navigate(t) { launchSingleTop = true }
    }

    override fun navigateUp() { navController.navigateUp() }

    override fun popToRoot() {
        val start = navController.graph.findStartDestination().id
        navController.popBackStack(start, inclusive = false)
    }

}