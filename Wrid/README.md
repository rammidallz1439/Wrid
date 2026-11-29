# Wrid — Writing Studio

Version: 0.4.0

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
- Find next, replace current match and replace all within the current chapter (Ctrl+F / Ctrl+H).
- Book-wide word and character totals, current-chapter word count and estimated reading time.
- Configurable daily writing goal with progress tracking saved in the `.wrid` project.
- Title, copyright and automatically generated contents pages.
- Light and dark themes.
- Local project saving and debounced autosave.
- Ctrl+S save shortcut.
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

See [CHANGELOG.md](CHANGELOG.md) for the 0.4.0 publishing update.

## Windows installer

The Gradle build includes a `jpackageApp` task. Creating an EXE installer requires a Windows JDK 25 installation and WiX Toolset 3.x available on PATH.

```powershell
.\gradlew.bat jpackageApp
```

The installer output is written to `build/installer/`.

## Important scope note

This is an early working milestone, not yet a complete production publishing suite. Advanced grammar checking, spell-check dictionaries, robust recovery/version history, Advanced grammar checking, spell-check dictionaries, robust recovery/version history, and full production hardening remain planned work.
