package io.github.mef45.aisling.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import java.time.format.TextStyle

private val default = Typography()

val Typography = Typography(
    displayLarge = default.displayLarge.copy(),
    displayMedium = default.displayMedium.copy(),
    displaySmall = default.displaySmall.copy(),

    headlineLarge = default.headlineLarge.copy(),
    headlineMedium = default.headlineMedium.copy(),
    headlineSmall = default.headlineSmall.copy(),

    titleLarge = default.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = default.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = default.titleSmall.copy(fontWeight = FontWeight.SemiBold),

    bodyLarge = default.bodyLarge.copy(),
    bodyMedium = default.bodyMedium.copy(),
    bodySmall = default.bodySmall.copy(),

    labelLarge = default.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    labelMedium = default.labelMedium.copy(),
    labelSmall = default.labelSmall.copy(),
)
