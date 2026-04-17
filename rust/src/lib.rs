use reqwest::blocking::Client;
use serde::{Deserialize, Serialize};

// ---------------------------------------------------------------------------
// Error types
// ---------------------------------------------------------------------------

#[derive(Debug, Deserialize)]
struct ApiErrorEnvelope {
    error: ApiErrorBody,
}

#[derive(Debug, Deserialize)]
struct ApiErrorBody {
    code: String,
    message: String,
}

#[derive(Debug, thiserror::Error)]
pub enum Error {
    #[error("API error ({code}): {message}")]
    Api { code: String, message: String },

    #[error("HTTP request failed: {0}")]
    Http(#[from] reqwest::Error),

    #[error("Failed to parse response: {0}")]
    Parse(#[from] serde_json::Error),
}

pub type Result<T> = std::result::Result<T, Error>;

// ---------------------------------------------------------------------------
// Response models
// ---------------------------------------------------------------------------

#[derive(Debug, Deserialize, Serialize)]
pub struct TranscriptResponse {
    pub data: TranscriptData,
    pub credits_used: i64,
    pub credits_remaining: i64,
}

#[derive(Debug, Deserialize, Serialize)]
pub struct TranscriptData {
    pub video_id: String,
    pub video_url: String,
    pub language: String,
    pub segments: Vec<Segment>,
    pub text: String,
    pub available_tracks: Vec<Track>,
    pub meta: VideoMeta,
}

#[derive(Debug, Deserialize, Serialize)]
pub struct Segment {
    pub text: String,
    pub start: f64,
    pub duration: f64,
}

#[derive(Debug, Deserialize, Serialize)]
pub struct Track {
    pub language: String,
    pub language_code: String,
    pub is_generated: bool,
}

#[derive(Debug, Deserialize, Serialize)]
pub struct VideoMeta {
    pub title: String,
    pub author: String,
    pub channel_id: String,
    pub thumbnail: String,
}

// ---------------------------------------------------------------------------
// Client
// ---------------------------------------------------------------------------

pub struct SubDownloadClient {
    base_url: String,
    api_key: String,
    http: Client,
}

impl SubDownloadClient {
    /// Create a new client with the given API key.
    pub fn new(api_key: impl Into<String>) -> Self {
        Self {
            base_url: "https://api.subdownload.com".to_string(),
            api_key: api_key.into(),
            http: Client::new(),
        }
    }

    /// Create a new client with a custom base URL.
    pub fn with_base_url(api_key: impl Into<String>, base_url: impl Into<String>) -> Self {
        Self {
            base_url: base_url.into(),
            api_key: api_key.into(),
            http: Client::new(),
        }
    }

    /// Fetch a transcript for a YouTube video.
    ///
    /// Provide either `video_id` or `video_url`. `lang` is optional.
    pub fn fetch_transcript(
        &self,
        video_id: Option<&str>,
        video_url: Option<&str>,
        lang: Option<&str>,
    ) -> Result<TranscriptResponse> {
        let mut params: Vec<(&str, &str)> = Vec::new();
        if let Some(v) = video_id {
            params.push(("video_id", v));
        }
        if let Some(v) = video_url {
            params.push(("video_url", v));
        }
        if let Some(v) = lang {
            params.push(("lang", v));
        }

        let url = format!("{}/v1/youtube/transcript", self.base_url);
        let resp = self
            .http
            .get(&url)
            .header("X-API-Key", &self.api_key)
            .query(&params)
            .send()?;

        let status = resp.status();
        let body: serde_json::Value = resp.json()?;

        if !status.is_success() {
            if let Ok(envelope) = serde_json::from_value::<ApiErrorEnvelope>(body.clone()) {
                return Err(Error::Api {
                    code: envelope.error.code,
                    message: envelope.error.message,
                });
            }
            return Err(Error::Api {
                code: status.as_str().to_string(),
                message: body.to_string(),
            });
        }

        Ok(serde_json::from_value(body)?)
    }
}
