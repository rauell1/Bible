package com.scripturepath.app.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

@Serializable
data class VerseItem(
    val verse: Int,
    val text: String
)

@Serializable
data class BibleApiResponse(
    val reference: String = "",
    @SerialName("translation_name") val translationName: String = "World English Bible",
    val verses: List<ApiVerse> = emptyList()
)

@Serializable
data class ApiVerse(
    @SerialName("book_name") val bookName: String = "",
    val chapter: Int = 1,
    val verse: Int = 1,
    val text: String = ""
)

class BibleApiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun fetchChapter(
        reference: String,
        translationCode: String = "web"
    ): Result<BibleApiResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(reference.trim(), "UTF-8")
            val trans = translationCode.lowercase().ifBlank { "web" }
            val url = "https://bible-api.com/$encoded?translation=$trans"
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}: Unable to fetch $reference")
                }
                val body = response.body?.string() ?: error("Empty response body")
                val parsed = json.decodeFromString<BibleApiResponse>(body)
                if (parsed.verses.isEmpty()) {
                    error("No verses returned for $reference")
                }
                parsed
            }
        }
    }
}
