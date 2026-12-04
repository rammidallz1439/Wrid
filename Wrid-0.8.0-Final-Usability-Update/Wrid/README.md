# Wrid — Writing Studio

Version: 0.6.0

Wrid is a JavaFX desktop writing application. This project is configured for Java 25 and Gradle 9.9.3.

## Requirements

- Windows 10/11 (the supplied Eclipse project can also be opened on other desktop OSes)
- JDK 25
- Eclipse IDE with Buildship / Gradle support, or a terminal

## Open in Eclipse

1. Extract the ZIP to a normal development folder.
2. In Eclipse, choose **File → Import → Gradle → Existing Gradle Project**.
3. Select the extracted `Wrid` project root (the folder containing `settings.gradle.kts`).
4. Set the Gradle JVM to JDK 25 in **Window → Preferences → Gradle**.
5. Finish the import and allow Gradle to synchronize.
6. Open the Gradle Tasks view and run **application → run**.

Do not use **Run As → Java Application** for this JavaFX application. The Gradle `run` task supplies the JavaFX modules, including `javafx.web` used by the rich-text editor.

## Run from PowerShell

Open PowerShell in the folder containing `gradlew.bat` and run:

```powershell
.\gradlew.bat run
```

Build and test:

```powershell
.\gradlew.bat clean build
```

## Current features

- Create a new `.wrid` book project and open an existing project.
- Edit chapter titles and manuscript content.
- Rich text editing through JavaFX HTMLEditor, including its built-in formatting toolbar.
- Bold, italic, underline, font selection, font size, text alignment and list formatting provided by the editor toolbar.
- Chapter navigation, adding, renaming, reordering and deleting chapters (a book must retain at least one chapter).
- Private per-chapter notes for research and planning; notes are saved in the project but excluded from manuscript exports.
- Focus mode hides the top toolbar, chapter sidebar and status bar; press Escape to return to the full workspace.
- Find next, replace current match and replace all within the current chapter (Ctrl+F / Ctrl+H).
- Book-wide word and character totals, current-chapter word count and estimated reading time.
- Configurable daily writing goal with progress tracking saved in the `.wrid` project.
- Title, copyright and automatically generated contents pages.
- Light and dark themes.
- Local project saving and debounced autosave.
- Ctrl+S save shortcut.
- Chapter navigator with title filtering (Go to chapter… or Ctrl+Alt+J).
- Previous/next chapter keyboard navigation (Ctrl+Alt+Up / Ctrl+Alt+Down).
- Font-family toolbar display follows the caret or selection; mixed-font selections are labelled Mixed. The native ComboBox lookup is retried after the editor skin is created and its display cell shows the current value.
- Live word count for the currently displayed chapter and book-wide writing statistics.
- Plain-text manuscript export.
- Persistent book layout settings: A5, A4, Letter and 6 × 9 inch page sizes; independent page margins; body font and size; line spacing; paragraph spacing; first-line indentation; page numbers and optional running book-title header.
- PDF export with paginated pages, title/copyright/contents pages, chapter starts, page numbers and configured margins/typography.
- Editable DOCX export with configured page size, margins, typography and basic bold/italic/underline formatting retained from chapter HTML.
- EPUB 3 export with a valid EPUB package structure, title/copyright/contents pages, navigation document, chapter files and sanitized rich-text HTML.
- Export menu for PDF, Word DOCX, EPUB and TXT.

## Project data

A `.wrid` file is a JSON-based local project file. Chapter content is stored as HTML so basic rich-text formatting can be preserved. The plain-text chapter field is also retained for compatibility and text export.

Older `.wrid` files that contain plain text but no HTML chapter content are loaded by converting their text into simple HTML paragraphs.

See [CHANGELOG.md](CHANGELOG.md) for the project history and [CHANGELOG-0.6.0.md](CHANGELOG-0.6.0.md) for this update.

## Windows installer

The Gradle build includes a `jpackageApp` task. Creating an EXE installer requires a Windows JDK 25 installation and WiX Toolset 3.x available on PATH.

```powershell
.\gradlew.bat jpackageApp
```

The installer output is written to `build/installer/`.

## Important scope note

This is an early working milestone, not yet a complete production publishing suite. Advanced grammar checking, spell-check dictionaries, robust recovery/version history, Advanced grammar checking, spell-check dictionaries, robust recovery/version history, and full production hardening remain planned work.


## Wrid 0.5.0 – Professional Writing Tools

This update adds:

- A **Writing check** action (also available with `Ctrl+Shift+G`). It sends the current chapter to LanguageTool's public online API only after the user confirms that the chapter text may be sent for analysis. The request is limited to 20,000 characters and uses English (UK).
- A review list for spelling and grammar suggestions, with an option to apply the first suggested replacement for a selected issue.
- Font-family toolbar synchronisation when the caret or text selection changes, where the selected text has a matching single font family. Mixed or unsupported font selections are not forced to a false value.
- Paragraph style shortcuts: `Ctrl+1` for Heading 1, `Ctrl+2` for Heading 2, and `Ctrl+0` for normal paragraph text.

The online writing check is optional. Do not use it for confidential manuscript text unless you are comfortable sending that text to the external LanguageTool service.


## Wrid 0.7.0 – Font defaults and story planning

- New and unformatted manuscript content defaults to Times New Roman.
- The native font-family selector is initialized to Times New Roman and refreshed from the editor selection.
- Selection changes report the detected font family, or Mixed for multiple families.
- Added a persistent Story Planning workspace with Outline, Characters, Scenes and Research tabs.
- Story planning is stored in the Wrid project file and remains separate from exported manuscript chapters.

Existing project files remain compatible; older projects receive an empty story-planning workspace when loaded.


## Wrid 0.7.0 – Font defaults and story planning

- Defines Times New Roman as the default family for new and unformatted manuscript content.
- Initializes the native HTMLEditor font-family selector to Times New Roman and refreshes it from the current caret/selection.
- Displays Mixed when a selection spans multiple font families.
- Adds a persistent Story Planning dialog with Outline, Characters, Scenes and Research tabs.
- Story-planning data is stored in the `.wrid` project and remains separate from manuscript chapter text and exports.

Older `.wrid` projects remain compatible; missing story-planning data is initialized when accessed.
