# ink-recognition

## Requirements

### Requirement: On-device recognition
The app SHALL use ML Kit Digital Ink Recognition with downloadable language models.

### Requirement: User-selected language
Recognition SHALL use the language tag chosen in settings (en, hi, ta, te, kn families).

### Requirement: Matcher uses catalog
Matches SHALL be evaluated only against aliases for the selected target phrase id.