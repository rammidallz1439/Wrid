# Wrid 0.8.0.1 – Chapter selector compile fix

- Fixed a JavaFX compilation error caused by calling the unsupported `refresh()` method on `ComboBox<Chapter>`.
- Chapter selector items are now refreshed from the project's chapter list while retaining the selected chapter.
- Chapter rename updates both the sidebar list and editor dropdown without triggering an unintended chapter switch.
