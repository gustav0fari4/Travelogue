package com.griffith.travelogue.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Travelogue colour scheme
private val TravelogueColorScheme = lightColorScheme(

    // Primary colours
    primary = TravelogueBlue,
    onPrimary = TravelogueOnPrimary,
    primaryContainer = TravelogueDarkBlue,
    onPrimaryContainer = TravelogueOnPrimary,

    // Background
    background = TravelogueBackground,
    onBackground = TravelogueText,

    // Surfaces
    surface = TravelogueSurface,
    onSurface = TravelogueText,

    // Secondary colours
    secondary = TravelogueDarkBlue,
    onSecondary = TravelogueOnPrimary,

    // Input fields
    outline = TravelogueBorder,

    // Error colours
    error = TravelogueError
)

@Composable
fun TravelogueTheme(
    content: @Composable () -> Unit
) {

    MaterialTheme(
        colorScheme = TravelogueColorScheme,
        typography = Typography,
        content = content
    )
}