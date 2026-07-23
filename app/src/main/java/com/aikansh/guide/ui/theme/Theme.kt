package com.aikansh.guide.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val GuideDarkColorScheme = darkColorScheme(
    primary = GuideWhite,
    onPrimary = GuideBlack,
    background = GuideBlack,
    onBackground = GuideWhite,
    surface = GuideBlack,
    onSurface = GuideWhite
)

private val GuideLightColorScheme = lightColorScheme(
    primary = GuideBlack,
    onPrimary = GuideWhite,
    background = GuideWhite,
    onBackground = GuideBlack,
    surface = GuideWhite,
    onSurface = GuideBlack
)

@Composable
fun GUIDETheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GuideDarkColorScheme else GuideLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
