# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

"SRI RAMA NAMA KOTI" is a single-module native Android app (Java, package `com.atharva.rama.sriramakoti`). The user writes a japa name (Sri Rama, Govinda, Om Namah Shivaya and others) on two touch slates in their own language. On-device handwriting recognition reads it, and that name's total goes up toward 10,000,000. There is no backend, database or auth. The network is used only to download the handwriting model of a language, once. The app is **not shipped**, and there are no installed users to keep compatible.

## Build / run / test

Modern **Gradle** (wrapper **9.9.4**, or install at `C:\Program Files\gradle\gradle-9.9.4`) with **Android Gradle Plugin 9.5.3**, `compileSdk` / `targetSdk` 37, `minSdk` 24, Java 21. Dependencies resolve from **Google Maven** and **Maven Central** (this is the standard Android model; Google does not support building current Android apps with a pure Apache Maven `pom.xml` in place of Gradle).

- Commands: `gradlew.bat assembleDebug`, `build-local.bat assembleDebug` (uses installed Gradle 9.9.4), `gradlew.bat installDebug`, `gradlew.bat lint`, `gradlew.bat test`
- Requires Android SDK (API 37) and **JDK 21+** to compile (AGP 9.5.3 runs on JDK 17+, but this module compiles Java 21 bytecode; use JDK 21 LTS). Set `sdk.dir` in `local.properties` to your SDK path. Build-tools 36.0.0 is the AGP 9.5 default.
- The release build is shrunk with R8. Keep `android.r8.strictFullModeForKeepRules=false` in `gradle.properties`: without it the release crashes on start, because ML Kit, Room and WorkManager ship older keep rules. Unit tests and debug builds do not show this.
- Do not touch or rely on `SRIRAMANAMAKOTI.jks`, `SRIRAMAKOTILIKATHAM.jks` or `app/app-release.apk`.

## Architecture

Packages are grouped by feature: `welcome`, `setup`, `capture`, `settings`, `gallery` (screens), `recognition`, `progress`, `storage`, `print`, `prefs` and `common`.

```
WelcomeActivity --first use--> SetupActivity (language, japa names, model download)
       |                             |
       +--------> CaptureActivity <--+ --menu--> SettingsActivity
                  (DrawingSlateView x2) \------> GalleryGridActivity, GalleryRecyclerActivity, Print (PNG saving on)
                         | Save: copy, clear, queue
                         v
                    SaveSession --> InkRecognizer --> PhraseMatcher --> ProgressCounter
                                                                   \-> PngStore (PNG saving on)
```

Things that need several files to understand:

- **Recognition:** `HandwritingModels` downloads the ML Kit model of the one chosen language. `PhraseMatcher` finds which name of `assets/naam_catalog.json` was written: whole words, longest name first. "Rama" alone does not count.
- **Counts:** `ProgressCounter` stores one total per name. Each matching slate adds 1 if the name is switched on in `AppSettings`.
- **Save:** `CaptureActivity` clears the slates at once and passes copies to `SaveSession`, which works through a queue and outlives the screen until it is empty. If the model is missing, the drawings stay.
- **Setup and Settings** share `view_japa_choices.xml` and `JapaChoices`.
- **PNG files (optional, default off):** `PngStore` writes 400×200 PNGs under `getExternalFilesDir(Pictures)/<app_name>/` on one background thread.
- **Print:** `PrintCoordinator` prints the next 1008 images on one A4 page (18 columns × 56 rows). The position moves only after the job was sent.
- **Screen edges:** `ScreenInsets` keeps content clear of the system bars and the slates clear of the Back swipe, which otherwise swallows strokes near the edge.
- **Both viewers are reachable** from the capture menu (two "View" items) while PNG saving is on.

## Known pitfalls / follow-ups

- Legacy drawings under public `ExternalStorageDirectory/<app_name>/` are **not** migrated automatically.
- Unused menus and strings from the original app may remain.
- The Indian-script spellings in `naam_catalog.json` still need a check by readers of each language. Only English and Hindi writing was tried, with simulated strokes on an emulator.
- OpenSpec baseline specs may still describe pre-modernization behavior until updated via a change.

## OpenSpec

The repo uses OpenSpec (schema `spec-driven`, `openspec/config.yaml` is still the stock template). `openspec/specs/` holds six **current-state** baseline specs. They describe what the code did when written; after large refactors, sync specs through an OpenSpec change. Do not "correct" a spec to describe desired behavior without a change.

`ReadMe.txt` only says "Readme file for testing ssh" and has no documentation.