
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.talki.core.ressources.R

val Syne = FontFamily(
    Font(R.font.syne_regular,  FontWeight.Normal),
    Font(R.font.syne_medium,   FontWeight.Medium),
    Font(R.font.syne_semibold, FontWeight.SemiBold),
    Font(R.font.syne_bold,     FontWeight.Bold),
)
val Outfit = FontFamily(
    Font(R.font.outfit_extralight,  FontWeight.ExtraLight),
    Font(R.font.outfit_light,  FontWeight.Light),
    Font(R.font.outfit_regular,  FontWeight.Normal),
    Font(R.font.outfit_medium,   FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold),
    Font(R.font.outfit_bold,     FontWeight.Bold),
    Font(R.font.outfit_extrabold,     FontWeight.ExtraBold),
    Font(R.font.outfit_black,     FontWeight.Black),
)
val Inter = FontFamily(
    Font(R.font.inter_18pt_light, FontWeight.Light),
    Font(R.font.inter_18pt_regular, FontWeight.Normal),
    Font(R.font.inter_18pt_medium, FontWeight.Medium),
    Font(R.font.inter_18pt_semibold, FontWeight.SemiBold),
    Font(R.font.inter_18pt_bold, FontWeight.Bold),
    Font(R.font.inter_24pt_light, FontWeight.Light),
    Font(R.font.inter_24pt_regular, FontWeight.Normal),
    Font(R.font.inter_24pt_medium, FontWeight.Medium),
    Font(R.font.inter_24pt_semibold, FontWeight.SemiBold),
    Font(R.font.inter_24pt_bold, FontWeight.Bold),
    Font(R.font.inter_28pt_light, FontWeight.Light),
    Font(R.font.inter_28pt_regular, FontWeight.Normal),
    Font(R.font.inter_28pt_medium, FontWeight.Medium),
    Font(R.font.inter_28pt_semibold, FontWeight.SemiBold),
    Font(R.font.inter_28pt_bold, FontWeight.Bold),
)



private val Base = Typography()

val TalkiTypography = Typography(
    // Displays
    displayLarge  = Base.displayLarge.copy(fontFamily = Outfit, fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = 0.sp),
    displayMedium = Base.displayMedium.copy(fontFamily = Outfit, fontSize = 45.sp, lineHeight = 52.sp, letterSpacing = 0.sp),
    displaySmall  = Base.displaySmall.copy(fontFamily = Outfit, fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = 0.sp),

    // Headlines
    headlineLarge = Base.headlineLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = 0.sp),
    headlineMedium= Base.headlineMedium.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = 0.sp),
    headlineSmall = Base.headlineSmall.copy(fontFamily = Outfit, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 0.sp),

    // Titles
    titleLarge    = Base.titleLarge.copy(fontFamily = Outfit, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 0.sp),
    titleMedium   = Base.titleMedium.copy(fontFamily = Outfit, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp),
    titleSmall    = Base.titleSmall.copy(fontFamily = Outfit, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),

    // Body
    bodyLarge = Base.bodyLarge.copy(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 16.sp,lineHeight = 24.sp, letterSpacing = 0.5.sp),
    bodyMedium    = Base.bodyMedium.copy(fontFamily = Inter, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp),
    bodySmall     = Base.bodySmall.copy(fontFamily = Inter, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),

    // Labels
    labelLarge    = Base.labelLarge.copy(fontFamily = Inter, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium   = Base.labelMedium.copy(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    labelSmall    = Base.labelSmall.copy(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
)
