package com.subdownload.sdk

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

// ── Exception ───────────────────────────────────────────────────────────────

class SubDownloadException(
    val code: String,
    override val message: String,
    val statusCode: Int = 0
) : RuntimeException("[$code] $message")

// ── Response models ─────────────────────────────────────────────────────────

data class TranscriptResponse(
    val data: TranscriptData,
    @SerializedName("credits_used") val creditsUsed: Int,
    @SerializedName("credits_remaining") val creditsRemaining: Int
)

data class TranscriptData(
    @SerializedName("video_id") val videoId: String,
    @SerializedName("video_url") val videoUrl: String,
    val language: String,
    val segments: List<Segment>,
    val text: String,
    @SerializedName("available_tracks") val availableTracks: List<Track>,
    val meta: VideoMeta
)

data class Segment(
    val text: String,
    val start: Double,
    val duration: Double
)

data class Track(
    val language: String,
    @SerializedName("language_code") val languageCode: String,
    @SerializedName("is_generated") val isGenerated: Boolean
)

data class VideoMeta(
    val title: String,
    val author: String,
    @SerializedName("channel_id") val channelId: String,
    val thumbnail: String
)

// ── Client ──────────────────────────────────────────────────────────────────

class SubDownloadClient(
    private val apiKey: String,
    private val baseUrl: String = "https://api.subdownload.com"
) {
    private val httpClient: HttpClient = HttpClient.newHttpClient()
    private val gson = Gson()

    /**
     * Fetch transcript for a YouTube video.
     * Pass either [videoId] or [videoUrl].
     */
    fun fetchTranscript(
        videoId: String? = null,
        videoUrl: String? = null,
        lang: String? = null
    ): TranscriptResponse {
        val params = mutableMapOf<String, String>()
        videoId?.let { params["video_id"] = it }
        videoUrl?.let { params["video_url"] = it }
        lang?.let { params["lang"] = it }
        return get("/v1/youtube/transcript", TranscriptResponse::class.java, params)
    }

    private fun <T> get(path: String, responseType: Class<T>, params: Map<String, String> = emptyMap()): T {
        val query = if (params.isNotEmpty()) {
            "?" + params.entries.joinToString("&") { (k, v) ->
                "${URLEncoder.encode(k, Charsets.UTF_8)}=${URLEncoder.encode(v, Charsets.UTF_8)}"
            }
        } else ""

        val requestBuilder = HttpRequest.newBuilder()
            .uri(URI.create("$baseUrl$path$query"))
            .header("Accept", "application/json")
            .GET()

        if (apiKey.startsWith("sk_live_")) {
            requestBuilder.header("X-API-Key", apiKey)
        } else {
            requestBuilder.header("Authorization", "Bearer $apiKey")
        }

        val response = httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString())
        val body = response.body()

        if (response.statusCode() !in 200..299) {
            try {
                val errObj = gson.fromJson(body, JsonObject::class.java)
                val err = errObj.getAsJsonObject("error")
                throw SubDownloadException(
                    code = err.get("code").asString,
                    message = err.get("message").asString,
                    statusCode = response.statusCode()
                )
            } catch (e: SubDownloadException) {
                throw e
            } catch (_: Exception) {
                throw SubDownloadException(
                    code = "HTTP_${response.statusCode()}",
                    message = body,
                    statusCode = response.statusCode()
                )
            }
        }

        return gson.fromJson(body, responseType)
    }
}
