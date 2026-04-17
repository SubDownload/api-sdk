// Package subdownload provides a Go client for the SubDownload YouTube Transcript API.
package subdownload

import (
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"net/url"
	"time"
)

const DefaultBaseURL = "https://api.subdownload.com"

// Client is the SubDownload API client.
type Client struct {
	APIKey     string
	BaseURL    string
	HTTPClient *http.Client
}

// NewClient creates a new API client with the given API key.
func NewClient(apiKey string) *Client {
	return &Client{
		APIKey:  apiKey,
		BaseURL: DefaultBaseURL,
		HTTPClient: &http.Client{
			Timeout: 30 * time.Second,
		},
	}
}

// APIError represents an error returned by the API.
type APIError struct {
	Code    string `json:"code"`
	Message string `json:"message"`
}

func (e *APIError) Error() string {
	return fmt.Sprintf("subdownload: %s: %s", e.Code, e.Message)
}

type apiErrorEnvelope struct {
	Error APIError `json:"error"`
}

// TranscriptResponse is the response from GET /v1/youtube/transcript.
type TranscriptResponse struct {
	Data             TranscriptData `json:"data"`
	CreditsUsed      int            `json:"credits_used"`
	CreditsRemaining int            `json:"credits_remaining"`
}

type TranscriptData struct {
	VideoID         string          `json:"video_id"`
	VideoURL        string          `json:"video_url"`
	Language        string          `json:"language"`
	Segments        []Segment       `json:"segments"`
	Text            string          `json:"text"`
	AvailableTracks []LanguageTrack `json:"available_tracks"`
	Meta            VideoMeta       `json:"meta"`
}

type Segment struct {
	Text     string  `json:"text"`
	Start    float64 `json:"start"`
	Duration float64 `json:"duration"`
}

type LanguageTrack struct {
	Language     string `json:"language"`
	LanguageCode string `json:"language_code"`
	IsGenerated  bool   `json:"is_generated"`
}

type VideoMeta struct {
	Title     string `json:"title"`
	Author    string `json:"author"`
	ChannelID string `json:"channel_id"`
	Thumbnail string `json:"thumbnail"`
}

// TranscriptOptions are optional parameters for fetching a transcript.
type TranscriptOptions struct {
	Lang     string // Language code, e.g. "en"
	VideoURL string // Alternative to videoID
}

// Transcript fetches the transcript for a YouTube video.
// Provide either videoID or opts.VideoURL.
func (c *Client) Transcript(videoID string, opts *TranscriptOptions) (*TranscriptResponse, error) {
	params := url.Values{}
	if videoID != "" {
		params.Set("video_id", videoID)
	}
	if opts != nil {
		if opts.Lang != "" {
			params.Set("lang", opts.Lang)
		}
		if opts.VideoURL != "" {
			params.Set("video_url", opts.VideoURL)
		}
	}

	u := c.BaseURL + "/v1/youtube/transcript"
	if len(params) > 0 {
		u += "?" + params.Encode()
	}

	req, err := http.NewRequest(http.MethodGet, u, nil)
	if err != nil {
		return nil, fmt.Errorf("subdownload: build request: %w", err)
	}
	req.Header.Set("X-API-Key", c.APIKey)

	resp, err := c.HTTPClient.Do(req)
	if err != nil {
		return nil, fmt.Errorf("subdownload: request failed: %w", err)
	}
	defer resp.Body.Close()

	body, err := io.ReadAll(resp.Body)
	if err != nil {
		return nil, fmt.Errorf("subdownload: read body: %w", err)
	}

	if resp.StatusCode >= 400 {
		var envelope apiErrorEnvelope
		if json.Unmarshal(body, &envelope) == nil && envelope.Error.Code != "" {
			return nil, &envelope.Error
		}
		return nil, fmt.Errorf("subdownload: HTTP %d: %s", resp.StatusCode, string(body))
	}

	var result TranscriptResponse
	if err := json.Unmarshal(body, &result); err != nil {
		return nil, fmt.Errorf("subdownload: decode response: %w", err)
	}
	return &result, nil
}
