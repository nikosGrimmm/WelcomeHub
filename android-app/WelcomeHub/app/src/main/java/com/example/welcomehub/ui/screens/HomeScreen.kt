package com.example.welcomehub.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.welcomehub.domain.models.ContentRoot
import com.example.welcomehub.ui.components.localize
import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalConfiguration
import com.example.welcomehub.ui.components.ReceptionContact
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import com.example.welcomehub.ui.components.LocalAppLanguage
import com.example.welcomehub.ui.components.PickLanguage
import com.example.welcomehub.ui.components.makeQr

@Composable
fun HomeScreen(content: ContentRoot, onChangeLanguage: (String) -> Unit){
    val language = LocalAppLanguage.current // Currently selected language
    val listState = rememberLazyListState() // Used for scrolling content
    // Focus requesters for screen navigation
    val topFR = remember { FocusRequester() }
    val languageFR = remember { FocusRequester() }
    val qrFR = remember { FocusRequester() }
    // Per room APK download link
    val downloadLink = content.mobileDownloadUrl
    // Detect if device is TV
    val isTv = (LocalConfiguration.current.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION
    val qr = remember(downloadLink){ // Generate QR code
        if(downloadLink != null){
            makeQr(downloadLink)
        }else{
            null
        }
    }

    // Scrollable Column for home screen
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().focusGroup(),
        verticalArrangement = spacedBy(16.dp)
    ) {
        item{ // Greeting and language selection
            Surface (
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                tonalElevation = 2.dp,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f), // Slightly transparent surface
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Column(
                    Modifier.padding(20.dp)
                ){
                    Text( // Welcome message
                        text = content.hotel.greeting.greeting.localize(language, "Welcome!"), // Greeting message in user's language or "Welcome!" as last resort
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.fillMaxWidth().focusRequester(topFR).focusable(),
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(4.dp))

                    Text( // Helper to indicate that more content is below
                        text = content.tabContent.scroll.localize(language, "scroll page to see full content"),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    if(content.hotel.greeting.image != null){
                        Spacer(Modifier.height(12.dp))

                        AsyncImage( // Greeting image
                            model = content.hotel.greeting.image,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(20f / 6f)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(Modifier.height(16.dp))

                    }else{
                        Spacer(Modifier.height(6.dp))
                    }

                    PickLanguage( // Call of language selection function
                        available = content.languages,
                        current = language,
                        onPick = onChangeLanguage,
                        modifier = Modifier.fillMaxWidth(),
                        topFR = topFR,
                        languageFR = languageFR
                    )
                }
            }
        }

        item{
            ReceptionContact(content) // Call of hotel contact function
        }

        if(isTv && qr != null){ // Smartphone download QR (in TV mode)
            item{
                Surface (
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(12.dp),
                    tonalElevation = 2.dp,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                ){
                    Column(
                        Modifier.padding(20.dp)
                    ){
                        Text( // Download prompt
                            text = content.tabContent.downloadApp.localize(language, "Download Android smartphone app"),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(16.dp))

                        Box( // QR code centered
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = qr.asImageBitmap(),
                                contentDescription = "Smartphone app download QR",
                                modifier = Modifier.size(160.dp).focusRequester(qrFR).focusable()
                            )
                        }

                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }

}