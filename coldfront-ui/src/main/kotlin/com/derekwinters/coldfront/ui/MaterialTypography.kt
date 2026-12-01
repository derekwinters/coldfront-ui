package com.derekwinters.coldfront.ui

import androidx.compose.material3.Typography

/**
 * The roles mapped onto Material 3's type scale (TYPE-032), so a stock Material component inside
 * [ColdfrontTheme] draws its text in the same sizes as `AppText`.
 */
internal fun coldfrontMaterialTypography(type: ColdfrontTypography): Typography = Typography(
    // Material draws a time picker's digits in the display slots.
    displayLarge = type.numericLarge,
    displayMedium = type.numericLarge,
    displaySmall = type.numericLarge,
    headlineLarge = type.title,
    headlineMedium = type.title,
    headlineSmall = type.title,
    titleLarge = type.title,
    titleMedium = type.bodyStrong,
    titleSmall = type.bodyStrong,
    // Text's default style and a text field's.
    bodyLarge = type.body,
    bodyMedium = type.body,
    bodySmall = type.meta,
    // Button text.
    labelLarge = type.bodyStrong,
    labelMedium = type.meta,
    labelSmall = type.meta,
)
