package com.example.welcomehub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.material3.MaterialTheme
import com.example.welcomehub.domain.models.ContentRoot

// Function for adding background image with the ability to modify blur and scrim
@Composable
fun Background(
    content: ContentRoot
){
    // If background image is not defined skip process
    if(content.hotel.background.image == null){
        return
    }
    Box(modifier = Modifier.fillMaxSize()){
        AsyncImage(
            model = content.hotel.background.image, // Image url
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().blur(content.hotel.background.blurRadius.dp) // Apply blur defined by JSON
        )
        // Scrim overlay to improve text readability
        Box(
            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface.copy(alpha = content.hotel.background.scrimAlpha)) // Adjust transparency defined in JSON
        )
    }

}
