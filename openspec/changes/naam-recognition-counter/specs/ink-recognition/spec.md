# ink-recognition (delta)

## ADDED Requirements

### Requirement: On-device recognition
The app SHALL recognize handwriting on the device with ML Kit Digital Ink Recognition. Only the model download SHALL need a network connection.

#### Scenario: Phone is offline
- **WHEN** the model of the chosen language is downloaded and the phone is offline
- **THEN** Save still recognizes and counts

### Requirement: User-selected language
Recognition SHALL use the one language chosen in setup or Settings: English, Hindi, Telugu, Tamil, Kannada, Malayalam, Marathi, Bengali, Gujarati, Punjabi or Odia.

#### Scenario: Hindi chosen
- **WHEN** the chosen language is Hindi and the user writes "गोविंद"
- **THEN** the slate is recognized as Govinda

### Requirement: Name detected from the writing
The app SHALL detect which catalog name was written, without the user choosing it before writing. When the text holds more than one catalog name, the longest SHALL be used.

#### Scenario: Two names on two slates
- **WHEN** "Sri Rama" is on slate 1 and "Govinda" is on slate 2, and both names are on
- **THEN** each name's total goes up by 1

#### Scenario: Longer name
- **WHEN** the user writes "Sri Rama Jayam"
- **THEN** it is detected as Sri Rama Jayam and not as Sri Rama

### Requirement: Full name required
A slate SHALL match only when it holds every word of a name. Part of a name SHALL NOT match.

#### Scenario: Rama alone
- **WHEN** the user writes only "Rama"
- **THEN** the slate is not counted and the status line shows what was read

#### Scenario: Sri Sai
- **WHEN** the user writes "Sri Sai" and that name is on
- **THEN** the slate is counted for Sri Sai
