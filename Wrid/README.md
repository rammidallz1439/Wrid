# Wrid — Writing Studio

Wrid is a local-first desktop writing application prototype built with Java 25, JavaFX and Gradle.

## Included in this project

- Create and open `.wrid` book projects
- Book metadata: title, author and copyright text
- Chapter creation and chapter navigation
- Manuscript editor with word count
- Local autosave and explicit Save (`Ctrl+S`)
- Generated title, copyright and contents page previews
- Light and dark themes
- Plain-text manuscript export
- Windows packaging task using `jpackage`

## Important scope note

This is a functional starter/MVP, not yet a complete production publishing suite. Rich-text styling, spell-checking, grammar-checking, EPUB/DOCX/PDF book layout, robust version history, backup management and extensive automated tests remain future milestones. The generated front-matter pages are currently previews and are not yet independently editable or included in a print-layout export.

## Requirements

- JDK 25 (a full JDK, not only a JRE)
- Gradle 8.14+ or 9.x, or Eclipse Buildship
- Internet access on first build so Gradle can download dependencies
- Eclipse IDE with Buildship / Gradle support (optional)

## Open in Eclipse

1. Extract the `Wrid` folder somewhere convenient.
2. In Eclipse choose **File → Import → Gradle → Existing Gradle Project**.
3. Select the extracted `Wrid` folder and finish the import.
4. Confirm Eclipse is using JDK 25: **Window → Preferences → Java → Installed JREs**.
5. Right-click the project → **Gradle → Refresh Gradle Project**.
6. Open the Gradle Tasks view and run **application → run**, or use a terminal in the project folder:

   ```powershell
   gradle run
   ```

If you have a Gradle wrapper installed/generated for the project, you can use `gradlew run` instead.

## Build a Windows installer (.exe)

1. Install a full JDK 25 and make sure `java` and `jpackage` are on `PATH`.
2. Install WiX Toolset 3.x and make sure its tools are on `PATH` (required by `jpackage` for an EXE installer).
3. From PowerShell in this project folder, run:

   ```powershell
   gradle clean jpackageApp
   ```

4. The installer should be created under:

   ```text
   build/installer/Wrid-0.1.0.exe
   ```

The EXE installer bundles the Java runtime needed by the application. It is a Windows build and must be produced on Windows.

## Project files

A `.wrid` file is a JSON-based project file. Keep it in a backed-up folder. The app writes changes locally; it does not upload manuscript content to a server.

## Keyboard shortcut

- `Ctrl+S`: Save current project
