# SubDownload Rust SDK

Fetch YouTube transcripts via the [SubDownload API](https://api.subdownload.com/docs/api?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API).

## Usage

```rust
use subdownload::SubDownloadClient;

fn main() -> subdownload::Result<()> {
    let client = SubDownloadClient::new("sk_live_...");

    // By video ID
    let resp = client.fetch_transcript(Some("dQw4w9WgXcQ"), None, Some("en"))?;
    println!("{}", resp.data.text);

    // By URL
    let resp = client.fetch_transcript(None, Some("https://youtube.com/watch?v=dQw4w9WgXcQ"), None)?;

    Ok(())
}
```

## Demo

```bash
SUBDOWNLOAD_API_KEY=sk_live_xxx cargo run --example demo
```
