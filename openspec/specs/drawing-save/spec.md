# drawing-save Specification

## Purpose
Current-state behaviour of saving slate drawings as PNG files to external storage and the device gallery. Describes existing behaviour only, including behaviour that may be unintended.

## Requirements

### Requirement: Save processes each slate independently
On Save, the app SHALL attempt to save slate 1 and slate 2 separately; a slate that is not marked saveable SHALL NOT be saved and SHALL produce the toast "Write SriRama-1 and touch Save" (slate 1) or "Write SriRama-2 and touch Save" (slate 2).

Source: `CaptureSriRama.onSave`.

#### Scenario: Only slate 1 drawn
- **WHEN** the user draws on slate 1 only and selects Save
- **THEN** slate 1 is saved, "Saved - 1" is shown, and the toast "Write SriRama-2 and touch Save" is shown for slate 2

#### Scenario: Both slates drawn
- **WHEN** the user draws on both slates and selects Save
- **THEN** two files are saved, one per slate

### Requirement: Saved file format and location
Each saved slate SHALL be written as a PNG (quality 100, RGB_565 bitmap) into the directory `<external storage root>/<app_name>/`, where `app_name` is "SRI RAMA NAMA KOTI", with the file name `<app_name>_<epoch milliseconds>_<counter>.png`.

Source: `SriramaUtility` constructor and `getNewFile`, `CaptureSriRama.SriRama.save`, `strings.xml` (`app_name`).

#### Scenario: Successful save
- **WHEN** a saveable slate is saved with write permission granted and the directory present
- **THEN** a PNG file with the pattern above exists in the app directory

### Requirement: Save always clears both slates
After Save finishes, the app SHALL clear both slates, including when a slate failed to save.

Source: `CaptureSriRama.onSave` (unconditional `onClear()`).

**[NEEDS CLARIFICATION]** Whether a failed save should keep the drawing. Source of uncertainty: unconditional clear after failure.

#### Scenario: Save fails because permission is not granted
- **WHEN** the user selects Save without write permission
- **THEN** the toast "Save Permission not granted" is shown and the slates are cleared

### Requirement: Write permission required to save
A slate save SHALL fail and return false if the in-memory write permission flag is not set.

Source: `CaptureSriRama.SriRama.save`.

#### Scenario: Permission flag not set
- **WHEN** Save is selected and the write permission flag is false
- **THEN** no file is written and the toast "Save Permission not granted" is shown

### Requirement: Single failure message
Any exception during file write or gallery insert SHALL cause the save to return false, and the user SHALL see the same toast "Save Permission not granted" regardless of the cause.

Source: `CaptureSriRama.SriRama.save` (catch-all), `CaptureSriRama.onSave`.

**[NEEDS CLARIFICATION]** Whether distinct error messages are wanted. Source of uncertainty: one message covers permission, disk, and gallery failures.

#### Scenario: Gallery insert fails after file written
- **WHEN** the PNG file is written but `MediaStore.Images.Media.insertImage` throws
- **THEN** the save reports failure although the file exists

### Requirement: Gallery copy
After writing the file, the app SHALL also insert the image into the system gallery via `MediaStore.Images.Media.insertImage` with title "title", producing a second copy of each saved drawing.

Source: `CaptureSriRama.SriRama.save`.

**[NEEDS CLARIFICATION]** Whether the gallery copy is intended. Source of uncertainty: no comment or requirement documents it.

#### Scenario: Successful save
- **WHEN** a slate is saved successfully
- **THEN** the image appears both in the app folder and in the device gallery

### Requirement: Storage directory created once at startup
The app SHALL attempt to create the storage directory only when the `SriramaUtility` singleton is first created, and SHALL NOT retry later in the same process.

Source: `SriramaUtility` constructor and `makeApplicationDir` (called only from the constructor).

**Assumption requiring validation:** on first run, if the directory cannot be created before permission is granted, saves in that process may fail. Not verified on a device.

#### Scenario: Directory missing after startup
- **WHEN** the directory did not exist and could not be created at startup
- **THEN** the app does not retry creating it (code-level behaviour)
