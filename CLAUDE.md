# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

"SRI RAMA NAMA KOTI" is a single-module native Android app (Java, package `com.atharva.rama.sriramakoti`). The user hand-draws "Sri Rama" on two touch slates, each save writes a PNG, and a counter tracks progress toward 10,000,000. There is no backend, network access, database or auth. The app is **not shipped**, and there are no installed users to keep compatible.

## Build / run / test

Modern **Gradle** (wrapper **9.9.4**, or install at `C:\Program Files\gradle\gradle-9.9.4`) with **Android Gradle Plugin 9.5.3**, `compileSdk` / `targetSdk` 37, `minSdk` 24, Java 21. Dependencies resolve from **Google Maven** and **Maven Central** (this is the standard Android model; Google does not support building current Android apps with a pure Apache Maven `pom.xml` in place of Gradle).

- Commands: `gradlew.bat assembleDebug`, `build-local.bat assembleDebug` (uses installed Gradle 9.9.4), `gradlew.bat installDebug`, `gradlew.bat lint`, `gradlew.bat test`
- Emulator + app: `bin\run-emulator.bat` starts the AVD (if needed), runs `installDebug`, and launches `SriRamaJayamWelcomeActivity`
- Requires Android SDK (API 37) and **JDK 21+** to compile (AGP 9.5.3 runs on JDK 17+, but this module compiles Java 21 bytecode; use JDK 21 LTS). Set `sdk.dir` in `local.properties` to your SDK path. Build-tools 36.0.0 is the AGP 9.5 default.
- Do not touch or rely on `SRIRAMANAMAKOTI.jks`, `SRIRAMAKOTILIKATHAM.jks` or `app/app-release.apk`.

## Architecture

Light refactor: drawing is `DrawingSlateView`; activities and adapters use `SriramaUtility` (singleton) for storage and counting.

```
SriRamaJayamWelcomeActivity --tap--> CaptureSriRama (DrawingSlateView x2) --menu--> ViewNamaActivity (GridView + SriramaViewAdapter)
                                          |                \-> ViewNamaRecyclerScrollingActivity
                                          |                      (RecyclerView + SriramaRecyclerViewAdapter + NamaThumbnailLoader)
                                          v
                                   SriramaUtility (singleton)
                                          v
              <app external files>/Pictures/<app_name>/*.png   (MediaScanner after save)
```

Things that need several files to understand:

- **Counter:** `CounterStore` persists `N / 10000000`. On Save, ML Kit digital ink recognition matches the user’s target phrase (`NaamCatalog`); each matching slate adds +1. PNG files are optional (`UserPreferences.savePngEnabled`, default off).
- **Optional PNG storage:** `SriramaUtility` writes 400×200 PNGs under `getExternalFilesDir(Pictures)/<app_name>/` only when PNG saving is enabled.
- **Drawing and saving:** `CaptureSriRama` recognizes ink on Save, updates the counter, optionally writes PNGs, then clears both slates.
- **Print:** `NamaPrintHelper` builds an A4 PDF with up to 1008 thumbnails (36×28) per sheet when PNG mode is on.
- **Both viewers are reachable** from the capture menu (two "View" items).

## Known pitfalls / follow-ups

- Legacy drawings under public `ExternalStorageDirectory/<app_name>/` are **not** migrated automatically.
- `ListItem` and unused menus/strings from the original app may remain.
- OpenSpec baseline specs may still describe pre-modernization behavior until updated via a change.

## OpenSpec

The repo uses OpenSpec (schema `spec-driven`, `openspec/config.yaml` is still the stock template). `openspec/specs/` holds six **current-state** baseline specs. They describe what the code did when written; after large refactors, sync specs through an OpenSpec change. Do not "correct" a spec to describe desired behavior without a change.

`ReadMe.txt` only says "Readme file for testing ssh" and has no documentation.