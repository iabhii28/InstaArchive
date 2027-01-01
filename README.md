# Insta Archive (v2.1)

By **Abhii** ([@iabhii28](https://github.com/iabhii28))

A clean monochrome Material 3 app for managing, comparing, merging, analysing, and converting backup and mapping files directly on your device.

## Features

### Home
- **Improve Backup Size** — Enrich numeric backup files with real flag and universe names.
- **Compare Backup** — Diff two backup files side-by-side.
- **Merge Backup** — Combine multiple backup files.
- **JSON Creator** — Create, edit, and save JSON files.
- **Flag Analyser** — Resolve flag names using the cached latest mapping file and group them into categories like Meta AI, Feed, Store & Shopping, Stories, Reels, and more.
- **Compare Mapping** — Compare any two mapping files (accepts any filename).

### Convert
- **iBackup to JSON** / **JSON to iBackup**
- **JSON to ZIP** / **ZIP to JSON**
- **Eclipse 2 Converter** — Auto-detects format and auto-fits within Eclipse 2 limits.

### Settings
- **Appearance** — Dark (AMOLED) & Light monochrome themes, plus language selector (**English**, **Português (Brasil)**, **Español**, **Türkçe**, **Français**).
- **Behaviour** — Safety & cache controls.
- **Notification** — In-app alert preferences.
- **OTA Updates** — Check for app updates via `update.json`.
- **About** — Developer profile (Abhii), Credits (Instafel, InstaPrime, Eclipse 2), Contributors, Donate Us, Telegram, and Source Code.

## Assets Layout
- `app/src/main/assets/developer/abhii.jpg` — Developer profile picture
- `app/src/main/assets/resources/app-config.json` — App links, developer profile, and credits
- `app/src/main/assets/resources/contributors.json` — Contributors list
- `app/src/main/assets/resources/languages/` — Localization packs (`en`, `pt-BR`, `es`, `tr`, `fr`)
- `app/src/main/assets/changelog.md` — App changelog

## Build
```bash
./gradlew assembleDebug
```

A GitHub Actions workflow is included at `.github/workflows/build.yml` to build and publish the Android debug APK artifact automatically.

## Contributing
See [CONTRIBUTING.md](CONTRIBUTING.md).

## License
[Apache License 2.0](LICENSE). Bundled fonts and icons are listed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
