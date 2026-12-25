# drawing-save (delta)

## MODIFIED Requirements

### Requirement: Save recognizes before counting
Save SHALL run digital ink recognition on each drawn slate before updating the counter.

### Requirement: PNG optional
PNG files SHALL be written only when `savePngEnabled` is true in user preferences (default false).

### Requirement: Save clears slates
After Save completes processing, both slates SHALL be cleared.