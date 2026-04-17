package com.subdownload.sdk;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Java SDK client for the SubDownload YouTube Transcript API.
 * Requires Java 11+.
 */
public class SubDownloadClient {

    private static final String DEFAULT_BASE_URL = "https://api.subdownload.com";

    private final String apiKey;
    private final String baseUrl;
    private final HttpClient httpClient;
    private final Gson gson;

    public SubDownloadClient(String apiKey) {
        this(apiKey, DEFAULT_BASE_URL);
    }

    public SubDownloadClient(String apiKey, String baseUrl) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("API key must not be empty");
        }
        this.apiKey = apiKey;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.gson = new Gson();
    }

    /**
     * Fetch transcript for a YouTube video.
     *
     * @param videoId  YouTube video ID (required if videoUrl is null)
     * @param lang     language code, e.g. "en" (optional)
     * @param videoUrl full YouTube URL (optional, alternative to videoId)
     */
    public JsonObject fetchTranscript(String videoId, String lang, String videoUrl) throws SubDownloadException {
        Map<String, String> params = new LinkedHashMap<>();
        if (videoId != null) params.put("video_id", videoId);
        if (lang != null) params.put("lang", lang);
        if (videoUrl != null) params.put("video_url", videoUrl);
        return get("/v1/youtube/transcript", params);
    }

    /** Shorthand: fetch transcript by video ID with optional language. */
    public JsonObject fetchTranscript(String videoId, String lang) throws SubDownloadException {
        return fetchTranscript(videoId, lang, null);
    }

    private JsonObject get(String path, Map<String, String> params) throws SubDownloadException {
        String url = baseUrl + path;
        if (params != null && !params.isEmpty()) {
            url += "?" + encodeParams(params);
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("X-API-Key", apiKey)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new SubDownloadException("NETWORK_ERROR", "Request failed: " + e.getMessage(), 0, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SubDownloadException("INTERRUPTED", "Request interrupted", 0, e);
        }

        String body = response.body();
        int status = response.statusCode();

        JsonObject json;
        try {
            json = gson.fromJson(body, JsonObject.class);
        } catch (Exception e) {
            throw new SubDownloadException("PARSE_ERROR",
                    "Failed to parse response (HTTP " + status + ")", status, e);
        }

        if (status < 200 || status >= 300) {
            String code = "HTTP_" + status;
            String message = "HTTP " + status;
            JsonElement errorEl = json.get("error");
            if (errorEl != null && errorEl.isJsonObject()) {
                JsonObject err = errorEl.getAsJsonObject();
                if (err.has("code")) code = err.get("code").getAsString();
                if (err.has("message")) message = err.get("message").getAsString();
            }
            throw new SubDownloadException(code, message, status);
        }

        return json;
    }

    private static String encodeParams(Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (sb.length() > 0) sb.append('&');
            sb.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
            sb.append('=');
            sb.append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
        }
        return sb.toString();
    }

    public static class SubDownloadException extends Exception {
        private final String code;
        private final int httpStatus;

        public SubDownloadException(String code, String message, int httpStatus) {
            super(message);
            this.code = code;
            this.httpStatus = httpStatus;
        }

        public SubDownloadException(String code, String message, int httpStatus, Throwable cause) {
            super(message, cause);
            this.code = code;
            this.httpStatus = httpStatus;
        }

        public String getCode() { return code; }
        public int getHttpStatus() { return httpStatus; }
    }
}
