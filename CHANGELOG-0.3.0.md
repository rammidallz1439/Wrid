# Wrid 0.3.0 — Writing workflow batch

## Added
- Book-wide word and character statistics, chapter word count and estimated reading time.
- Configurable daily word goal with saved daily progress.
- Find next, replace current match and replace all in the current chapter.
- Chapter rename, move up, move down and delete actions. A book always retains at least one chapter.
- Ctrl+F and Ctrl+H open Find and Replace; Ctrl+S remains Save.

## Preserved
- Existing rich-text editor and native HTMLEditor toolbar.
- Existing undo/redo keyboard handling was not changed.
- Existing autosave, themes, project format and window behaviour were not intentionally changed.

## Notes
- Find/replace uses the embedded editor document's selection and editing commands to retain surrounding rich-text formatting.
- Daily goal progress is tracked per `.wrid` project and resets when the calendar date changes.
- Font dropdown type-ahead remains a separate known issue and is not addressed in this batch.
