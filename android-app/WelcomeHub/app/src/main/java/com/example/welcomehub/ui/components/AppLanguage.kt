package com.example.welcomehub.ui.components
import androidx.compose.runtime.*

// CompositionLocal holding the currently selected language, initialized with English
val LocalAppLanguage = compositionLocalOf { "English" }

@Composable
fun AppLanguage(language: String, content: @Composable () -> Unit) {
    // Provide the language to all composables, they can read it via LocalAppLanguage.current
    CompositionLocalProvider(LocalAppLanguage provides language) {
        content()
    }
}