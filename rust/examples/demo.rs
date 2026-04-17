use subdownload::SubDownloadClient;

fn main() {
    let api_key =
        std::env::var("SUBDOWNLOAD_API_KEY").expect("Set SUBDOWNLOAD_API_KEY environment variable");

    let client = SubDownloadClient::new(&api_key);

    match client.fetch_transcript(Some("dQw4w9WgXcQ"), None, Some("en")) {
        Ok(resp) => {
            let d = &resp.data;
            println!("Title:    {}", d.meta.title);
            println!("Author:   {}", d.meta.author);
            println!("Language: {}", d.language);
            println!(
                "Credits:  used={}, remaining={}",
                resp.credits_used, resp.credits_remaining
            );

            println!("\nTranscript ({} segments, first 5):", d.segments.len());
            for seg in d.segments.iter().take(5) {
                println!("  [{:.1}s] {}", seg.start, seg.text);
            }

            println!("\nAvailable languages:");
            for t in &d.available_tracks {
                let gen = if t.is_generated { " (auto)" } else { "" };
                println!("  - {} ({}){}", t.language, t.language_code, gen);
            }
        }
        Err(e) => eprintln!("Error: {e}"),
    }
}
