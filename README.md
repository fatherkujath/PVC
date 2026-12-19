# Pine Valley Church — Apps & Website

iOS (Swift) and Android (Kotlin) apps for Pine Valley Church, exported from the Rork project, plus the redesigned website.

- `ios/` — SwiftUI app (open `PineValleyChurchApp.xcodeproj`)
- `android/` — Jetpack Compose app (open the `android/` folder in Android Studio / build with `./gradlew`)
- `website/` — Vite + React site (`cd website && npm install && npm run dev`, serves on port 5180)

## Configuration
No secrets are committed. Both apps read public/project env vars through a
generated `Config` (values are empty placeholders in source and are injected
at build time by Rork). See `.env.example` for the variable names you will
need to supply in your own environment: church Supabase project, YouTube API,
Planning Center, API.Bible, and the Rork toolkit URL/key.

## Notes
- Sermon Notes read the church's published `sermon_notes` Supabase table.
- Giving is handled by Overflow embeds (no in-app purchase).
