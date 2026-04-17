# SubDownload Java SDK

Fetch YouTube transcripts via the [SubDownload API](https://api.subdownload.com). Java 11+.

## Usage

```java
var client = new SubDownloadClient("sk_live_...");

// By video ID
var result = client.fetchTranscript("dQw4w9WgXcQ", "en");
System.out.println(result.getAsJsonObject("data").get("text").getAsString());

// By URL
var result = client.fetchTranscript(null, "en", "https://youtube.com/watch?v=dQw4w9WgXcQ");
```

## Demo

```bash
export SUBDOWNLOAD_API_KEY=sk_live_...
mvn compile exec:java -Dexec.mainClass=com.subdownload.demo.Demo
```
