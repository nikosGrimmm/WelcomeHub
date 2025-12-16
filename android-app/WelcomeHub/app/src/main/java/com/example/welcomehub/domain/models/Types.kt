package com.example.welcomehub.domain.models
import kotlinx.serialization.Serializable

@Serializable data class Theme( // App's theme colors for each hotel
    val primary: String = "#000000", // Highlight elements such as selected tabs and buttons
    val secondary: String = "#a5d6a7", // Secondary color
    val onPrimary: String = "#ffffff", // Color of text or icons on top of primary color
    val surface: String = "#1f1f1f", // Background color for screens or cards which hold content
    val onSurface: String = "#ededed", // Color of text or icons on top of surface color
    val surfaceVariant: String = "#2a2a2a", // Background for secondary surfaces such as tabRow or Elevated cards
    val onSurfaceVariant: String = "#cbcbcb" // Text or icons on top of surfaceVariant
)

@Serializable data class Contact( // Class for contact
    val phone: String = "", // Phone number
    val email: String = "", // Email
    val formUrl: String? = null // Form url (optional)
)

@Serializable data class Greeting( // Welcome message
    val greeting: Map<String, String>, // Greeting message translated
    val image: String? = null // Path to image (optional)
)

@Serializable data class HoursRange( // Hours of a service that change depending on weekday
    val days: Map<String, String>, // Weekdays translated
    val open: String, // Open time
    val close: String // Close time
)

@Serializable data class MenuItem( // Food or drink item of a menu
    val name: Map<String, String>, // Menu item translated
    val price: Double? = null, // Price (optional)
    val description: Map<String, String>? = null // Description translated (optional)
)

@Serializable data class MenuSection( // Menu items by category (e.g. Lunch)
    val type: Map<String, String>, // Category name translated
    val items: List<MenuItem>, // List of menu items
    val image: String? = null // Path to image (optional)
)

@Serializable data class Venue( // E.g. bar, restaurant
    val venueId: String, // Unique venue ID (to distinguish easily in json file)
    val name: Map<String, String>, // Venue name translated
    val hours: List<HoursRange> = emptyList(), // Open schedule
    val menu: List<MenuSection> = emptyList(), // Menus
    val image: String?= null //Path to image (optional)
)


@Serializable data class Service( // Hotel service
    val serviceID: String, // Service ID (to distinguish easily in json file)
    val name: Map<String, String>, // Service name translated
    val description: Map<String, String>? = null, // Service description translated
    val hours: List<HoursRange> = emptyList(), // open schedule
    val image: String? = null // Path to image (optional)
)

@Serializable data class Event( // Hotel event
    val eventID: String, // Event ID (to distinguish easily in json file)
    val title: Map<String, String>, // Event title translated
    val start: String, // Starting date/time
    val end: String, // Ending data/time
    val description: Map<String, String>? = null, // Event description translated (optional)
    val location: Map<String, String>? = null, // Location of event translated (optional)
    val image: String?= null // Path to image (optional)
)

@Serializable data class PointOfInterest( // shops/attractions etc of area
    val id: String, // Point of interest id (to distinguish easily in json file)
    val category: Map<String, String>, // Type of point of interest translated
    val name: Map<String, String>, // Name of point of interest translated
    val description: Map<String, String>? = null, // Description of point of interest translated
    val distance: Int? = null, // Distance from hotel in meters (optional)
    val mapUrl: String? = null, // Url in google maps (optional)
    val hours: List<HoursRange> = emptyList(), // Opening hours
    val lat: Double? = null, // Latitude (optional)
    val lon: Double? = null, // Longitude (optional)
    val image: String? = null // Path to image (optional)
)

@Serializable data class TabTitles(
    val home: Map<String, String>, // Home tab title translated
    val dining: Map<String, String>, // Dining tab title translated
    val services: Map<String, String>, // Services tab title translated
    val events: Map<String, String>, // Events tab title translated
    val nearby: Map<String, String> // Nearby tab title translated
)

@Serializable data class TabContent( // constant text content of app translated
    val languages: Map<String,String>, // "Languages" translated
    val phone: Map<String, String>, // "Reception telephone" translated
    val hours: Map<String,String>, // "Hours" translated
    val menu: Map<String,String>, // "Menu" translated
    val section: Map<String,String>, // "Section" translated
    val open: Map<String,String>, // "Open" translated
    val to: Map<String,String>, // "to" translated
    val location: Map<String,String>, // "Location" translated
    val category: Map<String,String>, // "Category" translated
    val distance: Map<String,String>, // "Distance" translated
    val meters: Map<String,String>, // "meters" translated
    val receptionContact: Map<String,String>, // "Contact Reception" translated
    val roomNumber: Map<String,String>, // "Room Number" translated
    val messageCategory: Map<String,String>, // "Message Category" translated
    val fillOut: Map<String,String>, // "Please fill out all fields" translated
    val send: Map<String,String>, // "Send to Reception" translated
    val close: Map<String,String>, // "Close" translated
    val scanQr: Map<String,String>, // "Scan QR to send message through your phone" translated
    val general: Map<String,String>, // "General" translated
    val roomService: Map<String,String>, // "Room Service" translated
    val order: Map<String,String>, // "Order" translated
    val booking: Map<String,String>, // "Booking" translated
    val complaint: Map<String,String>, //  "Complaint" translated
    val scroll: Map<String, String>, // "(scroll down to see full pages)" translated
    val noForm: Map<String, String>, // "No contact form provided. Please contact via telephone" translated
    val noBrowser: Map<String, String>, // "Browser app not found" translated
    val switchLocation: Map<String, String>, // "Switch Location" translated
    val noDining: Map<String, String>, // "No available dining" translated
    val noServices: Map<String, String>, // "No available services" translated
    val noEvents: Map<String, String>, // "No available events" translated
    val noNearby: Map<String, String>, // "No available nearby points of interest" translated
    val downloadApp: Map<String, String> // "Download Android smartphone app" translated
)

@Serializable data class Background( // Screen background
    val image: String?= null, // background image (optional)
    val blurRadius: Int = 0, // Amount of blur applied to the image
    val scrimAlpha: Float = 0.55f // Opacity if the dark scrim overlay on top of background
)





