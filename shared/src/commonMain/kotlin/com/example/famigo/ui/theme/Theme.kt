package com.example.famigo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import famigo.shared.generated.resources.Res
import famigo.shared.generated.resources.nunito_400
import famigo.shared.generated.resources.nunito_500
import famigo.shared.generated.resources.nunito_600
import famigo.shared.generated.resources.nunito_700
import famigo.shared.generated.resources.nunito_800
import famigo.shared.generated.resources.nunito_900
import org.jetbrains.compose.resources.Font

/** Colour tokens taken from the Famigo Figma file. */
object FamigoColors {
    val Background = Color(0xFFFFFCF6)
    val Ink = Color(0xFF263F35)
    val Muted = Color(0xFF63736B)
    val Green = Color(0xFF36735A)
    val GreenLight = Color(0xFFE0F0DC)
    val Border = Color(0xFFDCE5DB)
    val Peach = Color(0xFFFBE3D3)
    val Yellow = Color(0xFFFFF0B9)
    val Lavender = Color(0xFFEAE3F6)
    val Sky = Color(0xFFE1EDF8)
    val Floor = Color(0xFFD0DFC7)
    val Table = Color(0xFFE2AE7A)
    val TableLeg = Color(0xFFBA8864)
    val Skin = Color(0xFFE9AD83)
    val Coral = Color(0xFFE7836E)
    val White = Color.White
}

@Composable
fun nunito(): FontFamily = FontFamily(
    Font(Res.font.nunito_400, FontWeight.Normal),
    Font(Res.font.nunito_500, FontWeight.Medium),
    Font(Res.font.nunito_600, FontWeight.SemiBold),
    Font(Res.font.nunito_700, FontWeight.Bold),
    Font(Res.font.nunito_800, FontWeight.ExtraBold),
    Font(Res.font.nunito_900, FontWeight.Black),
)

/** Text styles used across the Figma screens. */
object FamigoType {
    lateinit var family: FontFamily

    val Title get() = TextStyle(fontFamily = family, fontWeight = FontWeight.Black, fontSize = 30.sp, lineHeight = 1.12.em, letterSpacing = (-0.6).sp, color = FamigoColors.Ink)
    val Headline get() = TextStyle(fontFamily = family, fontWeight = FontWeight.Black, fontSize = 22.sp, lineHeight = 1.2.em, color = FamigoColors.Ink)
    val Lead get() = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 1.4.em, color = FamigoColors.Muted)
    val Body get() = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 1.4.em, color = FamigoColors.Ink)
    val CardTitle get() = TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, lineHeight = 1.4.em, color = FamigoColors.Ink)
    val Small get() = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 1.4.em, color = FamigoColors.Ink)
    val SmallMuted get() = Small.copy(color = FamigoColors.Muted)
    val Overline get() = TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, lineHeight = 1.4.em, color = FamigoColors.Ink)
    val Button get() = TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = FamigoColors.Green)
    val Link get() = TextStyle(fontFamily = family, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = FamigoColors.Green)
    val Caption get() = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 12.sp, color = FamigoColors.Muted)
    val Nav get() = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = FamigoColors.Muted)
}

@Composable
fun FamigoTheme(content: @Composable () -> Unit) {
    FamigoType.family = nunito()
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = FamigoColors.Green,
            onPrimary = FamigoColors.White,
            background = FamigoColors.Background,
            surface = FamigoColors.White,
            onSurface = FamigoColors.Ink,
        ),
        content = content,
    )
}
