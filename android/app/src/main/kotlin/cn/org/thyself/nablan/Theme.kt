package cn.org.thyself.nablan

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val PaperStage = Color(0xFFF2EFE6)
val PaperSheet = Color(0xFFEDEDED)
val PaperCard = Color(0xFFFFFFFF)
val PaperInk = Color(0xFF232323)
val PaperIntro = Color(0xFF101010)
val PaperMuted = Color(0xFF626262)
val PaperLine = Color(0xFFDEDEDE)
val PaperQuiet = Color(0xFFFAFAFA)

private val Sharp = RoundedCornerShape(0.dp)

private val PaperColors = lightColorScheme(
    primary = PaperIntro,
    onPrimary = Color.White,
    secondary = PaperInk,
    onSecondary = Color.White,
    background = PaperStage,
    onBackground = PaperInk,
    surface = PaperCard,
    onSurface = PaperInk,
    surfaceVariant = PaperQuiet,
    onSurfaceVariant = PaperMuted,
    outline = PaperLine,
)

private val PaperType = Typography(
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, color = PaperInk),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 15.sp, color = PaperInk),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 13.sp, color = PaperMuted),
    titleLarge = TextStyle(fontFamily = FontFamily.Serif, fontSize = 40.sp, fontWeight = FontWeight.Normal, color = PaperInk),
    titleMedium = TextStyle(fontFamily = FontFamily.Serif, fontSize = 26.sp, fontWeight = FontWeight.Normal, color = PaperInk),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = PaperInk),
)

@Composable
fun NablanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PaperColors,
        typography = PaperType,
        shapes = Shapes(extraSmall = Sharp, small = Sharp, medium = Sharp, large = Sharp, extraLarge = Sharp),
        content = content,
    )
}
