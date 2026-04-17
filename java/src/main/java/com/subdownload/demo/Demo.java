package com.subdownload.demo;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.subdownload.sdk.SubDownloadClient;
import com.subdownload.sdk.SubDownloadClient.SubDownloadException;

public class Demo {

    public static void main(String[] args) {
        String apiKey = System.getenv("SUBDOWNLOAD_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.err.println("Set SUBDOWNLOAD_API_KEY environment variable");
            System.exit(1);
        }

        var client = new SubDownloadClient(apiKey);

        try {
            JsonObject result = client.fetchTranscript("dQw4w9WgXcQ", "en");
            JsonObject data = result.getAsJsonObject("data");
            JsonObject meta = data.getAsJsonObject("meta");

            System.out.println("Title:    " + meta.get("title").getAsString());
            System.out.println("Author:   " + meta.get("author").getAsString());
            System.out.println("Language: " + data.get("language").getAsString());
            System.out.println("Credits:  used=" + result.get("credits_used") +
                    ", remaining=" + result.get("credits_remaining"));

            JsonArray segments = data.getAsJsonArray("segments");
            System.out.println("\nTranscript (" + segments.size() + " segments, first 5):");
            for (int i = 0; i < Math.min(5, segments.size()); i++) {
                JsonObject seg = segments.get(i).getAsJsonObject();
                System.out.printf("  [%.1fs] %s%n",
                        seg.get("start").getAsDouble(), seg.get("text").getAsString());
            }

            JsonArray tracks = data.getAsJsonArray("available_tracks");
            System.out.println("\nAvailable languages:");
            for (var el : tracks) {
                JsonObject t = el.getAsJsonObject();
                String gen = t.get("is_generated").getAsBoolean() ? " (auto)" : "";
                System.out.printf("  - %s (%s)%s%n",
                        t.get("language").getAsString(), t.get("language_code").getAsString(), gen);
            }

        } catch (SubDownloadException e) {
            System.err.println("API Error [" + e.getCode() + "]: " + e.getMessage());
        }
    }
}
