# SubDownload Kotlin SDK

Fetch YouTube transcripts via the [SubDownload API](https://api.subdownload.com/docs/api?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API).

## Usage

```kotlin
val client = SubDownloadClient("sk_live_your_api_key")

// By video ID
val result = client.fetchTranscript(videoId = "dQw4w9WgXcQ", lang = "en")
println(result.data.meta.title)
result.data.segments.forEach { println("[${it.start}s] ${it.text}") }

// By URL
val result2 = client.fetchTranscript(videoUrl = "https://youtube.com/watch?v=dQw4w9WgXcQ")
```

## Demo

```bash
SUBDOWNLOAD_API_KEY=sk_live_xxx ./gradlew run
```
