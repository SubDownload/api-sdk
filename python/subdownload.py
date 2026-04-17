"""SubDownload API SDK - YouTube Transcript Fetcher"""

import requests


class SubDownloadError(Exception):
    def __init__(self, code, message, status_code=None):
        self.code = code
        self.message = message
        self.status_code = status_code
        super().__init__(f"[{code}] {message}")


class SubDownload:
    """Client for the SubDownload YouTube Transcript API.

    Args:
        api_key: API key (starts with sk_live_) or bearer token.
        base_url: API base URL. Defaults to https://api.subdownload.com.
        timeout: Request timeout in seconds. Defaults to 30.
    """

    def __init__(self, api_key, base_url="https://api.subdownload.com", timeout=30):
        self.base_url = base_url.rstrip("/")
        self.timeout = timeout
        self._session = requests.Session()

        if api_key.startswith("sk_live_"):
            self._session.headers["X-API-Key"] = api_key
        else:
            self._session.headers["Authorization"] = f"Bearer {api_key}"

    def get_transcript(self, video_id=None, video_url=None, lang=None):
        """Fetch YouTube video transcript.

        Args:
            video_id: YouTube video ID (e.g. "dQw4w9WgXcQ")
            video_url: Full YouTube URL (alternative to video_id)
            lang: Language code (e.g. "en", "zh", "en,zh")

        Returns:
            dict with: data (video_id, video_url, language, segments, text,
            available_tracks, meta), credits_used, credits_remaining
        """
        if not video_id and not video_url:
            raise ValueError("video_id or video_url is required")

        params = {}
        if video_id:
            params["video_id"] = video_id
        if video_url:
            params["video_url"] = video_url
        if lang:
            params["lang"] = lang

        resp = self._session.get(
            f"{self.base_url}/v1/youtube/transcript",
            params=params,
            timeout=self.timeout,
        )
        body = resp.json()

        if "error" in body:
            err = body["error"]
            raise SubDownloadError(
                code=err.get("code", "UNKNOWN"),
                message=err.get("message", "Unknown error"),
                status_code=resp.status_code,
            )

        resp.raise_for_status()
        return body
