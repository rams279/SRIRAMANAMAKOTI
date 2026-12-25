# welcome-entry Specification

## Purpose
Current-state behaviour of the app launch screen and its navigation to the capture screen. Describes existing behaviour only.

## Requirements

### Requirement: Welcome screen is the launcher entry point
The app SHALL present `SriRamaJayamWelcomeActivity` as its only launcher activity, locked to portrait orientation, displaying a full-screen image.

Source: `AndroidManifest.xml` (MAIN/LAUNCHER filter), `SriRamaJayamWelcomeActivity.onCreate`, `activity_sri_rama_jayam_welcome.xml`.

#### Scenario: App is launched
- **WHEN** the user launches the app
- **THEN** the welcome screen with the full-screen image is shown in portrait orientation

### Requirement: Tapping the welcome image opens the capture screen
The welcome screen SHALL start `CaptureSriRama` when the user taps the welcome image.

Source: `activity_sri_rama_jayam_welcome.xml` (`onClick="Action"`), `SriRamaJayamWelcomeActivity.Action`.

#### Scenario: User taps the image
- **WHEN** the user taps anywhere on the welcome image
- **THEN** the capture screen is started and the welcome screen remains on the back stack

### Requirement: About menu on welcome screen
**[NEEDS CLARIFICATION]** A menu resource `welcome_menu.xml` defines an "About" item, but `SriRamaJayamWelcomeActivity` does not inflate it, so no About action exists at runtime. Whether an About function is intended is unknown.

Source of uncertainty: unused resource `menu/welcome_menu.xml`; no `onCreateOptionsMenu` in the activity.

#### Scenario: Welcome screen menu
- **WHEN** the welcome screen is displayed
- **THEN** no About or menu action is available (current behaviour)
