package com.example.welcomehub.ui.components

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext

@Composable
fun Video(
    videoUri: Uri,
    skipButton: Boolean = true, // To choose if there should be a skip button
    onFinished: () -> Unit // callback function to be called when video finishes
){
    val context = LocalContext.current
    // Tracks whether the video has finished or has been skipped
    var finished by remember { mutableStateOf(false) }
    val player = remember{
        ExoPlayer.Builder(context).build().apply{
            repeatMode = Player.REPEAT_MODE_OFF // Play once
            volume = 1f // Full volume
            playWhenReady = true // Start playing immediately
            setMediaItem(MediaItem.fromUri(videoUri))
            prepare()
            // Listener to know when playback ends error occurs
            addListener(object: Player.Listener{
                // When video finishes normally
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if(playbackState == Player.STATE_ENDED && !finished){
                        finished = true
                        onFinished()

                    }
                }
                // When there is error
                override fun onPlayerError(error: PlaybackException) {
                    if(!finished){
                        finished = true
                        onFinished()
                    }
                }
            })
        }
    }
    // To release the player
    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    // Main container
    Box(Modifier.fillMaxSize()){
        AndroidView(
            factory = {
                ctx -> PlayerView(ctx).apply {
                    useController = false // Hide video controls
                    this.player = player
                    keepScreenOn = true // Prevent screen sleep mode
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Skip buton on bottom right corner
        if(skipButton){
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomEnd
            ){
                Button(onClick = {
                    if(!finished){
                        finished = true // Mark video finished
                        onFinished() // Callback function
                    }
                },
                modifier = Modifier.padding(16.dp)){
                    Text("Skip")
                }
            }
        }
    }
}