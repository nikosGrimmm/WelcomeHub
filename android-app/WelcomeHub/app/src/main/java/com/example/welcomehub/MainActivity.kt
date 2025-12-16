package com.example.welcomehub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.welcomehub.data.ContentApi
import com.example.welcomehub.data.ContentRepository
import com.example.welcomehub.data.ContentState
import kotlinx.coroutines.launch
import com.example.welcomehub.ui.screens.Shell
import androidx.compose.material3.MaterialTheme
import com.example.welcomehub.ui.theme.HotelTheme
import com.example.welcomehub.ui.components.Video
import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.core.net.toUri
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.style.TextAlign
import com.example.welcomehub.ui.components.Music


class MainActivity : ComponentActivity() {

    private val repo by lazy{ // Initialize repository when needed (lazy) that loads and manages content
        ContentRepository(this, ContentApi())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch { // Start loading content when activity is created
            repo.load(bundledAssetName = "content.json") // Load bundled and then attempt to load remote from URL
        }
        setContent { // Set content of the activity
            MaterialTheme {
                val state by repo.state.collectAsState() // Collect state
                when(val s = state){ // Show different UI depending on state
                    is ContentState.Loading -> LoadingUI() // Show simple loading
                    is ContentState.Error -> ErrorUI(s.message) // Show error message
                    is ContentState.Ready -> { // When successfully loaded content
                        val videoPath = s.content.hotel.videoIntro // intro video path
                        // Remember whether video has been seen or not
                        var videoHasBeenSeen by rememberSaveable(s.content.hotel.id) { mutableStateOf(false) }
                        // Whether to show video or not
                        var showVideo by remember{mutableStateOf(videoPath != null && !videoHasBeenSeen)}

                        if(showVideo && videoPath != null){
                            Video( // Intro video shown only once
                                videoUri = videoPath.toUri(),
                                onFinished = {
                                    videoHasBeenSeen = true // Mark as seen and switch to main UI
                                    showVideo = false
                                }
                            )
                        }
                        else{ // Main UI
                            val musicPath = s.content.hotel.musicBackground // Background music path
                            if(musicPath != null){
                                Music(musicPath.toUri()) // Start playing music
                            }


                            HotelTheme(s.content){ // Apply hotel theme

                                Column(modifier = Modifier.fillMaxSize()){
                                    if(s.warning != null){ // Show warning message when failed to load remote content
                                        Spacer(Modifier.height(10.dp))
                                        Box(
                                            modifier = Modifier.fillMaxWidth().background(
                                                MaterialTheme.colorScheme.errorContainer
                                            ).padding(8.dp)
                                        ){
                                            Text(
                                                text = s.warning,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.fillMaxWidth(),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }

                                    Shell(s.content) // Main UI shell
                                }


                            }
                        }

                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingUI(){ // Simple loading screen
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        BasicText("Loading...")
    }
}



@Composable
private fun ErrorUI(message: String){ // Simple error screen showing error message
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BasicText("Error: $message")
        Spacer(Modifier.height(12.dp))

    }
}
