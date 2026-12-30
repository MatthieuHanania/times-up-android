# SESSION_HANDOFF.md — Milestone 1 -> Milestone 2

- **Date:** 2026-12-30
- **Completed Milestone:** Milestone 1 — Android Project Scaffolding, Build Types & CI Activation (Task 2)
- **Repository:** `https://github.com/MatthieuHanania/times-up-android` (`main` branch, Public, MIT License)

## What Shipped in Milestone 1

1. **Gradle Kotlin DSL & Version Catalog:**
   - Added authentic Gradle wrapper (`8.11.1`, SHA-256 pinned in `gradle/wrapper/gradle-wrapper.properties`, `gradlew` executable bit `100755` in Git index).
   - Created `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties` (`android.nonTransitiveRClass=true`, caching, parallel), `gradle/libs.versions.toml`, and gitignored `local.properties`.
   - Pinned API 35-compatible stack: AGP `8.8.2`, Kotlin `2.1.20`, Compose BOM `2025.04.01`, `core-ktx` `1.15.0`, `activity-compose` `1.10.1`, `lifecycle` `2.8.7`, `navigation-compose` `2.8.9`, `datastore-preferences` `1.1.4`, `kotlinx-serialization-json` `1.8.0`, `kotlinx-coroutines` `1.10.1`, `material-icons-extended`, `junit` `4.13.2`, `androidx.test.ext:junit` `1.2.1`, `espresso-core` `3.6.1`.
2. **Build Types & ProGuard:**
   - Configured `debug`, `minifiedDebug` (`isMinifyEnabled = true`, `isShrinkResources = true`, debug-signed, `matchingFallbacks += listOf("release", "debug")`), and `release` (optional gitignored `keystore.properties`).
   - Added baseline `kotlinx.serialization` keep rules in `app/proguard-rules.pro`.
3. **App Skeleton, Manifest, Icons & Placeholder UI:**
   - `AndroidManifest.xml`: `TimesUpApplication`, `MainActivity` (`portrait`, `exported="true"`, `adjustResize`), ZERO `INTERNET` permission, `allowBackup="false"`.
   - Adaptive launcher icon vectors (`mipmap-anydpi-v26/`, `drawable/ic_launcher_*.xml`, `values/colors.xml`), French `strings.xml`, `themes.xml`.
   - `TimesUpApplication`, `AppContainer` stub, `MainActivity` (`enableEdgeToEdge()`), `TimesUpTheme`, French placeholder `HomeScreen` + `HomeScreenPreview`.
   - Temporary 30-word `app/src/main/assets/words_fr.json` (replaced in Task 5).
4. **CI Activation:**
   - Updated `.github/workflows/ci.yml`: removed `if [ -f ./gradlew ]` guard, added `permissions: contents: read` and `timeout-minutes: 20`.

## Verification State

- `.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleMinifiedDebug` -> `BUILD SUCCESSFUL` (0 Lint errors; `app-debug.apk` ~18.2 MB, `app-minifiedDebug.apk` ~874 KB).
- `testDebugUnitTest` currently `NO-SOURCE` (tests start in Task 3).
- `git ls-files -s gradlew` verified `100755`; `local.properties` confirmed gitignored.
- Note: `HomeScreenPreview` visual rendering in Android Compose Preview sidecar is handled by the orchestrator/IDE pane (not invoked directly via shell).

## Gotchas & Notes

- `android create empty-activity` attempts to fetch `platforms/android-37` and creates a Gradle 9.1.0 wrapper; we pinned Gradle `8.11.1` + AGP `8.8.2` + `compileSdk = 35` so everything aligns cleanly with installed SDK 35.
- Gradle auto-installed `build-tools/35.0.0` alongside `35.0.1` on first build.
- Expected Lint warnings only: `AndroidGradlePluginVersion`/`GradleDependency` (deliberate API 35 pins), `LockedOrientationActivity`/`DiscouragedApi` (deliberate portrait lock), `DataExtractionRules` (`allowBackup="false"`), and `ObsoleteSdkInt` on `mipmap-anydpi-v26/` (keep `-v26` because AGP 8.8.2 failed to merge `mipmap-anydpi/` without it).

## Exact Next Step

Execute **Task 3 (Milestone 2A — Pure Kotlin Domain Layer: Models, `WordSelector` & `GameEngine` via strict TDD)** from `docs/superpowers/plans/2026-12-30-times-up-implementation.md`:
- Create `WordSelectorTest.kt` and `GameEngineTest.kt` first (failing).
- Implement `com.timesup.app.domain.model.GameModels`, `WordSelector`, and `GameEngine` with ZERO `android.*` imports.
- Verify `.\gradlew.bat testDebugUnitTest --tests "com.timesup.app.domain.*"` passes.
