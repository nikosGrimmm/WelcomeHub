package com.example.welcomehub.data

import com.example.welcomehub.domain.models.ContentRoot
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json



class ContentApi(
    baseJson: Json = Json{ ignoreUnknownKeys = true // Ignore fields that are present in JSON but not in the data models
        isLenient = true} // Allow non strict JSON formats (like missing quotes)
){
    private val client = HttpClient(Android){ // Ktor HTTP client
        install(ContentNegotiation){
            json(baseJson) // Use the defined JSON parser for the JSON responses
        }
    }

    // GET request from given remote JSON Url and return response into ContentRoot
    suspend fun fetch(url: String): ContentRoot = client.get(url).body()
}


