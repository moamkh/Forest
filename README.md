# Still Grove

**A private, offline focus companion that turns focused minutes into a living forest.**

Still Grove is a native Android app for one person: no accounts, ads, subscriptions, social pressure, or paywalls. Plant a tree, stay away from distractions, and unlock 151 botanically inspired species through focused work.

## Download

- **[Download Still Grove 1.1.2 — universal APK](https://github.com/moamkh/Forest/releases/download/v1.1.2/StillGrove-universal.apk)**
- **[Mirror download](https://moamkh.github.io/Forest/StillGrove-universal.apk)** if GitHub is unreachable
- **[App website](https://moamkh.github.io/Forest/)**
- **[Release notes](https://github.com/moamkh/Forest/releases/tag/v1.1.2)**

The universal APK supports **Android 10 (API 29, 2020) and newer**. It is signed with the project’s release key and targets Android API 35.

## Features

### Focus and grow

- Persistent focus timer with foreground-service notification
- Monotonic timer while the phone is running and wall-clock recovery after reboot
- Animated seed, root, trunk, branch, and canopy growth
- Signature motion sequences: spiraling leaves, petal bursts, bud pulses, pine candles, cascading blooms, folding leaflets, spray ripples, dove flutters, and bouncing pods
- Frame-capped ambient motion, completion halo, and reduced-motion support
- 151 tree species, including 50 curated botanical profiles
- Distinct crown shapes, bark colors, leaves, flowers, needles, and scale foliage
- Custom tags and session durations from 5 to 180 minutes
- 3× coin rewards for every completed session

### Deep Focus and Time Guard

- Real Android Accessibility-based app blocking
- High-priority “Go back to Still Grove” notification with a return action
- Accessibility overlay fallback for Xiaomi and other phones that suppress background activities
- Window-state and window-change handling across Android manufacturers
- Deep Focus blocks everything outside the user’s allowlist
- Optional blocklist-only mode when Deep Focus is disabled
- Protected system UI, launchers, calls, emergency functions, and Settings
- Recurring Time Guard schedules with per-schedule app lists
- Overnight schedules, weekday selection, pause, edit, and delete
- Allowlist overrides scheduled blocks
- No screen content, messages, keystrokes, or password collection

### Tree Journey

- Battle-pass-style reward track based on total completed focus minutes
- Current level, total focused time, next reward preview, and exact minutes remaining
- Locked, current, and unlocked milestone states
- Automatic milestone unlocking after eligible sessions
- Coin-only discoveries available in the full catalog

### Statistics and achievements

- Weekly, monthly, yearly, and all-time focus statistics
- Completed time, session counts, success rate, and current streak
- Tag breakdown and chronological focus timeline
- Thriving and withered tree history
- Achievements for focus time, streaks, trees, and mindful breaks
- Shareable progress image without private tags or app activity

### Mindful Space and personalization

- Guided balanced, box, and deep-calm breathing patterns
- Original offline rain, woodland, and café soundscapes
- Reduced motion, dark theme, sound, and notification controls
- Optional daily planting reminder with a configurable time

### Private by design

- No account or sign-in
- No social rooms, friends, leaderboards, ads, analytics, or purchases
- `INTERNET` is used only for optional GitHub release checks and APK downloads
- Optional `REQUEST_INSTALL_PACKAGES` flow for user-approved updates
- Local Room database and DataStore preferences
- JSON export and permanent local data deletion
- Account tokens are never backed up
- Real-tree pledges are local intentions only; the app never claims an unverified donation

## Dynamic updates

- Checks the public GitHub latest-release endpoint on app startup and once per day
- Falls back to GitHub Pages for release metadata and APK downloads when the API cannot be reached
- A release workflow automatically refreshes the metadata and universal APK mirror
- Shows the release title and full feature notes in an in-app update dialog
- “Maybe later” suppresses only that release tag; the next release can prompt again
- “Download & install” shows APK progress and opens the Android installer
- Handles Android’s unknown-source permission flow and resumes installation on return
- Uses HTTPS, the same app signing key, and user confirmation—never silently installs
- A daily WorkManager check can post release notes as a notification

## Compatibility

| Item | Support |
| --- | --- |
| Minimum Android | Android 10 / API 29 |
| Target Android | API 35 |
| APK format | Single universal APK |
| Tested profile | Galaxy A21s, Android 10, 720×1600, 280 dpi, 3 GB RAM |
| Network requirement | Only for update checks and APK downloads |
| Price | Free, with every feature included |

Android 10 and newer cover phones released in 2020 through current devices. Actual behavior may vary with manufacturer battery and Accessibility settings.

## Build

Requirements:

- JDK 21 with `jlink`
- Android SDK Platform 35 and Build Tools 35.0.0
- Android SDK path in `local.properties`

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
./gradlew :app:lintRelease :app:assembleRelease
```

On Windows, use `gradlew.bat`.

For a signed release, create `keystore.properties` using this structure and keep it outside source control:

```properties
storeFile=/path/to/release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=YOUR_ALIAS
keyPassword=YOUR_KEY_PASSWORD
```

## Test coverage

- 26 JVM unit tests for timer recovery, schedules, blocking policy and alerts, rewards, statistics, journey progress, update fallbacks, and catalog geometry
- 8 on-device tests for focus, navigation, Mindful Space, the real blocking notification, the real Accessibility blocking service, journey displays, and update flows
- Host-driven ADB test that opens Messaging during a real session and verifies the blocked activity and return-to-focus flow
- Release lint, R8, resource shrinking, and RSA v2 signature verification

## Project structure

```text
app/src/main/java/app/stillgrove/focus/
├── blocking/       # Accessibility service, overlay fallback, and blocking alerts
├── data/           # Room, DataStore, repositories, and export
├── domain/         # Catalog, profiles, journey, schedules, and policies
├── focus/          # Foreground timer, boot recovery, and reminders
└── ui/             # Compose screens and animated tree renderer
docs/               # GitHub Pages website
scripts/            # Real-device ADB verification
```

## Release 1.1.2

Moves release checks to a background thread, retains the GitHub Pages metadata and APK fallback, and adds diagnostic logging for update failures. Verified through a successful manual update check on the A21s emulator.

## Release 1.1.1

Adds a GitHub Pages fallback for release checks and APK downloads, clearer connection errors, and an automated release-mirroring workflow. This helps phones and networks that cannot reach GitHub's API directly.

## Release 1.1.0

Adds high-priority return notifications for blocked apps, a cross-device Accessibility overlay fallback, broader Android window-event compatibility, and a direct link to blocking-alert settings. Includes real notification and Accessibility-service device tests.

## Release 1.0.0

This is the first public release. It includes the complete offline feature set, 151 animated species, Tree Journey, Deep Focus, Time Guard, Mindful Space, achievements, and privacy controls.
