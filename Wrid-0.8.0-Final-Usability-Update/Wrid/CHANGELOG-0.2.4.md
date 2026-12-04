# Wrid 0.2.4 — Font type-ahead and undo/redo

## Changes
- Replaced the ineffective JavaFX ComboBox workaround with keyboard handling
  installed inside HTMLEditor's WebView document.
- Font dropdown type-ahead now listens on the actual HTML font-family select:
  typing a letter while that control is focused jumps to a matching font.
- Added Ctrl+Z undo and Ctrl+Y redo handling to the editor document and its
  same-origin editing iframe, preserving the browser editor undo stack.
- Kept the single native HTMLEditor toolbar; no duplicate formatting row.

## Important testing
JavaFX HTMLEditor's internal toolbar markup varies by runtime. Verify font
navigation and undo/redo on the target Windows/JDK/JavaFX installation before
merging this update.
