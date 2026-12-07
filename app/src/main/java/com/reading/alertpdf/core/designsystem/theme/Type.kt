package com.reading.alertpdf.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.reading.alertpdf.R

@OptIn(ExperimentalTextApi::class)
private fun cairo(weight: FontWeight) = Font(
    resId = R.font.cairo_variable,
    weight = weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight)
    )
)

val Cairo = FontFamily(
    cairo(FontWeight.Normal),
    cairo(FontWeight.Medium),
    cairo(FontWeight.SemiBold),
    cairo(FontWeight.Bold)
)

private val Default = Typography()

val Typography = Typography(
    displayLarge = Default.displayLarge.copy(fontFamily = Cairo),
    displayMedium = Default.displayMedium.copy(fontFamily = Cairo),
    displaySmall = Default.displaySmall.copy(fontFamily = Cairo),
    headlineLarge = Default.headlineLarge.copy(fontFamily = Cairo),
    headlineMedium = Default.headlineMedium.copy(fontFamily = Cairo),
    headlineSmall = Default.headlineSmall.copy(fontFamily = Cairo),
    titleLarge = Default.titleLarge.copy(fontFamily = Cairo, fontWeight = FontWeight.Bold),
    titleMedium = Default.titleMedium.copy(fontFamily = Cairo, fontWeight = FontWeight.SemiBold),
    titleSmall = Default.titleSmall.copy(fontFamily = Cairo),
    bodyLarge = Default.bodyLarge.copy(fontFamily = Cairo),
    bodyMedium = Default.bodyMedium.copy(fontFamily = Cairo),
    bodySmall = Default.bodySmall.copy(fontFamily = Cairo),
    labelLarge = Default.labelLarge.copy(fontFamily = Cairo),
    labelMedium = Default.labelMedium.copy(fontFamily = Cairo),
    labelSmall = Default.labelSmall.copy(fontFamily = Cairo)
)