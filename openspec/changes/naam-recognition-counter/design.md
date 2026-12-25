# Design: naam-recognition-counter

## Recognition

- `DrawingSlateView` records timed strokes for ML Kit and keeps finished strokes in a bitmap for display.
- `HandwritingModels` checks and downloads the model of a language. `InkRecognizer` keeps one recognizer open for the chosen language.
- `PhraseCatalog` reads `assets/naam_catalog.json`: 11 japa names with spellings in Latin and nine Indian scripts, and the list of languages. An alias may hold alternatives, such as `{Sri|Shri} {Rama|Ram}`.
- `PhraseMatcher` compares whole words. The longest name wins, so "Sri Rama Jayam" is not counted as "Sri Rama". It goes through the candidates in ML Kit's order and takes the first one that holds a name.

## Save

- `CaptureActivity` checks that the model is ready, copies the drawings (`SlateSnapshot`), clears the slates and passes the copies to `SaveSession`.
- `SaveSession` handles one Save at a time through `SaveQueue`. It outlives the screen until the queue is empty, so leaving right after Save still counts.
- If the model is missing, the slates are kept and the download starts.
- Results appear in a status line under the count. Android limits toasts to two lines and delays them.

## Counts and settings

- `ProgressCounter` stores one total per name under `name_total_<id>`. The goal of 10,000,000 applies to each name.
- `AppSettings` stores the language, the switched-on names, setup completion, the PNG switch and the print position.
- `JapaChoices` drives the language dropdown and name switches for both `SetupActivity` and `SettingsActivity`.

## Migration

The old single total moves to the name that was the target, once. If no total was ever stored, that name starts from the number of PNG files on disk.

## Images and print

- `PngStore` does all file work on one background thread and writes 400 x 200 PNGs.
- `A4SheetPdf` draws 18 columns x 56 rows on a 595 x 842 pt page. Cells are about 2:1, like the images. The earlier 36 x 28 grid had tall cells that left most of each cell empty.
- `PrintCoordinator` moves the print position only after the job was really sent. Cancelling keeps it.

## Screen edges

Slates stay out of the side strips that Android uses for the Back swipe. Otherwise a stroke that starts there is lost. Android lets an app block that swipe over 200dp only, and the two slates are 380dp high.

## Release build

The keep rules shipped with ML Kit, Room and WorkManager expect a kept class to keep its constructor. AGP 9 no longer does that by default, so `gradle.properties` sets `android.r8.strictFullModeForKeepRules=false`. Without it, the shrunk app crashes on start.
