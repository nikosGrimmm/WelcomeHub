package com.example.welcomehub.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.welcomehub.domain.models.ContentRoot
import com.example.welcomehub.ui.components.localize
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.TabRowDefaults
import com.example.welcomehub.ui.components.Background
import android.content.res.Configuration
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import com.example.welcomehub.ui.components.AppLanguage
import com.example.welcomehub.ui.components.LocalAppLanguage


// Enum containing the 5 screens of the app
enum class AppScreen {HOME, DINING, SERVICES, EVENTS, NEARBY}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Shell(content: ContentRoot){
    // Detect if device is TV
    val isTv = (LocalConfiguration.current.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION
    // Detect if device is wide (TV, tablet or rotated phone)
    val isWide = LocalConfiguration.current.screenWidthDp >= 600 || isTv

    // Selected app language
    var appLanguage by rememberSaveable { mutableStateOf("English") }
    // Focus requesters used on TV mode on the Nearby Screen
    val mapControlsFR = remember { FocusRequester() }
    val listControlFR = remember { FocusRequester() }
    AppLanguage(language = appLanguage){ // Provide the selected language to all composables
        val language = LocalAppLanguage.current
        var screen by remember { mutableStateOf(AppScreen.HOME) } // Which screen is the user currently viewing (Initialized with HomeScreen)
        // Translated titles
        val hotelName = content.hotel.name.localize(language, "Hotel")
        val homeTitle = content.tabTitles.home.localize(language, "Home")
        val diningTitle = content.tabTitles.dining.localize(language, "Dining")
        val servicesTitle = content.tabTitles.services.localize(language, "Services")
        val eventsTitle = content.tabTitles.events.localize(language, "Events")
        val nearbyTitle = content.tabTitles.nearby.localize(language, "Nearby")
        // Scaffold containing topbar
        Scaffold(
            topBar = {
                // Wide screen uses regular top app bar so that it doesn't take too much space
                if(isWide){
                    TopAppBar(
                        title = {
                            // Hotel name displayed in the top app bar
                            Text(hotelName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        },
                        navigationIcon = {
                            // Hotel logo if available in JSON
                            if(content.hotel.logo != null){
                                AsyncImage(
                                    model = content.hotel.logo,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(start = 10.dp, top = 10.dp)
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.focusProperties{canFocus = false} // Top app bar cannot be focused
                    )
                }else{
                    // In mobile larger top app bar
                    LargeTopAppBar(
                        title = {
                            Text(hotelName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        },
                        navigationIcon = {
                            content.hotel.logo?.let{
                                AsyncImage(
                                    model = content.hotel.logo,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(start = 10.dp, top = 10.dp)
                                        .size(70.dp) // Logo is bigger in phones so that it is visible

                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        modifier = Modifier.focusProperties{canFocus = false}
                    )
                }

            }
        ){
                innerPadding -> Column(Modifier // Column containing tabs and active screen content
            .padding(innerPadding)
            .fillMaxSize()){
            val tabs = listOf(homeTitle, diningTitle, servicesTitle, eventsTitle, nearbyTitle) // Title of each tab
            val selectedIndex = when(screen){ // Map screen to tab index
                AppScreen.HOME -> 0
                AppScreen.DINING -> 1
                AppScreen.SERVICES -> 2
                AppScreen.EVENTS -> 3
                AppScreen.NEARBY -> 4
            }
            // Tab bar at the top
            TabRow(
                selectedTabIndex = selectedIndex,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                divider = { // Divider line below tabs
                    HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
                },
                indicator = { tabPositions -> // Underline for active tab
                    TabRowDefaults.PrimaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                        height = 3.dp
                    )
                },
                modifier = Modifier.focusGroup().onPreviewKeyEvent{ // Pressing down on nearby tab moves focus to map (TV mode)
                        event ->
                    if(event.type == KeyEventType.KeyDown &&
                        event.key == Key.DirectionDown &&
                        selectedIndex == 4){
                        mapControlsFR.requestFocus()
                        true
                    }else{
                        false
                    }
                }.focusProperties{
                    if(selectedIndex == 4){
                        down = mapControlsFR
                    }
                }
            ) {
                //
                tabs.forEachIndexed {
                        index, label ->
                    Tab(
                        selected = selectedIndex == index,
                        onClick = { // Update active screen when tab is clicked
                            screen = when (index) {
                                0 -> AppScreen.HOME
                                1 -> AppScreen.DINING
                                2 -> AppScreen.SERVICES
                                3 -> AppScreen.EVENTS
                                else -> AppScreen.NEARBY
                            }
                        },
                        text = { Text(label) }
                    )
                }
            }
            // content below tabs
            Box(modifier = Modifier
                .fillMaxWidth()
                .weight(1f) ){

                Background(content) // background image
                when(screen){ // Show content for each screen
                    AppScreen.HOME -> HomeScreen(content, onChangeLanguage = { appLanguage = it })
                    AppScreen.DINING -> DiningScreen(content)
                    AppScreen.SERVICES -> ServicesScreen(content)
                    AppScreen.EVENTS -> EventsScreen(content)
                    AppScreen.NEARBY -> NearbyScreen(content,
                        mapControlsFR = mapControlsFR,
                        listControlFR = listControlFR)
                }
            }
        }

        }
    }

}