# Proposal: Japa name recognition, counts per name, optional PNG + print

## Why

Users want progress toward koti counts without storing millions of images. Recognizing the writing confirms that a naam was really written, in the user's own language, and lets each japa name have its own count.

## What Changes

- On first use, the user chooses the language they write in and the japa names to count. Both can be changed in Settings at any time.
- On Save, on-device handwriting recognition reads each drawn slate. A slate that holds the full name of a switched-on japa adds 1 to that name's total (at most 2 per Save). "Rama" alone does not count.
- The slates clear as soon as Save is tapped. Recognition continues in the background.
- PNG files are optional (default off). When they are on, the user can view them and print A4 sheets of up to 1008 images.

## Impact

- Packages: `recognition`, `capture`, `progress`, `prefs`, `setup`, `settings`, `storage`, `gallery`, `print`
- Dependency: ML Kit Digital Ink Recognition. The model of a language is downloaded once and then works offline.

## Out of scope

- Cloud recognition
- More than one count per slate
- Names that are not in the catalog
- Writing in several languages without changing the setting
