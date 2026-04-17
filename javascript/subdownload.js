/**
 * SubDownload API SDK - YouTube Transcript Fetcher
 * Node 18+ (uses native fetch)
 */

class SubDownloadError extends Error {
  constructor(code, message, status) {
    super(`[${code}] ${message}`);
    this.name = "SubDownloadError";
    this.code = code;
    this.status = status;
  }
}

class SubDownload {
  /**
   * @param {string} apiKey - API key (sk_live_...) or bearer token
   * @param {object} [options]
   * @param {string} [options.baseUrl] - Override base URL
   */
  constructor(apiKey, options = {}) {
    if (!apiKey) throw new Error("API key is required");
    this.baseUrl = (options.baseUrl || "https://api.subdownload.com").replace(/\/+$/, "");
    this.headers = apiKey.startsWith("sk_live_")
      ? { "X-API-Key": apiKey }
      : { Authorization: `Bearer ${apiKey}` };
  }

  /**
   * Fetch transcript for a YouTube video.
   * @param {object} params
   * @param {string} [params.videoId] - YouTube video ID
   * @param {string} [params.videoUrl] - YouTube video URL (alternative to videoId)
   * @param {string} [params.lang] - Language code (e.g. "en", "zh", "en,zh")
   * @returns {Promise<object>}
   */
  async getTranscript({ videoId, videoUrl, lang } = {}) {
    if (!videoId && !videoUrl) throw new Error("videoId or videoUrl is required");

    const params = new URLSearchParams();
    if (videoId) params.set("video_id", videoId);
    if (videoUrl) params.set("video_url", videoUrl);
    if (lang) params.set("lang", lang);

    const res = await fetch(`${this.baseUrl}/v1/youtube/transcript?${params}`, {
      headers: this.headers,
    });
    const body = await res.json();

    if (!res.ok || body.error) {
      const err = body.error || {};
      throw new SubDownloadError(
        err.code || "UNKNOWN_ERROR",
        err.message || `HTTP ${res.status}`,
        res.status
      );
    }
    return body;
  }
}

module.exports = { SubDownload, SubDownloadError };
