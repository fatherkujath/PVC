# Pine Valley Church — Apps & Website

iOS (Swift) and Android (Kotlin) apps exported from the Rork project, plus the pinevalleychurch.com website.

- `ios/` — SwiftUI app (open `PineValleyChurchApp.xcodeproj`)
- `android/` — Jetpack Compose app (open the `android/` folder in Android Studio / build with `./gradlew`)
- `web/` — pinevalleychurch.com website (Vite + React + TypeScript; `cd web && npm install && npm run dev`, serves on port 5180). See `web/README.md`.

## Configuration
No secrets are committed. Both apps read public/project env vars through a
generated `Config` (values are empty placeholders in source and are injected
at build time by Rork). See `.env.example` for the variable names you will
need to supply in your own environment: church Supabase project, YouTube API,
Planning Center, API.Bible, and the Rork toolkit URL/key.

## Notes
- Sermon Notes read the church's published `sermon_notes` Supabase table.
- Giving is handled by Overflow embeds (no in-app purchase).
