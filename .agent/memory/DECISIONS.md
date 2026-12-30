# DECISIONS.md — Architecture Decision Records (ADRs)

All decisions below correspond to Design Spec Section 4 and Section 5.3 (`docs/superpowers/specs/2026-12-30-times-up-design.md`).

---

## ADR-001: Native Kotlin + Jetpack Compose + Clean Architecture (Approach A)
- **Status:** Accepted
- **Decision:** Build natively with Kotlin 2.x, Jetpack Compose (Material 3), and single-module Clean Architecture (`domain`, `data`, `audio`, `di`, `ui`) using UDF/MVVM.
- **Rationale:** Delivers native 60–120fps swipe physics (`Animatable` + `graphicsLayer`), direct integration with Android Compose Preview and Android Device Hub, official Google `android` CLI skills, and strict layer separation for TDD—without requiring a Flutter SDK installation.

## ADR-002: Manual `AppContainer` DI & DataStore Preferences (No Hilt/Room)
- **Status:** Accepted
- **Decision:** Use a manual `AppContainer` in `com.timesup.app.di` and Jetpack DataStore (Preferences) for settings, `seenWordIds`, and active match JSON snapshot recovery (`savedMatchSnapshotJson`), instead of Hilt and Room.
- **Rationale:** Eliminates KSP/annotation-processing build overhead, keeps Gradle builds fast, makes JVM unit tests and `@Preview`s effortless, and fits a 7-screen offline app whose static ~60 KB JSON word bank loads in <5ms. Corrupt/incompatible snapshots are safely cleared and return `null` on launch.

## ADR-003: Starting Team Per Round & Deck Reshuffling
- **Status:** Accepted
- **Decision:** Team 1 starts Round 1. Rounds 2 and 3 start with the team currently trailing in cumulative score; if tied, the team that did *not* take the last turn of the previous round starts (`lastTurnTeam.opponent()`). Between rounds, the full `N`-word `matchPool` is restored and freshly shuffled.
- **Rationale:** Mirrors classic Time's Up! party fairness rules and keeps Round 2 and Round 3 balanced and predictable.

## ADR-004: Unlimited Swipe-Left Passing in All 3 Rounds
- **Status:** Accepted
- **Decision:** Players may pass (`swipePassed`) an unlimited number of times in Round 1, Round 2, and Round 3. Passed cards move to the bottom of `currentRoundDeck`. When only 1 card remains in the round, swiping left triggers a spring-back bounce (`singleCardBounce = true`) with `"Dernière carte de la manche !"` without mutating the deck.
- **Rationale:** Explicitly requested product rule for fast, frustration-free party play across all rounds.

## ADR-005: Public MIT License & Strictly Permissive Hybrid French Word Bank
- **Status:** Accepted
- **Decision:** Host the public repository under the MIT License (`MatthieuHanania/times-up-android`). Build the 2,500–3,500+ French word bank by combining strictly permissive open-source datasets (MIT/CC0/Apache-2.0) with original curated French seed packs in `tools/wordbank/seeds/`, documented in `tools/wordbank/SOURCES.md` and `NOTICE`. Strictly exclude CC-BY-SA or GPL corpora.
- **Rationale:** Prevents license contamination in a public MIT repository while ensuring concrete, mimeable French party-game words rather than abstract dictionary nouns.

## ADR-006: `minifiedDebug` R8 Verification & Gitignored Local Release Keystore
- **Status:** Accepted
- **Decision:** Configure a `minifiedDebug` Gradle build type (`isMinifyEnabled = true`, `isShrinkResources = true`, debug-signed) alongside `debug` and `release`. Keep `release` signing optional via a gitignored local `keystore.properties` file.
- **Rationale:** Unit tests and `debug` APKs do not catch R8 stripping `kotlinx.serialization` serializers or Navigation Compose `@Serializable` routes at runtime. `minifiedDebug` lets CI and emulator walkthroughs verify R8 safety without ever committing signing keys to GitHub.
