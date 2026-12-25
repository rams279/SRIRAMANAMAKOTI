# drawing-save (delta)

## ADDED Requirements

### Requirement: Save recognizes before counting
Save SHALL recognize each drawn slate before any total changes, and SHALL finish the waiting slates even if the user leaves the screen.

#### Scenario: User leaves right after Save
- **WHEN** the user taps Save with "Sri Rama" on both slates and leaves the screen at once
- **THEN** the Sri Rama total still goes up by 2

### Requirement: PNG optional
PNG files SHALL be written only for counted slates and only when PNG saving is on in Settings (default off).

#### Scenario: PNG saving off
- **WHEN** a slate is counted while PNG saving is off
- **THEN** no file is written

### Requirement: Drawing kept while the model is missing
If the handwriting model of the chosen language is not downloaded, Save SHALL keep the drawings, say why, and start the download.

#### Scenario: Save without a model
- **WHEN** the user taps Save and the model is not downloaded
- **THEN** both slates keep their drawings and no total changes

## MODIFIED Requirements

### Requirement: Save processes each slate independently
On Save, the app SHALL process slate 1 and slate 2 separately and show one result per drawn slate in the status line. An empty slate SHALL be skipped. If both are empty, the status line SHALL ask the user to write first.

#### Scenario: Only slate 1 drawn
- **WHEN** the user draws on slate 1 only and selects Save
- **THEN** only the result of slate 1 is shown

#### Scenario: Both slates drawn
- **WHEN** the user draws on both slates and selects Save
- **THEN** each slate is recognized and its own result is shown

### Requirement: Saved file format and location
When PNG saving is on, each counted slate SHALL be written as a 400 x 200 PNG, whatever the screen size, into the folder `<app_name>` in the app's own external Pictures folder, with the file name `<app_name>_<epoch milliseconds>_<number>.png`.

#### Scenario: Successful save
- **WHEN** a slate is counted while PNG saving is on
- **THEN** a PNG file with the pattern above exists in the app directory

### Requirement: Save always clears both slates
When the handwriting model is ready, Save SHALL clear both slates at once, before recognition finishes, whatever the result.

#### Scenario: Save fails because permission is not granted
- **WHEN** a PNG cannot be written after the slate was counted
- **THEN** the slates stay cleared, the count is kept, and the status line says the image could not be saved

#### Scenario: Writing continues during recognition
- **WHEN** the user taps Save and starts the next naam at once
- **THEN** the new strokes are kept and the earlier drawings are still counted

## REMOVED Requirements

### Requirement: Write permission required to save
**Reason**: The app's own folder needs no permission.
**Migration**: None.

### Requirement: Single failure message
**Reason**: Each slate has its own result, and a failed image has its own message.
**Migration**: None.

### Requirement: Gallery copy
**Reason**: Images stay in the app's folder; a second copy doubled the space used.
**Migration**: Copies already in the gallery are left alone.

### Requirement: Storage directory created once at startup
**Reason**: The folder is created when an image is saved.
**Migration**: None.
