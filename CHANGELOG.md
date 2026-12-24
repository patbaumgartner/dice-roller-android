# Changelog

All notable changes are documented here. The project follows [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## Unreleased

### Fixed

- Die numerals now render with the bundled Manrope SemiBold weight instead of
  the platform font (Bold is not bundled with Manrope)
- DieFace semantics now mergeDescendants to prevent double-announcement in
  NUMBERS display mode for accessibility services
- Removed unused `GraphiteLight` color from the theme
- Removed unused `createdAt` field from `DicePreset` and unused
  `lockedIndices` from `RollEntry` (tests-only field)
- Removed unused `_isRolling` state flow from `RollerViewModel`
- Collapsed identical 60.dp branches in the die size calculation
- Fixed `hint_roll` string to accurately describe that only the circle rolls
  (tap on unlocked die was a no-op)
- Fixed `.gitignore` landmine: removed negation that would un-ignore `debug.keystore`

### Changed

- Preset delete and history clear now require confirmation via dialog
- Preset names are trimmed and capped at 40 characters on save
- Dice count slider now persists on change finished (not on every tick)
- Custom range slider now persists on change finished
- Enum settings (displayMode, animationSpeed) now stored by name for
  forward compatibility, with backward migration from ordinal
- Improved shake detection algorithm: low-pass gravity separation, high-pass
  motion, requires ≥2 sign reversals within ~300ms, 500ms cooldown
- SECURITY.md: updated supported versions to "latest release and main"
- NOTICE: now includes Manrope font attribution and OFL license location

## [1.1.0] - 2026-11-16

### Added

- The About screen now shows the build commit next to the version

### Changed

- The About screen is aligned with the other apps (design, typeface licence
  location, author note layout)
- CI, the release workflow, and local builds now run on JDK 27 (Gradle 9.8.2 /
  AGP 9.5.1; the bytecode target stays 17)

### Fixed

- The snapshot release and tag are recreated on rebuild, so the source
  archives match the uploaded binaries

## [1.0.0] - 2026-11-14

### Added

- Downloadable builds on the GitHub Releases page: every push to `main`
  publishes a signed **Snapshot** APK (prerelease), and every `vX.Y.Z` tag
  publishes a signed release with APK, AAB, and `SHA256SUMS`
  (`.github/workflows/release.yml`, ADR-0001)
- Release signing is configurable via `SR_*` environment variables or a local
  `keystore.properties`; `versionName`/`versionCode` can be set with
  `-PversionName` / `-PversionCode`
- Roll 1 to 40 dice, from standard D4 to D100 or a custom 0–100 range
- A custom-range editor in Settings with a slider that keeps the bounds ordered
- Tap to roll, with optional shake-to-roll; both honour the sound and haptics
  settings
- Per-die locking so individual results survive the next roll
- Roll total and a History screen with this session's recent rolls (up to 50)
- Up to 10 saved presets for quick access
- Display mode, adjustable animation speed, sound, and haptic feedback settings
- System-aware light and dark themes
- CI, CodeQL, dependency review, and Dependabot automation
- Static invariant checks under `scripts/` that run in CI and guard the pip
  layout, feature wiring, manifest permissions, screenshots, and docs
- Manrope typeface bundled in four weights (SIL Open Font License 1.1), with
  typography, accent colours, and vendored icons matching the
  esp32-room-watchdog-android companion app
- An open-source-licenses dialog in Settings
- Design invariant checks (font, icon, theme) that run in CI
- `scripts/capture-screenshots.sh` to regenerate the documentation
  screenshots from an emulator

### Fixed

- `DicePreset.createdAt` no longer regenerates on deserialization, which made
  the serialization round-trip test fail