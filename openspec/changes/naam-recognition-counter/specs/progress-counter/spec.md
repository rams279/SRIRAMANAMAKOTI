# progress-counter (delta)

## ADDED Requirements

### Requirement: One total per japa name
The app SHALL keep a separate stored total for each japa name. Totals SHALL survive restarts and SHALL NOT depend on PNG files. Switching a name off SHALL keep its total.

#### Scenario: App restarted
- **WHEN** the app is closed and opened again
- **THEN** every total is unchanged

#### Scenario: Name switched off and on
- **WHEN** a name with a total of 5 is switched off and later on again
- **THEN** its total is still 5

### Requirement: Count increments on recognized match
On Save, each drawn slate that is recognized as a switched-on japa name SHALL add 1 to that name's total, so one Save adds at most 2.

#### Scenario: Both slates match
- **WHEN** both slates hold "Sri Rama" and that name is on
- **THEN** the Sri Rama total goes up by 2

#### Scenario: Name is switched off
- **WHEN** a slate is recognized as a name that is off
- **THEN** no total changes and the status line says the name is switched off

### Requirement: All totals on request
Tapping the count on the capture screen SHALL list the totals of all names that are on or have a total above 0.

#### Scenario: User taps the count
- **WHEN** the user taps the count
- **THEN** a list with one total per name is shown

### Requirement: Old total imported once
The single total of earlier versions SHALL move once to the name that was the target. If no total was stored, that name SHALL start from the number of saved PNG files.

#### Scenario: Old total present
- **WHEN** the app starts with an old total of 42 for Sri Rama
- **THEN** the Sri Rama total is 42 and the old total is removed

## MODIFIED Requirements

### Requirement: Counter display
The capture screen SHALL display `<name>: <total> / 10000000` for the last counted name, or for the first switched-on name when that one is off or nothing was counted yet. It SHALL update when the screen opens and after each Save.

#### Scenario: Screen opens
- **WHEN** the capture screen starts
- **THEN** the counter text shows the name, its current total and the fixed goal 10000000

## REMOVED Requirements

### Requirement: Count derived from files in the storage folder
**Reason**: Totals are stored on their own; PNG files are optional.
**Migration**: The number of existing files is imported once.

### Requirement: Count cached in memory
**Reason**: Totals are read from app preferences.
**Migration**: None.

### Requirement: Count increments when a file name is generated
**Reason**: Only recognized writing counts.
**Migration**: None.
