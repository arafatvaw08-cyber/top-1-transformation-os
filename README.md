# TOP 1% Transformation OS — Android

Native Kotlin + Jetpack Compose Android application. Core features are designed to work offline; daily records and goals are stored locally using Android SharedPreferences.

## Included in v1
- Daily Command: five pillars, focus/live-time ratio, dopamine traffic-light guide, nightly reflection/report, Jummah and Ramadan guidance.
- 121-day calendar heatmap: Dec 1, 2026 through Mar 31, 2027; per-pillar counts and weekly audit guidance.
- Goals & Habit Change: categorized goals with editable progress; bad-habit to replacement matrix and daily clean toggle.
- Knowledge & Achievement Vault: separate logs, counts, search and filters.

## Build a debug APK
Requires JDK 17, Android SDK Platform 35 and Gradle 8.9.

```bash
gradle --no-daemon :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Cloud build
The included GitHub Actions workflow builds the debug APK on pushes to `main` or when manually triggered. Upload this project to a GitHub repository, then open **Actions → Build Android APK → Run workflow**. Download the generated workflow artifact and extract `app-debug.apk` from it.

## Important limitations in v1
- No account, cloud sync, analytics tracking or network permission; records stay on this device.
- Prayer checks are user-entered completion records, not prayer-time notifications.
- Habit clean status is a simple current status in this first build; date-by-date habit streak history is planned for the next iteration.
- This source has not been compiled or device-tested in the current environment because Android SDK/Gradle are unavailable here.
