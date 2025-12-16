package com.example.welcomehub.domain.models
import kotlinx.serialization.Serializable

@Serializable data class Hotel( // Root of the hotel content
    val id: String, // Hotel id
    val name: Map<String, String>, // Name of the hotel translated
    val logo: String? = null, // Url of the logo of the hotel (optional)
    val theme: Theme = Theme("#1b5e20"), // Theme of the app with default color value
    val contact: Contact = Contact(), // Contact info of the hotel
    val greeting: Greeting, // Greeting message
    val background: Background = Background(), // Url to the background image of the app (optional)
    val videoIntro: String? = null, // Path to intro video (optional)
    val musicBackground: String? = null, // Path to background music (optional)
    val roomNumber: String? = null // Room number (optional)
)
