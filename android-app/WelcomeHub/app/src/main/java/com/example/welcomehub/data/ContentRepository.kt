package com.example.welcomehub.data

import android.content.Context
import com.example.welcomehub.domain.models.ContentRoot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json

sealed interface ContentState{ // Interface to handle three states of content
    data object Loading: ContentState // Loading state (used in placeholder) indicating that content is being loaded
    data class Ready(val content: ContentRoot, val warning: String? = null): ContentState // Ready state with parsed json and optional warning when on offline content
    data class Error(val message: String): ContentState // Error state indicating loading failed and and no content is available
}

class ContentRepository(
    private val context: Context, // To read bundled assets
    private val contentApi: ContentApi, // Networking dependency for fetching remote JSON
    private val json: Json = Json{ ignoreUnknownKeys = true } // json parser for bundled
){
    private val _state = MutableStateFlow<ContentState>(ContentState.Loading) // State that can be mutated (initialized with loading)
    val state: StateFlow<ContentState> = _state // read only view for state for the UI
    private var roomNumber: String? = null // to preserve room number from bundled JSON
    private var downloadLink: String? = null // to preserve download link from bundled JSON


    private fun loadBundled(name: String): ContentRoot? { // Loads and parses JSON file from bundled assets
        return try {
            // 1) Verify the asset exists
            val all = context.assets.list("")?.toList() ?: emptyList()
            if (!all.contains(name)) {
                android.util.Log.e("ContentRepo", "Asset '$name' not found. assets=$all")
                return null
            }

            // 2) read the JSON as text
            val text = context.assets.open(name).bufferedReader().use { it.readText() }
            android.util.Log.d("ContentRepo", "Asset '$name' size=${text.length} chars")

            // 3) Parse to ContentRoot
            val root = json.decodeFromString(ContentRoot.serializer(), text)
            android.util.Log.d("ContentRepo", "Parsed ContentRoot")

            roomNumber = root.hotel.roomNumber
            downloadLink = root.mobileDownloadUrl


            root
        } catch (se: kotlinx.serialization.SerializationException) { // JSON mismatch or missing field error
            android.util.Log.e("ContentRepo", "JSON parse error: ${se.message}", se)
            null
        } catch (e: Exception) { // Unexpected error
            android.util.Log.e("ContentRepo", "Failed to load asset '$name': ${e.message}", e)
            null
        }
    }

    private fun contentOverride(remote: ContentRoot): ContentRoot{ // Override room number and download link from bundled to remote JSON so each build is room specific and remote json is one
        var result = remote

        if(!roomNumber.isNullOrBlank()) {
            result = result.copy(hotel = result.hotel.copy(roomNumber = roomNumber))
        }

        if(!downloadLink.isNullOrBlank()) {
            result = result.copy(mobileDownloadUrl = downloadLink)
        }

        return result
    }


    suspend fun load(bundledAssetName: String = "content.json"){ // Main loading
        // Load bundled content.json
        val bundled = loadBundled(bundledAssetName)
        // If no bundled JSON then app cannot run
        if(bundled == null){
            _state.value = ContentState.Error("No content found")
            return
        }

        val remoteUrl = bundled.contentUrl

        // Fetch fresh content from network (if url provided)
        if(!remoteUrl.isNullOrBlank()){ // Run only if remoteUrl is defined
            val result =  runCatching {
                contentApi.fetch(remoteUrl)
            }
            result.onSuccess {
                fresh ->
                val freshFull = contentOverride(fresh) // Remote JSON receives room number and download link from bundled
                _state.value = ContentState.Ready(freshFull) // Run with fresh content
                return

            }.onFailure {
                    // Fallback to bundled content but notify with warning
                    _state.value = ContentState.Ready(bundled,
                        "Showing offline content - unable to fetch fresh updates")

            }
        }else{
            // No remote source defined so use bundled without warning
            _state.value = ContentState.Ready(bundled)
        }

    }
}


