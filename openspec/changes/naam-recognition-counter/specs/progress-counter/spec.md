# progress-counter (delta)

## MODIFIED Requirements

### Requirement: Counter display
The capture screen SHALL display `<count> / 10000000` from `CounterStore`, not from PNG file count.

### Requirement: Count increments on recognized match
The count SHALL increase by 1 per slate on Save when ink recognition matches the selected catalog target for that slate (max +2 per Save).

### Requirement: Counter persisted independently
`totalCount` SHALL be stored in app preferences and survive process restarts regardless of PNG files.