# SubDownload Python SDK

Fetch YouTube transcripts via the [SubDownload API](https://api.subdownload.com/docs/api?utm_source=gthb_api_z3m3w5&utm_medium=code&utm_campaign=API).

## Install

```bash
pip install requests
```

## Usage

```python
from subdownload import SubDownload

client = SubDownload("sk_live_your_api_key")

# By video ID
result = client.get_transcript(video_id="dQw4w9WgXcQ", lang="en")

# By URL
result = client.get_transcript(video_url="https://youtube.com/watch?v=dQw4w9WgXcQ")

# Access transcript
for seg in result["data"]["segments"]:
    print(f"[{seg['start']:.1f}s] {seg['text']}")

# Full text
print(result["data"]["text"])
```

## Demo

```bash
SUBDOWNLOAD_API_KEY=sk_live_xxx python demo.py
```
