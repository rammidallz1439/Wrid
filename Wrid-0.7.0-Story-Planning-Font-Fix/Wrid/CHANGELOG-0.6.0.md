# Wrid 0.6.0 — Writing Workspace & Organisation

## Font-family display reliability

- Repeatedly locates the native JavaFX HTMLEditor font-family ComboBox after the editor skin is created.
- Uses a value-aware button cell so the selected family is displayed even when it is not one of the preset ComboBox items.
- Reads the active font through the WebKit `fontName` editing command and falls back to computed styles in the editable document/iframe.
- Refreshes after caret movement, text selection, typing, editor focus and chapter changes.
- Displays `Mixed` for selections that contain more than one detected family.
- Leaves the native HTMLEditor toolbar in place.

## Focus mode

- Adds a Focus mode control to hide the book sidebar, top toolbar and status bar while writing.
- Press Escape to leave Focus mode.
- Focus mode changes the existing layout in place and does not rebuild the Scene.

## Chapter notes

- Adds private notes to each chapter for research, scene ideas and reminders.
- Notes are saved inside the `.wrid` project file and restored when the book is reopened.
- The chapter list marks chapters that contain notes.
- Notes are kept separate from manuscript content and are not included in book exports.

## Compatibility and preservation

- Existing `.wrid` projects remain readable; chapters without a notes field load with empty notes.
- Existing autosave, undo/redo, writing check, find/replace, chapter navigation and publishing features are retained.
- Font dropdown type-ahead is not claimed as fixed in this release.
