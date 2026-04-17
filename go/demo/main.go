package main

import (
	"fmt"
	"log"
	"os"

	subdownload "github.com/subdownload/sdk-go"
)

func main() {
	apiKey := os.Getenv("SUBDOWNLOAD_API_KEY")
	if apiKey == "" {
		log.Fatal("SUBDOWNLOAD_API_KEY environment variable is required")
	}

	client := subdownload.NewClient(apiKey)

	resp, err := client.Transcript("dQw4w9WgXcQ", &subdownload.TranscriptOptions{Lang: "en"})
	if err != nil {
		log.Fatal(err)
	}

	fmt.Printf("Title:    %s\n", resp.Data.Meta.Title)
	fmt.Printf("Author:   %s\n", resp.Data.Meta.Author)
	fmt.Printf("Language: %s\n", resp.Data.Language)
	fmt.Printf("Credits:  used=%d, remaining=%d\n", resp.CreditsUsed, resp.CreditsRemaining)

	fmt.Printf("\nTranscript (%d segments, first 5):\n", len(resp.Data.Segments))
	for i, seg := range resp.Data.Segments {
		if i >= 5 {
			break
		}
		fmt.Printf("  [%.1fs] %s\n", seg.Start, seg.Text)
	}

	fmt.Printf("\nAvailable languages:\n")
	for _, t := range resp.Data.AvailableTracks {
		gen := ""
		if t.IsGenerated {
			gen = " (auto)"
		}
		fmt.Printf("  - %s (%s)%s\n", t.Language, t.LanguageCode, gen)
	}
}
