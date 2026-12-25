# progress-counter Specification

## Purpose
Current-state behaviour of the progress counter shown on the capture screen ("N / 10000000"). Describes existing behaviour only.

## Requirements

### Requirement: Counter display
The capture screen SHALL display the text `<count> / 10000000` in white at 15sp, updated when the screen starts and after each successful slate save.

Source: `CaptureSriRama.onStart`, `CaptureSriRama.setCountText`, `SriramaUtility.getCount`.

#### Scenario: Screen opens
- **WHEN** the capture screen starts
- **THEN** the counter text shows the current count and the fixed goal 10000000

### Requirement: Count derived from files in the storage folder
The initial count SHALL equal the number of entries in the app storage directory, including entries that are not app-created PNGs. The count SHALL be 0 if the directory cannot be listed.

Source: `SriramaUtility.setCounter`, `refreshFileList`.

**[NEEDS CLARIFICATION]** Whether the count should be stored independently of files and whether non-drawing files should count. Source of uncertainty: the file count doubles as the business count.

#### Scenario: Folder with 5 files
- **WHEN** the process starts and the folder contains 5 entries
- **THEN** the counter shows 5

### Requirement: Count cached in memory
After the count is loaded and is non-zero, the app SHALL keep it in memory for the life of the process and SHALL NOT re-read the directory; it SHALL re-read only while the cached value is 0.

Source: `SriramaUtility.getCount`, `setCounter`.

#### Scenario: Files deleted externally
- **WHEN** files are deleted outside the app while the process is alive and the cached count is non-zero
- **THEN** the displayed count does not change until the process restarts

### Requirement: Count increments when a file name is generated
The in-memory count SHALL be incremented each time a new file name is generated, before the file is written, so a failed write still increments it.

Source: `SriramaUtility.getNewFile`.

**[NEEDS CLARIFICATION]** Whether failed saves should be counted. Source of uncertainty: increment precedes the write.

#### Scenario: Write fails after name generated
- **WHEN** a save fails after `getNewFile` was called
- **THEN** the in-memory count is one higher than the number of files written

### Requirement: Fixed goal without completion behaviour
The goal 10000000 SHALL be a constant, and the app SHALL NOT implement any behaviour when the count reaches or exceeds it.

Source: `SriramaUtility.mSRIRAMAKOTIValue`; `strings.xml` (`SriRamaKotiValue`, unused in the traced code).

**[NEEDS CLARIFICATION]** Meaning of one count (a slate, a repetition, or other) and what should happen at completion. Source of uncertainty: no documentation or code.

#### Scenario: Count reaches goal
- **WHEN** the count reaches 10000000
- **THEN** no special behaviour occurs (code-level; not exercised)
