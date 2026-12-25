# drawing-viewing Specification

## Purpose
Current-state behaviour of the two screens that display saved drawings: a grid viewer and a recycler viewer. Describes existing behaviour only.

## Requirements

### Requirement: Grid viewer lists saved drawings
`ViewNamaActivity` SHALL display every entry in the app storage directory in a grid with auto-fit columns of 73dp, locked to portrait, decoding each image synchronously when its cell is created.

Source: `ViewNamaActivity`, `SriramaViewAdapter.getView`, `activity_view_nama.xml`.

#### Scenario: Folder contains drawings
- **WHEN** the user opens the grid viewer
- **THEN** each file in the folder is shown as one cell, in the order returned by the file system listing

### Requirement: Recycler viewer lists saved drawings
`ViewNamaRecyclerScrollingActivity` SHALL display every entry in the app storage directory in a 7-column staggered vertical grid, decoding each image on a background task and cancelling a task when its view is rebound to a different file.

Source: `ViewNamaRecyclerScrollingActivity`, `SriramaRecyclerViewAdapter`, `BitmapWorkerTask`.

#### Scenario: Folder contains drawings
- **WHEN** the user opens the recycler viewer
- **THEN** each file appears as an image that loads asynchronously

### Requirement: Viewers are read-only
Both viewers SHALL NOT offer delete, share, zoom, print or export actions; their action bars SHALL contain no items.

Source: `activity_nama_view_action_menu.xml` (all items commented out).

**[NEEDS CLARIFICATION]** Whether such actions are wanted. Source of uncertainty: commented-out print, settings and help items; unused print strings.

#### Scenario: Viewer open
- **WHEN** a viewer is open
- **THEN** no actions are available on the drawings

### Requirement: Grid item tap shows a toast
Tapping a grid cell SHALL display a toast built from `R.string.SriRama + position`, which adds an integer to a resource ID.

Source: `ViewNamaActivity.prepareGridView`.

**[NEEDS CLARIFICATION]** The intended toast text. Source of uncertainty: the expression does not produce the label "SriRama" followed by the position. Actual displayed text not observed.

#### Scenario: User taps a cell
- **WHEN** the user taps a grid cell
- **THEN** a long-duration toast is shown (text as computed by the expression above)

### Requirement: Grid refresh on resume
On resume, the grid viewer SHALL fetch a fresh file list and set it on the adapter.

Source: `ViewNamaActivity.onResume`.

**Assumption requiring validation:** the code does not call `notifyDataSetChanged`, so whether newly saved files appear without reopening the screen is not verified.

#### Scenario: Return to viewer
- **WHEN** the grid viewer resumes
- **THEN** the adapter's file list is replaced by the current directory listing

### Requirement: Missing directory is not handled
If the storage directory cannot be listed, the grid viewer SHALL fail with a NullPointerException on reading the item count, and the recycler viewer SHALL fail likewise when its item count is read.

Source: `SriramaViewAdapter.getCount`, `SriramaRecyclerViewAdapter.getItemCount`, `SriramaUtility.getFilesList`.

**Assumption requiring validation:** exact crash behaviour not observed at runtime.

#### Scenario: Directory missing
- **WHEN** a viewer is opened and the directory listing is null
- **THEN** a NullPointerException is thrown (code-level)

### Requirement: Recycler image sizing
The recycler viewer SHALL set image views to 200x100 layout pixels and SHALL pass the resource IDs `R.dimen.image_w` and `R.dimen.image_h` where pixel sizes are expected, both when setting max sizes and when computing the bitmap sample size.

Source: `SriramaRecyclerViewAdapter.ViewHolder`, `BitmapWorkerTask.calculateInSampleSize`; `dimens.xml` (200dp, 100dp).

**[NEEDS CLARIFICATION]** Intended image size and downsampling. Source of uncertainty: the code uses resource IDs, not dimension values.

#### Scenario: Large image loaded
- **WHEN** a saved image is decoded in the recycler viewer
- **THEN** the sample size is computed against resource-ID values rather than 200x100
