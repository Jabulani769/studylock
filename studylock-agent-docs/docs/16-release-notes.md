# Version 1.1.0 — full visual redesign

`versionCode = 2`, `versionName = "1.1.0"`.

## Included
- Complete Nov-29 redesign applied to every screen in light and dark: organic
  hero cards, top-right canvas blobs, outlined nav icons and a spring-animated
  raised mint active tab.
- Full-width hero/session cards and primary buttons; compact top-right blob
  that stays above content cards.
- Fixed a `BadTokenException` crash when the reminder time was tapped rapidly
  in Settings or onboarding; the picker now uses the Activity, shows one dialog
  and saves the chosen nudge time.
- Removed the development-assistance credit from Settings.

## Verification
- `./gradlew test assembleDebug --offline` passed; `git diff --check` clean.
- Device checks on Galaxy A03 Core (Android 13): six rapid taps on both time
  pickers caused no crash; 18:00 → 07:45 persisted after force-stop/relaunch;
  rapid taps across nav tabs and segmented controls caused no crash.
- Weekday-only session states and Android 16 remain unverified.

## Build artifact
The release-signed APK is produced outside the repository with the owner's
keystore (kept outside the repo and never committed). The repository contains
`app/build/outputs/apk/release/app-release-unsigned.apk`; it is not installable
without signing. The keystore password was not available in this environment,
so this release is tagged and published with notes only — the signed APK must
be attached by the owner.

## Credits
- Developer: **Jabulani Kapherachoka** — github.com/Jabulani769/

# Version 1.0.0 — first version

This is the first version of StudyLock (`versionCode = 1`, `versionName = "1.0.0"`).

## Included
- One continuous 120-minute study session on each eligible weekday; weekends are rest days.
- Deterministic, local academic planning with infeasible-plan redesign proposals.
- Local profile with name-derived initial and optional local photo.
- First-run permission explanations and inexact weekday reminders.
- Document reader for PDF, images and plain text, with topic-linked materials.
- Appearance settings, local backups, honest focus-support status.
- Icon-based removal controls and bottom-right chevron page navigation in the reader.

## Limitations
- No accounts, cloud sync, analytics or remote services.
- No universal app blocking; the app states what Android can and cannot enforce.
- No measured improvement claimed for the earlier performance work; a quiet-device A/B test is still required.
- Android 16 has not been tested.

## Credits
- Developer: **Jabulani Kapherachoka** — github.com/Jabulani769/
- Development assistance: OpenCode

## Build artifact

`studylock-1.0.0-release.apk` is a release-signed build of commit `2360243`
(APK Signature Scheme v2, certificate `CN=Jabulani Kapherachoka, O=StudyLock, C=MW`).
The signing keystore is kept outside the repository and is not committed.

If a debug-signed build of StudyLock was installed previously, uninstall it
before installing this release build: Android treats different signing
certificates as different apps for update purposes.
