package runee.fun.petapikir.ui.theme

import androidx.compose.ui.graphics.Color

// Palet standar (plan/stddev/03-ui.md §2): warna Google.
// Layar tidak menulis warna langsung; pakai MaterialTheme.colorScheme.

// Warna dasar
val GoogleBlue = Color(0xFF4285F4)
val GoogleBlueDark = Color(0xFF8AB4F8)
val GoogleRed = Color(0xFFEA4335)
val GoogleRedDark = Color(0xFFF28B82)
val GoogleYellow = Color(0xFFFBBC05)
val GoogleGreen = Color(0xFF34A853)
val GoogleGreenDark = Color(0xFF81C995)

// Status
val WaitingLight = GoogleYellow
val WaitingDark = GoogleYellow
val SuccessLight = GoogleGreen
val SuccessDark = GoogleGreenDark

// Latar, permukaan, dan teks: terang
val LightBackground = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F3F4)
val LightOutline = Color(0xFFDADCE0)
val LightOnBackground = Color(0xFF202124)
val LightOnSurface = Color(0xFF202124)
val LightOnSurfaceVariant = Color(0xFF5F6368)

// Latar, permukaan, dan teks: gelap
val DarkBackground = Color(0xFF202124)
val DarkSurface = Color(0xFF292A2D)
val DarkSurfaceVariant = Color(0xFF3C4043)
val DarkOutline = Color(0xFF5F6368)
val DarkOnBackground = Color(0xFFE8EAED)
val DarkOnSurface = Color(0xFFE8EAED)
val DarkOnSurfaceVariant = Color(0xFF9AA0A6)

// Turunan untuk wadah (tint dari primary, error, dan success)
val LightPrimaryContainer = Color(0xFFE8F0FE)
val LightOnPrimaryContainer = Color(0xFF174EA6)
val LightErrorContainer = Color(0xFFFCE8E6)
val LightOnErrorContainer = Color(0xFFB3261E)
val LightSuccessContainer = Color(0xFFE6F4EA)
val LightOnSuccessContainer = Color(0xFF0D652D)

val DarkPrimaryContainer = Color(0xFF174EA6)
val DarkOnPrimaryContainer = Color(0xFFD2E3FC)
val DarkErrorContainer = Color(0xFF8C1D18)
val DarkOnErrorContainer = Color(0xFFF9DEDC)
val DarkSuccessContainer = Color(0xFF0D3B1E)
val DarkOnSuccessContainer = Color(0xFFCEEAD6)
