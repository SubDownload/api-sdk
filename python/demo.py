"""Demo: fetch a YouTube transcript using SubDownload SDK.

Usage:
    export SUBDOWNLOAD_API_KEY=sk_live_...
    python demo.py
"""

import os
from subdownload import SubDownload, SubDownloadError

api_key = os.environ.get("SUBDOWNLOAD_API_KEY", "")
if not api_key:
    print("Set SUBDOWNLOAD_API_KEY env var first")
    exit(1)

client = SubDownload(api_key)

try:
    result = client.get_transcript(video_id="dQw4w9WgXcQ", lang="en")

    data = result.get("data", result)
    meta = data.get("meta", {})
    segments = data.get("segments", [])

    print(f"Title:    {meta.get('title')}")
    print(f"Author:   {meta.get('author')}")
    print(f"Language: {data.get('language')}")
    print(f"Credits:  used={result.get('credits_used')}, remaining={result.get('credits_remaining')}")

    print(f"\nTranscript ({len(segments)} segments, first 5):")
    for seg in segments[:5]:
        print(f"  [{seg['start']:.1f}s] {seg['text']}")

    print(f"\nAvailable languages:")
    for track in data.get("available_tracks", []):
        gen = " (auto)" if track.get("is_generated") else ""
        print(f"  - {track['language']} ({track['language_code']}){gen}")

except SubDownloadError as e:
    print(f"API Error [{e.code}]: {e.message}")
