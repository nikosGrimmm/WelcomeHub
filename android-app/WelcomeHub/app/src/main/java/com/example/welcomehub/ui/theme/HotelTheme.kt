package com.example.welcomehub.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.welcomehub.domain.models.ContentRoot
import androidx.core.graphics.toColorInt

@Composable
fun HotelTheme(content: ContentRoot, materialContent: @Composable () -> Unit) {

    val primary   = Color(content.hotel.theme.primary.toColorInt())
    val secondary = Color(content.hotel.theme.secondary.toColorInt())
    val onPrimary = Color(content.hotel.theme.onPrimary.toColorInt())
    val surface   = Color(content.hotel.theme.surface.toColorInt())
    val onSurface = Color(content.hotel.theme.onSurface.toColorInt())
    val surfaceVariant = Color(content.hotel.theme.surfaceVariant.toColorInt())
    val onSurfaceVariant = Color(content.hotel.theme.onSurfaceVariant.toColorInt())



    val scheme = lightColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        secondary = secondary,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant
    )
    MaterialTheme(colorScheme = scheme, content = materialContent)
}

