package com.littlewords.aac.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.littlewords.aac.R
import com.littlewords.aac.data.CATEGORY_ALL
import com.littlewords.aac.data.CATEGORY_CORE
import com.littlewords.aac.data.CATEGORY_FEELINGS
import com.littlewords.aac.data.CATEGORY_FOOD
import com.littlewords.aac.data.CATEGORY_MINE
import com.littlewords.aac.data.CATEGORY_NEEDS
import com.littlewords.aac.data.CATEGORY_PEOPLE
import com.littlewords.aac.data.CATEGORY_PHRASES
import com.littlewords.aac.data.CATEGORY_PLAY
import com.littlewords.aac.data.CATEGORY_ROUTINES

val Oat = Color(0xFFF6F1E7)
val Ivory = Color(0xFFFFFCF6)
val Sage = Color(0xFF2E665C)
val SageSoft = Color(0xFFDCEAE4)
val Terracotta = Color(0xFFB84A2E)
val TerracottaSoft = Color(0xFFF6DED4)
val Honey = Color(0xFFE3A63A)
val HoneySoft = Color(0xFFFAEBCB)
val HoneyInk = Color(0xFF8A6410)
val Ink = Color(0xFF2B2A26)
val InkSoft = Color(0xFF6A665D)
val Line = Color(0xFFE7DFD0)
val Sky = Color(0xFF3F6F9E)
val SkySoft = Color(0xFFDCE9F5)
val Plum = Color(0xFF7A4E8C)
val PlumSoft = Color(0xFFEFE0F3)
val Rose = Color(0xFFB54B6B)
val RoseSoft = Color(0xFFF9DFE6)
val Leaf = Color(0xFF4E7D3A)
val LeafSoft = Color(0xFFE3EFD8)
val Sand = Color(0xFF8A6A3B)
val SandSoft = Color(0xFFF3E8D4)
val Violet = Color(0xFF5B4B9A)
val VioletSoft = Color(0xFFE9E4F7)

data class CardPalette(val background: Color, val accent: Color)

fun paletteFor(categoryId: String): CardPalette = when (categoryId) {
    CATEGORY_ALL -> CardPalette(Ivory, Ink)
    CATEGORY_CORE -> CardPalette(SageSoft, Sage)
    CATEGORY_PHRASES -> CardPalette(TerracottaSoft, Terracotta)
    CATEGORY_NEEDS -> CardPalette(SkySoft, Sky)
    CATEGORY_FEELINGS -> CardPalette(HoneySoft, HoneyInk)
    CATEGORY_PEOPLE -> CardPalette(PlumSoft, Plum)
    CATEGORY_FOOD -> CardPalette(LeafSoft, Leaf)
    CATEGORY_PLAY -> CardPalette(RoseSoft, Rose)
    CATEGORY_ROUTINES -> CardPalette(SandSoft, Sand)
    CATEGORY_MINE -> CardPalette(VioletSoft, Violet)
    else -> CardPalette(SageSoft, Sage)
}

val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
    Font(R.font.nunito_black, FontWeight.Black)
)

private val LearningWordsTypography = Typography(
    displayLarge = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 44.sp, lineHeight = 50.sp),
    displayMedium = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 36.sp, lineHeight = 42.sp),
    displaySmall = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, lineHeight = 32.sp),
    headlineSmall = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 23.sp),
    titleSmall = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 21.sp),
    labelMedium = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp)
)

private val LightColors = lightColorScheme(
    primary = Sage,
    onPrimary = Color.White,
    primaryContainer = SageSoft,
    onPrimaryContainer = Sage,
    secondary = Terracotta,
    onSecondary = Color.White,
    secondaryContainer = TerracottaSoft,
    onSecondaryContainer = Terracotta,
    tertiary = Honey,
    onTertiary = Ink,
    tertiaryContainer = HoneySoft,
    onTertiaryContainer = HoneyInk,
    background = Oat,
    onBackground = Ink,
    surface = Ivory,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEFE8DA),
    onSurfaceVariant = InkSoft,
    surfaceContainer = Ivory,
    surfaceContainerHigh = Ivory,
    surfaceContainerHighest = Color(0xFFF1EADC),
    outline = Line,
    outlineVariant = Line,
    error = Terracotta,
    onError = Color.White
)

@Composable
fun LearningWordsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = LearningWordsTypography,
        content = content
    )
}
