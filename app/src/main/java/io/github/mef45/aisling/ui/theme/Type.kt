package io.github.mef45.aisling.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import io.github.mef45.aisling.R

private val default = Typography()

val Exo2 = FontFamily(
    Font(
        resId = R.font.exo2_variable,
        weight = FontWeight.Light,
        variationSettings = FontVariation.Settings(FontVariation.weight(300)),
    ),
    Font(
        resId = R.font.exo2_variable,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        resId = R.font.exo2_variable,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        resId = R.font.exo2_variable,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
    Font(
        resId = R.font.exo2_variable,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700)),
    ),
)

val Typography = Typography(
    displayLarge = default.displayLarge.copy(fontFamily = Exo2),
    displayMedium = default.displayMedium.copy(fontFamily = Exo2),
    displaySmall = default.displaySmall.copy(fontFamily = Exo2),

    headlineLarge = default.headlineLarge.copy(fontFamily = Exo2),
    headlineMedium = default.headlineMedium.copy(fontFamily = Exo2),
    headlineSmall = default.headlineSmall.copy(fontFamily = Exo2),

    titleLarge = default.titleLarge.copy(fontFamily = Exo2, fontWeight = FontWeight.SemiBold),
    titleMedium = default.titleMedium.copy(fontFamily = Exo2, fontWeight = FontWeight.SemiBold),
    titleSmall = default.titleSmall.copy(fontFamily = Exo2, fontWeight = FontWeight.SemiBold),

    bodyLarge = default.bodyLarge.copy(fontFamily = Exo2),
    bodyMedium = default.bodyMedium.copy(fontFamily = Exo2),
    bodySmall = default.bodySmall.copy(fontFamily = Exo2),

    labelLarge = default.labelLarge.copy(fontFamily = Exo2, fontWeight = FontWeight.SemiBold),
    labelMedium = default.labelMedium.copy(fontFamily = Exo2),
    labelSmall = default.labelSmall.copy(fontFamily = Exo2),
)

fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")
fun TextStyle.strikethrough(): TextStyle = copy(textDecoration = TextDecoration.LineThrough)
