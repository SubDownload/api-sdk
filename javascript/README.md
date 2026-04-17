# SubDownload JavaScript SDK

Fetch YouTube transcripts via the [SubDownload API](https://api.subdownload.com/docs/api?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API). Zero dependencies, Node 18+.

## Usage

```js
import { SubDownload } from "./subdownload.js";

const client = new SubDownload("sk_live_your_api_key");

// By video ID
const result = await client.getTranscript({ videoId: "dQw4w9WgXcQ", lang: "en" });

// By URL
const result2 = await client.getTranscript({ videoUrl: "https://youtube.com/watch?v=dQw4w9WgXcQ" });

// Access transcript
result.data.segments.forEach((seg) => {
  console.log(`[${seg.start}s] ${seg.text}`);
});
```

## Demo

```bash
SUBDOWNLOAD_API_KEY=sk_live_xxx node demo.mjs
```
