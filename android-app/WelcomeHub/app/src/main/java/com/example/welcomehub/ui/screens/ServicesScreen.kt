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
fun ServicesScreen(content: ContentRoot){
    val language = LocalAppLanguage.current // Currently selected language
    val listState = rememberLazyListState() // Used for scrolling content
    val focusRequester = remember { FocusRequester() } // Focus requester for screen navigation
    val coroutineScope = rememberCoroutineScope() // Needed for scrolling animation


    LaunchedEffect(Unit) { // Automatically focus on screen
        focusRequester.requestFocus()
    }

    LazyColumn( // Main scrollable content list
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
        if(content.services.isEmpty()){ // If there are no services options provided in the JSON
            item{

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    tonalElevation = 2.dp,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                ){
                    Text( // Fallback message
                        content.tabContent.noServices.localize(language, "No available services"),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }


            }
        }

        items(content.services){ // When there are available services
                service -> Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 2.dp,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
            contentColor = MaterialTheme.colorScheme.onSurface
        ){
            Column(Modifier.padding(16.dp)) {
                Text( // Service name
                    service.name.localize(language, "Service"),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                if(service.image != null){ // Service image
                    Spacer(Modifier.height(10.dp))
                    AsyncImage(
                        model = service.image,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(10f / 3f)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(Modifier.height(10.dp))

                if(service.description != null){ // service description
                    Spacer(Modifier.height(6.dp))
                    Text(
                        service.description.localize(language, ""),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text( // Service hours
                    "${content.tabContent.hours.localize(language, "Hours")}: " + service.hours.joinToString { "${it.days.localize(language, "N/A")} ${it.open} ${content.tabContent.to.localize(language, "to")} ${it.close}" },
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
        }
    }
}