import { SubDownload, SubDownloadError } from "./subdownload.js";

const apiKey = process.env.SUBDOWNLOAD_API_KEY;
if (!apiKey) {
  console.error("Set SUBDOWNLOAD_API_KEY env var first");
  process.exit(1);
}

const client = new SubDownload(apiKey);

try {
  const result = await client.getTranscript({ videoId: "dQw4w9WgXcQ", lang: "en" });

  const { meta, segments, language, available_tracks } = result.data;

  console.log(`Title:    ${meta?.title}`);
  console.log(`Author:   ${meta?.author}`);
  console.log(`Language: ${language}`);
  console.log(`Credits:  used=${result.credits_used}, remaining=${result.credits_remaining}`);

  console.log(`\nTranscript (${segments?.length} segments, first 5):`);
  segments?.slice(0, 5).forEach((seg) => {
    console.log(`  [${seg.start.toFixed(1)}s] ${seg.text}`);
  });

  console.log(`\nAvailable languages:`);
  available_tracks?.forEach((t) => {
    console.log(`  - ${t.language} (${t.language_code})${t.is_generated ? " (auto)" : ""}`);
  });
} catch (err) {
  if (err instanceof SubDownloadError) {
    console.error(`API Error [${err.code}]: ${err.message}`);
  } else {
    console.error(err);
  }
  process.exit(1);
}
