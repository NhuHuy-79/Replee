package com.nhuhuy.replee.core.design_system.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import com.nhuhuy.replee.core.design_system.R

val NunitoFont = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_medium, FontWeight.Medium),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold)
)

val defaultPlatformTextStyle = PlatformTextStyle(includeFontPadding = false)
val defaultLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)
val baseline = Typography()
val AppTypography = Typography(
    displayLarge = baseline.displayLarge.copy(
        fontFamily = NunitoFont,
        platformStyle = defaultPlatformTextStyle,
        lineHeightStyle = defaultLineHeightStyle
    ),
    displayMedium = baseline.displayMedium.copy(
        fontFamily = NunitoFont,
        platformStyle = defaultPlatformTextStyle
    ),
    displaySmall = baseline.displaySmall.copy(
        fontFamily = NunitoFont,
        platformStyle = defaultPlatformTextStyle
    ),

    headlineLarge = baseline.headlineLarge.copy(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.SemiBold,
        platformStyle = defaultPlatformTextStyle
    ),
    headlineMedium = baseline.headlineMedium.copy(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.SemiBold,
        platformStyle = defaultPlatformTextStyle
    ),
    headlineSmall = baseline.headlineSmall.copy(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.SemiBold,
        platformStyle = defaultPlatformTextStyle
    ),
    titleLarge = baseline.titleLarge.copy(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.SemiBold,
        platformStyle = defaultPlatformTextStyle
    ),
    titleMedium = baseline.titleMedium.copy(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Medium,
        platformStyle = defaultPlatformTextStyle
    ),
    titleSmall = baseline.titleSmall.copy(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Medium,
        platformStyle = defaultPlatformTextStyle
    ),
    bodyLarge = baseline.bodyLarge.copy(
        fontFamily = NunitoFont,
        platformStyle = defaultPlatformTextStyle
    ),

    bodyMedium = baseline.bodyMedium.copy(
        fontFamily = NunitoFont,
        platformStyle = defaultPlatformTextStyle
    ),
    bodySmall = baseline.bodySmall.copy(
        fontFamily = NunitoFont,
        platformStyle = defaultPlatformTextStyle
    ),
    labelLarge = baseline.labelLarge.copy(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Medium,
        platformStyle = defaultPlatformTextStyle
    ),
    labelMedium = baseline.labelMedium.copy(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Medium,
        platformStyle = defaultPlatformTextStyle
    ),
    labelSmall = baseline.labelSmall.copy(
        fontFamily = NunitoFont,
        fontWeight = FontWeight.Medium,
        platformStyle = defaultPlatformTextStyle
    )
)
