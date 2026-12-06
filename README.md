#

# Wrid. Novel Writing Studio

Wrid is a desktop writing application designed to help novelists organise, write, plan, and export their manuscripts in one place.

It provides a focused writing environment with rich-text editing, chapter management, story planning, writing goals, and manuscript export tools.

**Current version:** 1.0.0
**Platform:** Windows 10/11
**Language:** Java 25
**Framework:** JavaFX 25
**Build system:** Gradle 9.9.3

## Features

### Manuscript Management

- Create and open `.wrid` book projects.
- Manage book metadata and chapters.
- Add, rename, reorder, and delete chapters.
- Automatic project saving.
- Per-chapter notes.

### Writing Editor

- Rich-text editing.
- Font selection and formatting.
- Text alignment and lists.
- Find and replace.
- Word and character counts.
- Estimated reading time.
- Undo and redo.

### Writing Productivity

- Daily writing goals and progress tracking.
- Focus mode.
- Light and dark themes.
- Optional writing checks.

### Story Planning

- Story outline.
- Character planning.
- Scene planning.
- Research notes.
- Chapter planning tools.

### Manuscript Export

- PDF
- Microsoft Word (DOCX)
- EPUB
- Plain text (TXT)

### Additional Tools

- Page layout configuration.
- Title, copyright, and contents pages.
- Comments and annotations.
- Revision snapshots.

## Download and Installation

Windows users can download the latest installer from the GitHub Releases page:

[Wrid Releases](https://github.com/rammidallz1439/Wrid/releases)

Download the Windows `.exe` installer and follow the installation instructions.

## Development Setup

### Requirements

- JDK 25
- Git
- Windows 10/11
- Eclipse IDE with Gradle Buildship (optional)

### Clone the Repository

```bash
git clone https://github.com/rammidallz1439/Wrid.git
cd Wrid
```

### Run the Application

On Windows PowerShell:

```powershell
.\gradlew.bat run
```

### Build and Test

```powershell
.\gradlew.bat clean build
```

### Create a Windows Installer

A Windows JDK 25 installation and compatible WiX Toolset are required.

```powershell
.\gradlew.bat jpackageApp
```

The installer is generated in:

```text
build/installer/
```

## Project Structure

Wrid/
|-- gradle/
|-- packaging/
|-- scripts/
|-- src/
| |-- main/
| `-- test/
|-- build.gradle.kts
|-- settings.gradle.kts
|-- gradlew
`-- gradlew.bat

## Roadmap

Wrid is actively being developed.

Planned improvements include:

- Real-time spelling and grammar assistance.
- Advanced writing analysis.
- Improved manuscript review tools.
- Further enhancements to the writing experience.

See [CHANGELOG.md](CHANGELOG.md) for development history.

## Contributing

Contributions, bug reports, and suggestions are welcome.

Please read [CONTRIBUTING.md](CONTRIBUTING.md) before submitting changes.

## Licence

Wrid's own source code is licensed under the Apache License, Version 2.0. This does not change the licences of third-party components distributed with the application.

See [LICENSE](LICENSE) for Wrid's licence, [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) for third-party attributions, and [LGPL-2.1-DISTRIBUTION.md](LGPL-2.1-DISTRIBUTION.md) for information about the LGPL-covered JavaFX WebKit components and their distribution.
