# KDM TOOLS

Android app, Kotlin + Jetpack Compose. Red/black dashboard.

## Build on GitHub
Upload the contents of this ZIP to the repository root (including `.github/workflows/build.yml`). Open Actions > Build APK > Run workflow. Download the KDM-TOOLS-apk artifact after success. The workflow installs Gradle 8.7, JDK 17 and Android SDK; no wrapper is required. Output is a debug-signed release variant, for testing only. For public distribution configure a persistent private release keystore and GitHub secrets; never commit the keystore or passwords.

## Included
- Home, Profile, Game Tools, Shizuku permission screen and navigation.
- RAM, storage, CPU frequency (if Android permits reading it), network ping and estimated score. Refresh manually. Ping 99 means unavailable; score is not a benchmark.
- Shizuku provider and permission request, status polling.
- Links to Android display, application and network settings.

## Limitations
No auto-headshot, game process modification, anti-ban bypass, crosshair overlay, system-wide tuning or automatic cache clearing. No claim of FPS boost or ban protection. No live GPU/FPS monitoring. Android settings depend on device support. Build has not been verified on GitHub; check the Actions log for errors.
