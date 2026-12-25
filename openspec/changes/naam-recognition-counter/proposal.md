# Proposal: Naam recognition, counter-only mode, optional PNG + print

## What

Replace file-count-as-progress with on-device digital-ink recognition. On Save, each drawn slate that matches the user’s chosen target phrase (catalog: Sri Rama, Sri Sai, etc.) in the selected script/language increments the persisted counter by 1 (max 2 per Save). PNG files are optional (default off). When PNG saving is on, users can print A4 sheets with up to 1008 thumbnails per page.

## Why

Users want progress toward koti counts without storing millions of images; recognition validates intentional naam writing across Telugu, Tamil, Kannada, Hindi, and English.

## Scope

- CounterStore, UserPreferences, NaamCatalog
- ML Kit Digital Ink Recognition (offline after model download)
- Settings activity; gated viewers and print

## Out of scope (v1)

- Cloud OCR; multi-instance count per slate; arbitrary uncatalogued targets