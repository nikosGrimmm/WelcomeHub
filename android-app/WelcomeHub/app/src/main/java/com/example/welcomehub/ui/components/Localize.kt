package com.example.welcomehub.ui.components

// Extension for retrieving a translation from a map. The map contains translations keyed by language name
// If the requested translation is missing the fallback is returned
fun Map<String,String>.localize(language: String, fallback: String): String {
    return this[language] ?: fallback
}

