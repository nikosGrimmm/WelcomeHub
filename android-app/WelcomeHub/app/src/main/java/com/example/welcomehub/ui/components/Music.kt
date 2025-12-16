package com.example.welcomehub.ui.components

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.Player

@Composable
fun Music(
    musicUri: Uri,
    play: Boolean = true, // Choose if the music should be playing
){

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val player = remember {
        ExoPlayer.Builder(context).build().apply{
            repeatMode = Player.REPEAT_MODE_ONE // Loop audio forever
            volume = 0.25f // Low volume to fit as background
            playWhenReady = true
            setMediaItem(MediaItem.fromUri(musicUri))
            prepare() // Prepare the player for immediate playback
        }
    }

    // Start or stop playing when the play parameter changes
    LaunchedEffect(play) {
        player.playWhenReady = play
    }

    // Manage player's state based on lifecycle events (pause, resume, destroy)
    DisposableEffect(lifecycleOwner) {
        val lifecycle = lifecycleOwner.lifecycle
        // Observer that pauses, resumes, destroys the player when lifecycle changes
        val observer = LifecycleEventObserver{ _, event ->
            when(event){
                Lifecycle.Event.ON_PAUSE -> {
                    player.playWhenReady = false // Stop when app on background
                }
                Lifecycle.Event.ON_RESUME -> {
                    player.playWhenReady = true // Resume when app on foreground
                }
                Lifecycle.Event.ON_DESTROY -> {
                    player.release() // Free player permanently
                }
                else -> Unit // Ignore other events
            }
        }

        lifecycle.addObserver(observer)

        // Cleanup
        onDispose {
            lifecycle.removeObserver(observer)
            player.release()
        }

    }

}