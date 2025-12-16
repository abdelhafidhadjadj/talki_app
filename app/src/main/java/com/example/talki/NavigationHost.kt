package com.example.talki

import NavigationRouter
import Screen
import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideOut
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.auth.presentation.VerifyResetOtpScreen
import com.example.auth.presentation.AuthScreen
import com.example.auth.presentation.LoginScreen
import com.example.auth.presentation.ForgotPasswordScreen
import com.example.auth.presentation.ResetPasswordScreen
import com.example.auth.presentation.OTPScreen
import com.example.auth.presentation.RegisterScreen
import com.example.chat.presentation.ChatScreen
import com.example.chat.presentation.chatroom.ChatRoomScreen
import com.example.chat.presentation.rooms.RoomListScreen
import com.example.notifications.view.NotificationScreen
import com.example.settings.view.SettingsScreen
import com.example.splash.view.SplashScreen


@Composable
fun NavigationHost(
    navController: NavHostController,
    router: NavigationRouter,
    modifier: Modifier = Modifier
) {
    val tabOrder = listOf(
        Screen.Home.route,
        Screen.Search.route,
        Screen.ChatRoom.route,
        Screen.Profile.route
    )
    val tabSet = tabOrder.toSet()

    fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean {
        val from = initialState.destination.route
        val to = targetState.destination.route
        return from in tabSet && to in tabSet
    }

    fun dir(from: String?, to: String?): Int {
        val fi = tabOrder.indexOf(from)
        val ti = tabOrder.indexOf(to)
        if (fi == -1 || ti == -1) return +1
        return if (ti > fi) +1 else -1
    }

    // Specs: IntOffset for slide, Float for fade
    val slideSpec: FiniteAnimationSpec<IntOffset> =
        tween(durationMillis = 220, easing = FastOutSlowInEasing)
    val fadeSpec = tween<Float>(durationMillis = 120)

    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition? = {
        val from = initialState.destination.route
        val to = targetState.destination.route
        val d = dir(from, to)

        if (isTabSwitch()) {
            slideIn(
                animationSpec = slideSpec,
                initialOffset = { size -> IntOffset(if (d > 0) size.width else -size.width, 0) }
            ) + fadeIn(animationSpec = fadeSpec)
        } else {
            slideIn(
                animationSpec = slideSpec,
                initialOffset = { size -> IntOffset(size.width, 0) }
            ) + fadeIn(animationSpec = fadeSpec)
        }
    }

    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition? = {
        val from = initialState.destination.route
        val to = targetState.destination.route
        val d = dir(from, to)

        if (isTabSwitch()) {
            slideOut(
                animationSpec = slideSpec,
                targetOffset = { size -> IntOffset(if (d > 0) -size.width else size.width, 0) }
            ) + fadeOut(animationSpec = fadeSpec)
        } else {
            slideOut(
                animationSpec = slideSpec,
                targetOffset = { size -> IntOffset(-size.width, 0) }
            ) + fadeOut(animationSpec = fadeSpec)
        }
    }

    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition? = {
        slideIn(
            animationSpec = slideSpec,
            initialOffset = { size -> IntOffset(-size.width, 0) }
        ) + fadeIn(animationSpec = fadeSpec)
    }

    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition? = {
        slideOut(
            animationSpec = slideSpec,
            targetOffset = { size -> IntOffset(size.width, 0) }
        ) + fadeOut(animationSpec = fadeSpec)
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        // Splash Screen
        composable(
            route = Screen.Splash.route,
            enterTransition = { fadeIn(tween(90)) },
            exitTransition = { fadeOut(tween(90)) }
        ) {
            SplashScreen(
                onAuthenticated = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onUnauthenticated = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Auth Screen
        composable(
            Screen.Auth.route,
            enterTransition = enter,
            exitTransition = exit,
            popEnterTransition = popEnter,
            popExitTransition = popExit
        ) {
            AuthScreen(
                onSignIn = { router.to(Screen.Login) },
                onSignUp = { router.to(Screen.Signup) }
            )
        }

        // Registration Screen
        composable(
            Screen.Signup.route,
            enterTransition = enter,
            exitTransition = exit,
            popEnterTransition = popEnter,
            popExitTransition = popExit
        ) {
            RegisterScreen(
                onSignIn = { router.to(Screen.Login) },
                onOTP = { email, username ->
                    navController.navigate(Screen.Otp.createRoute(email, username))
                }
            )
        }

        // Login Screen
        composable(
            Screen.Login.route,
            enterTransition = enter,
            exitTransition = exit,
            popEnterTransition = popEnter,
            popExitTransition = popExit
        ) {
            LoginScreen(
                onForgotPassword = { router.to(Screen.ForgotPassword) },
                onHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onSignUp = { router.to(Screen.Signup) }
            )
        }

        // Forgot Password Screen
        composable(
            Screen.ForgotPassword.route,
            enterTransition = enter,
            exitTransition = exit,
            popEnterTransition = popEnter,
            popExitTransition = popExit
        ) {
            ForgotPasswordScreen(
                onOTP = { email ->
                    navController.navigate(Screen.VerifyResetOtp.createRoute(email))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Verify Reset OTP Screen
        composable(
            route = Screen.VerifyResetOtp.route,
            arguments = listOf(
                navArgument(Screen.VerifyResetOtp.ARG_EMAIL) { type = NavType.StringType }
            ),
            enterTransition = enter,
            exitTransition = exit,
            popEnterTransition = popEnter,
            popExitTransition = popExit
        ) { backStackEntry ->
            val emailArg = backStackEntry.arguments?.getString(Screen.VerifyResetOtp.ARG_EMAIL).orEmpty()
            val email = Uri.decode(emailArg)

            VerifyResetOtpScreen(
                email = email,
                onBack = { navController.popBackStack() },
                onVerified = { verifiedEmail, otp ->
                    // Navigate to ResetPassword with email and OTP
                    navController.navigate(Screen.ResetPassword.createRoute(verifiedEmail, otp))
                }
            )
        }

        // Reset Password Screen
        composable(
            route = Screen.ResetPassword.route,
            arguments = listOf(
                navArgument(Screen.ResetPassword.ARG_EMAIL) { type = NavType.StringType },
                navArgument(Screen.ResetPassword.ARG_OTP) { type = NavType.StringType }
            ),
            enterTransition = enter,
            exitTransition = exit,
            popEnterTransition = popEnter,
            popExitTransition = popExit
        ) { backStackEntry ->
            val emailArg = backStackEntry.arguments?.getString(Screen.ResetPassword.ARG_EMAIL).orEmpty()
            val otpArg = backStackEntry.arguments?.getString(Screen.ResetPassword.ARG_OTP).orEmpty()

            val email = Uri.decode(emailArg)
            val otp = Uri.decode(otpArg)

            ResetPasswordScreen(
                email = email,
                otp = otp,
                onSuccess = {
                    // Password reset successful - auto-logged in, go to Home
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Otp.route,
            arguments = listOf(
                navArgument(Screen.Otp.ARG_EMAIL) { type = NavType.StringType },
                navArgument(Screen.Otp.ARG_USERNAME) {
                    type = NavType.StringType
                    nullable = true
                }
            ),
            enterTransition = enter,
            exitTransition = exit,
            popEnterTransition = popEnter,
            popExitTransition = popExit
        ) { backStackEntry ->
            val emailArg = backStackEntry.arguments?.getString(Screen.Otp.ARG_EMAIL).orEmpty()
            val email = Uri.decode(emailArg)

            val usernameArg = backStackEntry.arguments?.getString(Screen.Otp.ARG_USERNAME)
            val username = usernameArg?.let {
                if (it == "null") null else Uri.decode(it)
            }

            OTPScreen(
                email = email,
                username = username,
                onBack = { navController.popBackStack() },
                onVerified = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            Screen.Home.route,
            enterTransition = enter,
            exitTransition = exit,
            popEnterTransition = popEnter,
            popExitTransition = popExit
        ) {
            RoomListScreen(
                onRoomClick = { roomId, roomName ->
                    // We need to get the room name, for now use a placeholder
                    navController.navigate(Screen.ChatRoom.createRoute(roomId, "Chat Room"))
                }
            )
        }

        composable(
            route = Screen.ChatRoom.route,
            arguments = listOf(
                navArgument(Screen.ChatRoom.ARG_ROOM_ID) { type = NavType.StringType },
                navArgument(Screen.ChatRoom.ARG_ROOM_NAME) { type = NavType.StringType }
            ),
            enterTransition = enter,
            exitTransition = exit,
            popEnterTransition = popEnter,
            popExitTransition = popExit
        ) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString(Screen.ChatRoom.ARG_ROOM_ID).orEmpty()
            val roomNameEncoded = backStackEntry.arguments?.getString(Screen.ChatRoom.ARG_ROOM_NAME).orEmpty()
            val roomName = Uri.decode(roomNameEncoded)

            ChatRoomScreen(
                roomId = roomId,
                roomName = roomName,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Screen.Notifications.route,
            enterTransition = enter,
            exitTransition = exit,
            popEnterTransition = popEnter,
            popExitTransition = popExit
        ) {
            NotificationScreen()
        }



        composable(
            Screen.Settings.route,
            enterTransition = enter,
            exitTransition = exit,
            popEnterTransition = popEnter,
            popExitTransition = popExit
        ) {
            SettingsScreen()
        }
    }
}
