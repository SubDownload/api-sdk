# SubDownload API SDK

[SubDownload](https://subdownload.com?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API) YouTube 字幕 API 官方 SDK。

**[API 文档](https://api.subdownload.com/docs/api?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API)** | **[获取 API Key](https://subdownload.com/dashboard?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API)**

[English](./README.md) | [日本語](./README.ja.md)

## 可用 SDK

| 语言 | 目录 | 环境要求 |
|------|------|---------|
| [Python](./python/) | `python/` | Python 3.7+, requests |
| [JavaScript](./javascript/) | `javascript/` | Node.js 18+（原生 fetch） |
| [Go](./go/) | `go/` | Go 1.21+（零依赖） |
| [Java](./java/) | `java/` | Java 11+, Gson |
| [Kotlin](./kotlin/) | `kotlin/` | Kotlin 1.9+, Gson |
| [Rust](./rust/) | `rust/` | reqwest, serde |

## 快速开始

### 1. 获取 API Key

在 [subdownload.com](https://subdownload.com?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API) 注册账号，从控制台获取 API Key（以 `sk_live_` 开头）。

### 2. 获取字幕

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

获取 YouTube 视频字幕。每次请求消耗 1 credit。

**认证方式:** `X-API-Key: sk_live_...` 或 `Authorization: Bearer sk_live_...`

**参数:**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `video_id` | string | * | YouTube 视频 ID（如 `dQw4w9WgXcQ`） |
| `video_url` | string | * | 完整 YouTube URL（与 `video_id` 二选一） |
| `lang` | string | 否 | 语言代码（如 `en`、`zh`、`en,zh`） |

\* `video_id` 和 `video_url` 二选一。

**响应:**

```json
{
  "data": {
    "video_id": "dQw4w9WgXcQ",
    "video_url": "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
    "language": "en",
    "segments": [
      { "text": "...", "start": 1.4, "duration": 3.2 }
    ],
    "text": "完整字幕文本...",
    "available_tracks": [
      { "language": "English", "language_code": "en", "is_generated": false }
    ],
    "meta": {
      "title": "视频标题",
      "author": "频道名称",
      "channel_id": "UCxxx",
      "thumbnail": "https://..."
    }
  },
  "credits_used": 1,
  "credits_remaining": 999
}
```

完整 API 文档: [api.subdownload.com/docs/api](https://api.subdownload.com/docs/api?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API)

## 许可证

MIT
