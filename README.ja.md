# SubDownload API SDK

[SubDownload](https://subdownload.com?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API) YouTube 字幕 API 公式 SDK。

**[API ドキュメント](https://api.subdownload.com/docs/api?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API)** | **[API Key を取得](https://subdownload.com/dashboard?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API)**

[English](./README.md) | [中文](./README.zh.md)

## 利用可能な SDK

| 言語 | ディレクトリ | 要件 |
|------|-------------|------|
| [Python](./python/) | `python/` | Python 3.7+, requests |
| [JavaScript](./javascript/) | `javascript/` | Node.js 18+（ネイティブ fetch） |
| [Go](./go/) | `go/` | Go 1.21+（依存関係なし） |
| [Java](./java/) | `java/` | Java 11+, Gson |
| [Kotlin](./kotlin/) | `kotlin/` | Kotlin 1.9+, Gson |
| [Rust](./rust/) | `rust/` | reqwest, serde |

## クイックスタート

### 1. API Key を取得

[subdownload.com](https://subdownload.com?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API) でアカウントを作成し、ダッシュボードから API Key（`sk_live_` で始まる）を取得してください。

### 2. 字幕を取得

**Python**

```python
from subdownload import SubDownload

client = SubDownload("sk_live_your_api_key")
result = client.get_transcript(video_id="dQw4w9WgXcQ", lang="en")

for seg in result["data"]["segments"]:
    print(f"[{seg['start']:.1f}s] {seg['text']}")
```

**JavaScript**

```js
import { SubDownload } from "./subdownload.js";

const client = new SubDownload("sk_live_your_api_key");
const result = await client.getTranscript({ videoId: "dQw4w9WgXcQ", lang: "en" });

result.data.segments.forEach((seg) => {
  console.log(`[${seg.start}s] ${seg.text}`);
});
```

**Go**

```go
client := subdownload.NewClient("sk_live_your_api_key")
resp, _ := client.Transcript("dQw4w9WgXcQ", &subdownload.TranscriptOptions{Lang: "en"})
fmt.Println(resp.Data.Text)
```

**Java**

```java
var client = new SubDownloadClient("sk_live_your_api_key");
var result = client.fetchTranscript("dQw4w9WgXcQ", "en");
System.out.println(result.getAsJsonObject("data").get("text").getAsString());
```

**Kotlin**

```kotlin
val client = SubDownloadClient("sk_live_your_api_key")
val result = client.fetchTranscript(videoId = "dQw4w9WgXcQ", lang = "en")
println(result.data.text)
```

**Rust**

```rust
let client = SubDownloadClient::new("sk_live_your_api_key");
let resp = client.fetch_transcript(Some("dQw4w9WgXcQ"), None, Some("en"))?;
println!("{}", resp.data.text);
```

## API

### `GET /v1/youtube/transcript`

YouTube 動画の字幕を取得します。リクエストごとに 1 credit を消費します。

**認証:** `X-API-Key: sk_live_...` または `Authorization: Bearer sk_live_...`

**パラメータ:**

| パラメータ | 型 | 必須 | 説明 |
|-----------|------|------|------|
| `video_id` | string | * | YouTube 動画 ID（例: `dQw4w9WgXcQ`） |
| `video_url` | string | * | YouTube URL（`video_id` の代替） |
| `lang` | string | いいえ | 言語コード（例: `en`、`ja`、`en,ja`） |

\* `video_id` または `video_url` のいずれかを指定。

**レスポンス:**

```json
{
  "data": {
    "video_id": "dQw4w9WgXcQ",
    "video_url": "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
    "language": "en",
    "segments": [
      { "text": "...", "start": 1.4, "duration": 3.2 }
    ],
    "text": "字幕全文...",
    "available_tracks": [
      { "language": "English", "language_code": "en", "is_generated": false }
    ],
    "meta": {
      "title": "動画タイトル",
      "author": "チャンネル名",
      "channel_id": "UCxxx",
      "thumbnail": "https://..."
    }
  },
  "credits_used": 1,
  "credits_remaining": 999
}
```

API ドキュメント: [api.subdownload.com/docs/api](https://api.subdownload.com/docs/api?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API)

## ライセンス

MIT
