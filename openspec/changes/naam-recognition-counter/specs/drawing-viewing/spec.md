# drawing-viewing (delta)

## ADDED Requirements

### Requirement: Viewers gated
The grid and recycler viewers SHALL be reachable from the capture menu only while PNG saving is on.

#### Scenario: PNG saving off
- **WHEN** PNG saving is off
- **THEN** the capture menu shows neither View item nor Print

### Requirement: Whole image in each cell
Both viewers SHALL show each saved image whole and twice as wide as it is high, and SHALL load a reduced size in the background.

#### Scenario: Many images
- **WHEN** the user scrolls through 1000 images
- **THEN** each cell shows its own image without overlapping its neighbours

## MODIFIED Requirements

### Requirement: Viewers are read-only
Both viewers SHALL NOT offer delete, share, zoom or export actions. The grid viewer SHALL offer Print.

#### Scenario: Viewer open
- **WHEN** a viewer is open
- **THEN** no action that changes the drawings is available

## REMOVED Requirements

### Requirement: Missing directory is not handled
**Reason**: A missing folder is now shown as an empty list.
**Migration**: None.

### Requirement: Recycler image sizing
**Reason**: Replaced by "Whole image in each cell".
**Migration**: None.
