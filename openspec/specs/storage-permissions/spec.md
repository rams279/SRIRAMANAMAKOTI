# storage-permissions Specification

## Purpose
Current-state behaviour of the declared and requested storage permissions. Describes existing behaviour only.

## Requirements

### Requirement: Declared permissions
The manifest SHALL declare `WRITE_EXTERNAL_STORAGE`, `READ_EXTERNAL_STORAGE` and `BIND_PRINT_SERVICE`.

Source: `AndroidManifest.xml`.

**[NEEDS CLARIFICATION]** Why `BIND_PRINT_SERVICE` is declared. Source of uncertainty: no print code exists in the repository.

#### Scenario: Manifest inspected
- **WHEN** the manifest is read
- **THEN** the three permissions above are present

### Requirement: Runtime permission request on capture screen start
When the capture screen is created and either permission flag is false, the app SHALL request the write permission and then the read permission as two separate requests if not already granted, and SHALL set the corresponding in-memory flag to true when granted.

Source: `CaptureSriRama.initializeSriRamaSlates`, `seekPermission`, `onRequestPermissionsResult`.

#### Scenario: Permissions not yet granted
- **WHEN** the capture screen opens and neither permission is granted
- **THEN** a write permission request and a read permission request are issued

#### Scenario: Permissions already granted
- **WHEN** the capture screen opens and both are granted
- **THEN** both flags are set to true without a dialog

### Requirement: Denial handling
If a permission request is denied or cancelled, the app SHALL set the corresponding flag to false and SHALL NOT show a rationale or guidance; the only user feedback SHALL be the Save failure toast.

Source: `CaptureSriRama.onRequestPermissionsResult`.

**[NEEDS CLARIFICATION]** Desired behaviour when permission is denied. Source of uncertainty: none implemented.

#### Scenario: User denies write permission
- **WHEN** the user denies the write permission and later selects Save
- **THEN** the toast "Save Permission not granted" is shown

### Requirement: Viewers do not check permissions
The viewer screens SHALL NOT check or request storage permissions.

Source: `ViewNamaActivity`, `ViewNamaRecyclerScrollingActivity`.

#### Scenario: Viewer opened without read permission
- **WHEN** a viewer is opened while the read permission is not granted
- **THEN** no permission check or request occurs

### Requirement: Scoped storage not addressed
**[NEEDS CLARIFICATION]** The app uses `Environment.getExternalStorageDirectory()` with `targetSdkVersion 23`. Behaviour on Android 10 and later was not verified and is not specified here. Source of uncertainty: no device or emulator run; `app/build.gradle`, `SriramaUtility`.

#### Scenario: Modern Android device
- **WHEN** the app runs on Android 10 or later
- **THEN** behaviour is unspecified (not verified)
