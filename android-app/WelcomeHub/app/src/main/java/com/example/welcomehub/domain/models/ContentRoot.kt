package com.example.welcomehub.domain.models
import kotlinx.serialization.Serializable

@Serializable data class ContentRoot( // Root of all app content
    val hotel: Hotel, // Hotel brand
    val dining: List<Venue> = emptyList(), // List of venues
    val services: List<Service> = emptyList(), // List of services
    val events: List<Event> = emptyList(), // List of events
    val nearby: List<PointOfInterest> = emptyList(), // List of points of interest
    val languages: List<String> = listOf("English"), // Languages supported (initialized with English)
    val tabTitles: TabTitles, // tab titles translated
    val tabContent: TabContent, // App's constant text content translated
    val contentUrl: String? = null, // URL to online (updated) content JSON file
    val mobileDownloadUrl: String? = null // URL to download mobile app (optional)
)
