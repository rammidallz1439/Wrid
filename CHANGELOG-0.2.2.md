# Wrid 0.2.2 — Editor and window fixes

## Changes
- Added an explicit Body Text paragraph style alongside Heading 1–3.
- Added a dedicated editable font-family search control outside the manuscript WebView.
  Typing a font name in this field is directed to the selector rather than the manuscript.
- Changed welcome/editor navigation to replace the root of one persistent JavaFX Scene
  instead of creating and assigning a new Scene for every screen.
- Set a sensible initial window size and center the window once at startup.

## Notes
- The built-in HTMLEditor toolbar remains available. Use the new dedicated Font selector
  for searchable font entry.
- Verify the exact maximize behaviour on the target Windows machine after importing.
