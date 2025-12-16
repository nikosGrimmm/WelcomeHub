package com.example.welcomehub.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.welcomehub.domain.models.ContentRoot
import com.example.welcomehub.ui.components.localize
import com.example.welcomehub.ui.components.Map
import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import com.example.welcomehub.ui.components.LocalAppLanguage
import androidx.compose.ui.graphics.Color

@OptIn(DelicateCoroutinesApi::class)
@Composable
fun NearbyScreen(content: ContentRoot, mapControlsFR: FocusRequester, listControlFR: FocusRequester) {
    val language = LocalAppLanguage.current // Currently selected language
    // Detect if the device is TV
    val isTv = (LocalConfiguration.current.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION
    val isWide = LocalConfiguration.current.screenWidthDp >= 600 || isTv // Detect is it'swide screen (tablet, TV or rotated phone)
    if(isWide){ // If wide then map and list are side by side
        val listState = rememberLazyListState()

        var focused by remember { mutableStateOf(false) } // Whether the list is focused or not
        val outline by animateColorAsState( // Outline color to indicate if it's focused
            if(focused){
                MaterialTheme.colorScheme.primary
            }else{
                Color.Transparent
            }

        )

        Row(Modifier.fillMaxSize().focusGroup().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.fillMaxHeight().weight(1f)){ // Left side map
                Map(
                    content = content,
                    modifier = Modifier.fillMaxSize(),
                    mapControlsFocusRequester = mapControlsFR,
                    listControlsFocusRequester = listControlFR,
                    tvMode = isTv
                )
            }

            LazyColumn( // Right side nearby list
                state = listState,
                modifier = Modifier.fillMaxHeight().weight(1f).focusRequester(listControlFR)
                    .onFocusChanged{
                            state -> focused = state.hasFocus
                    }.border(2.dp, outline, RoundedCornerShape(12.dp))
                    .focusable(true).onPreviewKeyEvent{
                            event -> // When pressing left move back to the map
                        if(
                            event.type == KeyEventType.KeyDown &&
                            event.key == Key.DirectionLeft

                        ){
                            mapControlsFR.requestFocus()
                            true
                        }else{
                            false
                        }
                    },
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                if(content.nearby.isEmpty()){ // If no nearby points defined in JSON
                    item{

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            tonalElevation = 2.dp,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ){

                            Text(
                                content.tabContent.noNearby.localize(language, "No available nearby points of interest"),
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )

                        }


                    }
                }

                itemsIndexed(content.nearby) { index, pointOfInterest -> // Show each nearby point

                    Surface(
                        modifier = Modifier.fillMaxWidth().focusable(true).onFocusChanged{state ->
                            if(state.isFocused){
                                kotlinx.coroutines.GlobalScope.launch { // When a point card gets focus scroll it to view
                                    listState.animateScrollToItem(index)
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        tonalElevation = 2.dp,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text( // Point of interest name
                                pointOfInterest.name.localize(language, "Place"),
                                style = MaterialTheme.typography.titleLarge
                            )

                            if(pointOfInterest.image != null){ // Point of interest image
                                Spacer(Modifier.height(10.dp))
                                AsyncImage(
                                    model = pointOfInterest.image,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(10f / 3f)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Fit
                                )
                            }

                            if(pointOfInterest.description != null){ // Point of interest description
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    pointOfInterest.description.localize(language, ""),
                                    style = MaterialTheme.typography.bodySmall
                                )

                            }

                            Text( // Point of interest category
                                "${content.tabContent.category.localize(language, "Category")}: ${pointOfInterest.category.localize(language, "attraction")}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if(pointOfInterest.distance != null){
                                Text( // Point of interest distance
                                    "${content.tabContent.distance.localize(language, "Distance")}: ${pointOfInterest.distance} ${content.tabContent.meters.localize(language, "meters")}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (pointOfInterest.hours.isNotEmpty()) { // Point of interest hours schedule
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "${content.tabContent.hours.localize(language, "Hours")}: " + pointOfInterest.hours.joinToString { "${it.days.localize(language, "N/A")} ${it.open} ${content.tabContent.to.localize(language, "to")} ${it.close}" },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                        }
                    }
                }
            }
        }
    }else{ // If not wide then map on top and list below
        val listState = rememberLazyListState()
        Column(Modifier.fillMaxSize().focusGroup()) {
            Box(Modifier.fillMaxWidth().height(280.dp)){
                Map( // Top map
                    content = content,
                    modifier = Modifier.matchParentSize(),
                    mapControlsFocusRequester = mapControlsFR,
                    listControlsFocusRequester = listControlFR,
                    tvMode = false
                )
            }

            Spacer(Modifier.height(12.dp))
            LazyColumn( // Bottom list
                state = listState,
                modifier = Modifier.fillMaxWidth().weight(1f).focusRequester(listControlFR).focusable(true).onPreviewKeyEvent{
                        event -> // If move up form the top of the list give focus to map
                    if(
                        event.type == KeyEventType.KeyDown &&
                        event.key == Key.DirectionUp &&
                        listState.firstVisibleItemIndex == 0 &&
                        listState.firstVisibleItemScrollOffset == 0

                    ){
                        mapControlsFR.requestFocus()
                        true
                    }else{
                        false
                    }
                },
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                if(content.nearby.isEmpty()){ // If there are no nearby points defined in JSON
                    item{

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            tonalElevation = 2.dp,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ){

                            Text( // Fallback message
                                content.tabContent.noNearby.localize(language, "No available nearby points of interest"),
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )

                        }


                    }
                }

                itemsIndexed(content.nearby) { index, pointOfInterest -> // List of points of interest (same procedure as in the wide layout)
                    Surface(
                        modifier = Modifier.fillMaxWidth().focusable(true).onFocusChanged{state ->
                            if(state.isFocused){
                                kotlinx.coroutines.GlobalScope.launch {
                                    listState.animateScrollToItem(index)
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        tonalElevation = 2.dp,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                pointOfInterest.name.localize(language, "Place"),
                                style = MaterialTheme.typography.titleLarge
                            )

                            if(pointOfInterest.image != null){
                                Spacer(Modifier.height(10.dp))
                                AsyncImage(
                                    model = pointOfInterest.image,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(10f / 3f)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Fit
                                )
                            }


                            if(pointOfInterest.description != null){
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    pointOfInterest.description.localize(language, ""),
                                    style = MaterialTheme.typography.bodySmall
                                )

                            }
                            Text(
                                "${content.tabContent.category.localize(language, "Category")}: ${pointOfInterest.category.localize(language, "attraction")}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if(pointOfInterest.distance != null){
                                Text(
                                    "${content.tabContent.distance.localize(language, "Distance")}: ${pointOfInterest.distance} ${content.tabContent.meters.localize(language, "meters")}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (pointOfInterest.hours.isNotEmpty()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "${content.tabContent.hours.localize(language, "Hours")}: " + pointOfInterest.hours.joinToString { "${it.days.localize(language, "N/A")} ${it.open} ${content.tabContent.to.localize(language, "to")} ${it.close}" },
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