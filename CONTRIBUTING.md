# Contributing to Wrid

Thank you for your interest in contributing to Wrid!

Wrid is an open-source desktop writing application designed to help authors organise, write, plan and export their manuscripts.

Contributions of all sizes are welcome, including bug reports, feature suggestions, documentation improvements and code contributions.

## 1. Before Contributing

Before starting work, please:

- Read the project's [README](README.md).
- Check existing issues to see whether the problem or feature has already been reported.
- For major changes, open an issue first to discuss the proposed improvement.

## 2. Development Requirements

To work on Wrid, you will need:

- Java Development Kit (JDK) 25
- JavaFX 25
- Git
- An IDE such as Eclipse or IntelliJ IDEA

Wrid uses Gradle with Kotlin DSL for its build configuration.

## 3. Setting Up the Project

1. Fork the Wrid repository on GitHub.
2. Clone your fork:

   ```bash
   git clone https://github.com/YOUR-USERNAME/Wrid.git
   ```

3. Open the project in your preferred Java IDE.
4. Make sure JDK 25 is configured.
5. Build the project:

   **Windows:**

   ```powershell
   .\gradlew.bat clean build
   ```

   **Linux/macOS:**

   ```bash
   ./gradlew clean build
   ```

6. Run the application:

   **Windows:**

   ```powershell
   .\gradlew.bat run
   ```

   **Linux/macOS:**

   ```bash
   ./gradlew run
   ```

## 4. Making Changes

When contributing code:

- Keep the code readable and organised.
- Follow the existing project structure and coding style.
- Keep changes focused on the issue or feature being addressed.
- Avoid introducing unnecessary dependencies.
- Test your changes before submitting them.
- Update documentation when your changes affect existing features or instructions.

## 5. Submitting Changes

1. Create a separate branch for your work.

   Example:

   ```bash
   git checkout -b feature/your-feature-name
   ```

2. Make your changes.
3. Build and test the project.
4. Commit your changes with a clear message.

   Example:

   ```bash
   git commit -m "Add your feature description"
   ```

5. Push your branch to your fork:

   ```bash
   git push origin feature/your-feature-name
   ```

6. Open a Pull Request against the `main` branch of the original Wrid repository.

In your Pull Request, explain:

- What you changed.
- Why the change is needed.
- How you tested it.
- Any relevant screenshots, if the change affects the user interface.

## 6. Reporting Bugs

When reporting a bug, please include:

- A clear description of the problem.
- Steps to reproduce it.
- What you expected to happen.
- What actually happened.
- Your operating system and Java version.
- Screenshots or error messages, if available.

## 7. Suggesting Features

Feature suggestions are welcome.

Please explain:

- What the proposed feature does.
- Why it would be useful.
- How it could improve the writing experience.

## 8. Code of Conduct

Please be respectful and constructive when interacting with other contributors.

Treat everyone fairly, welcome different levels of experience, and keep discussions focused on improving Wrid.

## 9. Licence

By contributing to Wrid, you agree that your contributions will be distributed under the project's [Apache License 2.0](LICENSE).

---

Thank you for helping make Wrid better!

Wrid - A writing studio for novelists.
