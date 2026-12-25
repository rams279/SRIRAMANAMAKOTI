# drawing-capture Specification

## Purpose
Current-state behaviour of the capture screen where the user hand-draws on two slates and uses the action bar commands Save, Clear, and View. Describes existing behaviour only.

## Requirements

### Requirement: Two drawing slates
The capture screen SHALL display two independent white drawing slates stacked vertically, and the user SHALL be able to draw on each with a finger as a blue stroke of width 10.

Source: `CaptureSriRama.initializeSriRamaSlates`, `CaptureSriRama.SriRama` constructor, `activity_capture_sri_rama.xml`.

#### Scenario: User draws on a slate
- **WHEN** the user touches and drags on a slate
- **THEN** a blue line following the finger path is drawn on that slate only

### Requirement: Slate becomes saveable on any touch
A slate SHALL be marked as saveable as soon as it receives any touch event, whether or not a stroke is drawn.

Source: `CaptureSriRama.SriRama.onTouchEvent` (sets save flag before inspecting the action).

**[NEEDS CLARIFICATION]** Whether a slate that was only tapped, or is otherwise blank, should be saveable. Source of uncertainty: no content validation exists in code; intent unknown.

#### Scenario: Tap without drawing
- **WHEN** the user taps a slate without moving the finger
- **THEN** the slate is marked saveable

### Requirement: Clear action
The Clear action SHALL reset the drawing path and the saveable flag of both slates and SHALL show the toast "Cleared", regardless of whether anything was drawn.

Source: `CaptureSriRama.onOptionsItemSelected`, `onClear`, `SriRama.clear`.

#### Scenario: Clear with drawings
- **WHEN** the user selects Clear
- **THEN** both slates become empty and the toast "Cleared" is shown

#### Scenario: Clear with nothing drawn
- **WHEN** the user selects Clear while both slates are empty
- **THEN** the toast "Cleared" is still shown

### Requirement: Action bar commands
The capture screen action bar SHALL always show four items: Save (titled "Save N Clear"), Clear, View, and a second item also titled "View" using the same icon.

Source: `activity_capture_srirama_action_menu.xml`, `CaptureSriRama.onOptionsItemSelected`.

**[NEEDS CLARIFICATION]** Why two View items with identical title and icon exist and which is intended. Source of uncertainty: duplicate menu entries.

#### Scenario: First View item selected
- **WHEN** the user selects the first View item
- **THEN** `ViewNamaActivity` (grid viewer) is opened

#### Scenario: Second View item selected
- **WHEN** the user selects the second View item
- **THEN** `ViewNamaRecyclerScrollingActivity` (recycler viewer) is opened

### Requirement: Portrait orientation and no title bar
The capture screen SHALL be locked to portrait orientation in code and SHALL request no window title.

Source: `CaptureSriRama.onCreate`.

#### Scenario: Device is rotated
- **WHEN** the device is rotated to landscape while the capture screen is shown
- **THEN** the screen remains in portrait orientation
