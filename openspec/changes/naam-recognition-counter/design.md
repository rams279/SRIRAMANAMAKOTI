# Design: naam-recognition-counter

## Architecture

- `DrawingSlateView` records stroke ink for ML Kit plus `Path` for display.
- `InkRecognitionService` downloads language models and returns top recognition candidates.
- `NaamMatcher` normalizes text and compares to catalog aliases for `targetPhraseId`.
- `CounterStore` (SharedPreferences) holds `totalCount`; goal constant 10_000_000.
- `UserPreferences`: target phrase, recognition language tag, `savePngEnabled`, print cursor.
- `SriramaUtility` retains PNG I/O only when PNG mode enabled; counter decoupled from file list.
- `NamaSheetPdfBuilder` builds 36×28 grid on A4 for print.

## Migration

First launch after upgrade: if counter unset and PNG folder has files, import count once from PNG file count.

## Print batch

Track `lastPrintedFileIndex`; next print uses following up to 1008 PNGs; partial sheets allowed with confirmation.