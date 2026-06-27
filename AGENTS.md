# AGENTS.md

## Project Overview

Android app "LuckyDay" (internal: EBCalendar) — spaced-repetition learning calendar based on Ebbinghaus forgetting curve. Users create learning entries; app generates 6-round review schedules at 1, 2, 4, 7, 15, 30 day intervals.

## Build Commands

```bash
./gradlew assembleDebug          # Build debug APK
./gradlew assembleRelease        # Build release APK
./gradlew clean                  # Clean build artifacts
./gradlew lint                   # Run Android lint
./gradlew test                   # Run unit tests (none exist yet)
./gradlew connectedAndroidTest   # Run instrumented tests (none exist yet)
```

No custom Gradle tasks. Standard Android project structure.

## Architecture

**Single-module** Android app (`app/`).

| Layer | Location |
|-------|----------|
| Entry point | `app/src/main/java/com/example/epcalendar/MainActivity.kt` |
| Application | `app/src/main/java/com/example/epcalendar/EBCalendarApp.kt` |
| Navigation | `app/src/main/java/com/example/epcalendar/navigation/Navigation.kt` |
| ViewModel | `app/src/main/java/com/example/epcalendar/viewmodel/LearningViewModel.kt` |
| Review logic | `app/src/main/java/com/example/epcalendar/engine/ReviewEngine.kt` |
| Database | `app/src/main/java/com/example/epcalendar/data/database/AppDatabase.kt` |
| DI | `app/src/main/java/com/example/epcalendar/di/DatabaseModule.kt` |
| UI screens | `app/src/main/java/com/example/epcalendar/ui/screens/` |

**Stack**: Kotlin, Jetpack Compose, Room, Hilt, WorkManager.

## Critical Gotchas

1. **No tests exist** — test dependencies are declared but `app/src/test/` and `app/src/androidTest/` directories don't exist. Don't waste time searching for tests.

2. **Chinese UI strings hardcoded in Kotlin** — not in `strings.xml`. The `strings.xml` only contains `app_name`. All user-facing text is in Simplified Chinese directly in composable functions.

3. **No README or instruction files** — this is a fresh single-commit repo with no documentation.

4. **No CI/CD** — no GitHub Actions, no GitLab CI, no Jenkinsfile.

5. **Database schema not exported** — `exportSchema = false` in Room config. No migration tracking exists. If DB version changes, manual migration required.

6. **WorkManager custom init** — default auto-initialization disabled in manifest. `EBCalendarApp` provides custom `Configuration.Provider` with Hilt worker factory.

7. **Date handling requires API 26+** — uses `java.time.LocalDate` with Room TypeConverters (ISO-8601 strings). Matches `minSdk = 26`.

8. **Package naming confusion**:
   - App name: "LuckyDay"
   - Gradle project name: "EBCalendar"
   - Namespace: `com.example.epcalendar`
   - Database name: `epcalendar_database`

## Code Conventions

- `kotlin.code.style=official` (from `gradle.properties`)
- `android.nonTransitiveRClass=true`
- Single Activity with Compose Navigation
- MVVM pattern with single `LearningViewModel`
- Hilt for dependency injection (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`, `@HiltWorker`)
- Room for persistence with `@Transaction` for complex operations
- No code formatting tools (no detekt, ktlint, or editorconfig)

## Dependencies

| Category | Library | Version |
|----------|---------|---------|
| Compose BOM | `androidx.compose:compose-bom` | 2023.10.01 |
| Navigation | `navigation-compose` | 2.7.5 |
| Room | `room-runtime/ktx/compiler` | 2.6.0 |
| Hilt | `hilt-android/compiler` | 2.48 |
| WorkManager | `work-runtime-ktx` | 2.9.0 |
| Kotlin | | 1.9.0 |
| KSP | | 1.9.0-1.0.13 |
| AGP | | 8.2.0 |
| Gradle | | 8.2 |

## Environment Requirements

- Android SDK at `C:\Users\Administrator\AppData\Local\Android\Sdk`
- JDK 8+ (JVM target 1.8)
- minSdk 26 (Android 8.0+)
- compileSdk/targetSdk 34