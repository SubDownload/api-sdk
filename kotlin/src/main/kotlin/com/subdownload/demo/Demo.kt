package com.subdownload.demo

import com.subdownload.sdk.SubDownloadClient
import com.subdownload.sdk.SubDownloadException

fun main() {
    val apiKey = System.getenv("SUBDOWNLOAD_API_KEY")
        ?: error("Set SUBDOWNLOAD_API_KEY environment variable")

    val client = SubDownloadClient(apiKey)

    try {
        val resp = client.fetchTranscript(videoId = "dQw4w9WgXcQ", lang = "en")

        println("Title:    ${resp.data.meta.title}")
        println("Author:   ${resp.data.meta.author}")
        println("Language: ${resp.data.language}")
        println("Credits:  used=${resp.creditsUsed}, remaining=${resp.creditsRemaining}")

        println("\nTranscript (${resp.data.segments.size} segments, first 5):")
        resp.data.segments.take(5).forEach { seg ->
            println("  [${seg.start}s] ${seg.text}")
        }

        println("\nAvailable languages:")
        resp.data.availableTracks.forEach { track ->
            val gen = if (track.isGenerated) " (auto)" else ""
            println("  - ${track.language} (${track.languageCode})$gen")
        }
    } catch (e: SubDownloadException) {
        println("API Error [${e.code}]: ${e.message}")
    }
}
