# print-sheet-1008 (delta)

## ADDED Requirements

### Requirement: A4 grid
Print SHALL lay out up to 1008 saved images on one A4 portrait page, in 18 columns and 56 rows.

#### Scenario: Full sheet
- **WHEN** 1008 or more images were not printed yet
- **THEN** the next 1008 are laid out on one page

### Requirement: Gated on PNG mode
Print SHALL be available only while PNG saving is on, and SHALL say so when there is no new image to print.

#### Scenario: Nothing new
- **WHEN** every saved image was already printed
- **THEN** no print dialog opens and a message says there are no new images

### Requirement: Partial sheet
If fewer than 1008 images were not printed yet, the app SHALL ask before printing a partial sheet.

#### Scenario: Two images left
- **WHEN** 1010 images exist and 1008 were printed
- **THEN** the app asks whether to print the remaining 2

### Requirement: Position moves only after printing
The next sheet SHALL start after the last images that were sent to a printer or saved as PDF. A cancelled print SHALL NOT move the position.

#### Scenario: Print cancelled
- **WHEN** the user cancels the print dialog
- **THEN** the next print offers the same images again
