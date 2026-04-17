# SubDownload Go SDK

Fetch YouTube transcripts via the [SubDownload API](https://api.subdownload.com/docs/api?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API). Zero dependencies.

## Usage

```go
client := subdownload.NewClient("sk_live_...")

// By video ID
resp, err := client.Transcript("dQw4w9WgXcQ", &subdownload.TranscriptOptions{Lang: "en"})

// By URL
resp, err := client.Transcript("", &subdownload.TranscriptOptions{
    VideoURL: "https://youtube.com/watch?v=dQw4w9WgXcQ",
})

fmt.Println(resp.Data.Text)
```

## Demo

```bash
SUBDOWNLOAD_API_KEY=sk_live_xxx go run ./demo/
```
