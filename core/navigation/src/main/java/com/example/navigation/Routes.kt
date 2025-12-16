
import android.net.Uri


sealed class Screen( val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")

    object Auth : Screen("auth")
    object Login : Screen("login")
    object Otp : Screen("otp/{email}/{username}") {
        const val ARG_EMAIL = "email"
        const val ARG_USERNAME = "username"

        // For forgot password (only email)
        fun createRoute(email: String): String {
            val encodedEmail = Uri.encode(email)
            return "otp/$encodedEmail/null"
        }

        // For registration (email + username)
        fun createRoute(email: String, username: String): String {
            val encodedEmail = Uri.encode(email)
            val encodedUsername = Uri.encode(username)
            return "otp/$encodedEmail/$encodedUsername"
        }
    }



    object ForgotPassword : Screen("forgot-password")
    object Signup : Screen("signup")
    object Logout : Screen("logout")

    // Verify Reset OTP (password reset flow)
    object VerifyResetOtp : Screen("verify_reset_otp/{email}") {
        const val ARG_EMAIL = "email"

        fun createRoute(email: String): String {
            val encodedEmail = Uri.encode(email)
            return "verify_reset_otp/$encodedEmail"
        }
    }

    // Reset Password (after OTP verification)
    object ResetPassword : Screen("reset_password/{email}/{otp}") {
        const val ARG_EMAIL = "email"
        const val ARG_OTP = "otp"

        fun createRoute(email: String, otp: String): String {
            val encodedEmail = Uri.encode(email)
            val encodedOtp = Uri.encode(otp)
            return "reset_password/$encodedEmail/$encodedOtp"
        }
    }


    object Home : Screen("home")
    object Search : Screen("search")
    object Notifications : Screen("notifications")

    object ChatRoom : Screen("chat_room/{roomId}/{roomName}") {
        const val ARG_ROOM_ID = "roomId"
        const val ARG_ROOM_NAME = "roomName"

        fun createRoute(roomId: String, roomName: String): String {
            return "chat_room/$roomId/${Uri.encode(roomName)}"
        }
    }


    object Settings : Screen("settings")
    object Profile : Screen("settings/profile")


    object ChatDetails : Screen("chat/{chatId}") {
        fun createRoute(chatId: String) = "chats/$chatId"
    }

}