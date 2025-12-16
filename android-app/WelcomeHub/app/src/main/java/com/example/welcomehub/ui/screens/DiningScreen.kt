package com.example.welcomehub.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.welcomehub.domain.models.ContentRoot
import com.example.welcomehub.ui.components.localize
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import com.example.welcomehub.ui.components.LocalAppLanguage

@Composable
fun DiningScreen(content: ContentRoot){
    val language = LocalAppLanguage.current // Currently selected language
    val listState = rememberLazyListState() // Used for scrolling content
    val focusRequester = remember { FocusRequester() } // Focus requester for screen navigation
    val coroutineScope = rememberCoroutineScope() // Needed for scrolling animation

    LaunchedEffect(Unit) { // Automatically focus on screen
        focusRequester.requestFocus()
    }
    LazyColumn ( // Main scrollable content list
        state = listState,
        modifier = Modifier.fillMaxSize().focusRequester(focusRequester).focusable().onKeyEvent{
                event -> // Custom behaviour for scrolling
            if(event.type == KeyEventType.KeyDown){
                when(event.key){
                    Key.DirectionDown -> { // Scroll down
                        coroutineScope.launch {
                            listState.animateScrollBy(80f)
                        }
                        true
                    }
                    Key.DirectionUp -> { // Scroll up
                        if(listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0){
                            false // Go to tabs navigation when on top of screen content
                        }else{
                            coroutineScope.launch {
                                listState.animateScrollBy(-80f)
                            }
                            true
                        }

                    }
                    else -> false
                }
            }else{
                false
            }
        },
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ){

        if(content.dining.isEmpty()){ // If there are no dining options provided in the JSON
            item{

                Surface (
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(12.dp),
                    tonalElevation = 2.dp,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                ){
                    Text( // Fallback message
                        content.tabContent.noDining.localize(language, "No available dining"),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }


            }
        }

        items(content.dining){ // When there is available dining
                venue -> Surface (
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 2.dp,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
            contentColor = MaterialTheme.colorScheme.onSurface
        ){
            Column(Modifier.padding(16.dp)){
                Text( // Venue name
                    venue.name.localize(language, "Venue"),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                if(venue.image != null){ // Image of venue
                    Spacer(Modifier.height(8.dp))

                    AsyncImage(
                        model = venue.image,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(10f / 3f)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Fit
                    )
                }
                if(venue.hours.isNotEmpty()){ // Venue hours schedule
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${content.tabContent.hours.localize(language, "Hours")}: "+ venue.hours.joinToString{"${it.days.localize(language, "N/A")} ${it.open} - ${it.close}"},
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
                if(venue.menu.isNotEmpty()){ // Menu
                    Spacer(Modifier.height(20.dp))
                    Text(
                        content.tabContent.menu.localize(language, "Menu"),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    venue.menu.forEach { section -> // Each menu category

                        Spacer(Modifier.height(20.dp))

                        Text(
                            section.type.localize(language, "Section"),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )


                        if(section.image != null){ // Image for menu section
                            Spacer(Modifier.height(10.dp))
                            AsyncImage(
                                model = section.image,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(10f / 3f)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Fit
                            )
                        }

                        Spacer(Modifier.height(20.dp))

                        section.items.forEach { // Individual menu item
                                item ->
                            Spacer(Modifier.height(4.dp))
                            Row(Modifier.fillMaxWidth()){
                                Text( // Item name
                                    text = item.name.localize(language, "Item"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                if(item.price != null){
                                    Text( // Price
                                        text = "${item.price} €",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                            }

                            if(item.description != null){ // Description
                                val description = item.description.localize(language, "")
                                if(description.isNotBlank()){
                                    Text(
                                        text = description,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}