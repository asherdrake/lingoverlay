# Lingoverlay Project Rules

## Tech Stack
- **Platform:** Android 17 (API 36+)
- **UI:** 100% Jetpack Compose
- **Architecture:** MVVM
- **Storage:** Room (familiarity_table: word, score)
- **Vision:** Google ML Kit Text Recognition v2
- **Capture:** MediaProjection (Foreground Service)

## Build & Command Summary
- **Build:** `./gradlew assembleDebug`
- **Install:** `./gradlew installDebug`
- **Logs:** `adb logcat | grep Lingoverlay`

## Critical Project DNA
- **Coordinate Mapping:** ML Kit returns coordinates relative to the Bitmap. Always scale these based on DisplayMetrics to match the WindowManager overlay layer.
- **Service Type:** OverlayService must use `foregroundServiceType="mediaProjection"`.
- **Permissions:** In Android 17, check for `SYSTEM_ALERT_WINDOW` and `FOREGROUND_SERVICE_MEDIA_PROJECTION` permissions at runtime.

## Style Guidelines
- Use Kotlin Coroutines for OCR and DB operations.
- Service logic should be in `OverlayService.kt`.
- No XML layouts.