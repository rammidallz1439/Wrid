# Wrid 0.2.5 — Font type-ahead and undo/redo

- Intercepts font-search keyboard input at the JavaFX Scene level while the
  native HTMLEditor font-family ComboBox popup is open.
- Supports A–Z and 0–9, multi-character prefix searching, and wraparound.
- Handles Ctrl+Z and Ctrl+Y at Scene level while focus is inside HTMLEditor.
- Executes undo/redo in the active WebView document.

Compile and verify on the target Windows JavaFX runtime before merging.
