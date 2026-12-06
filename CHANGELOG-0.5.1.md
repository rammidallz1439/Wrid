# Wrid 0.5.1

## Editor selection and navigation update

- Connects the manuscript WebView selection to the native JavaFX `font-family-menu-button` ComboBox.
- Displays the computed font family for a caret position or a single-font text selection.
- Displays `Mixed` when the selected text spans multiple font families.
- Refreshes the font display after switching chapters.
- Adds a searchable Go to chapter dialog (`Ctrl+Alt+J`).
- Adds previous/next chapter shortcuts (`Ctrl+Alt+Up` and `Ctrl+Alt+Down`).
- Keeps the existing WebView undo/redo key handling in place.

The font dropdown type-ahead behaviour is not claimed as fixed in this release.
