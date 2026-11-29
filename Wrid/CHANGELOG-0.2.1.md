# Wrid 0.2.1 — Window focus fix

## Fixed
- Theme switching now replaces the stylesheet on the existing JavaFX Scene.
- Updating book details now updates the existing title label and window title.
- These actions no longer rebuild the editor scene, avoiding unnecessary window state/focus disruption.

## Upgrade
Import this project as a Gradle project in Eclipse, or copy the changed `WridApplication.java`
into your existing repository. Keep your `.git` directory and personal `.wrid` book files.
