# SecureScan – Web Vulnerability Scanner

SecureScan is a web vulnerability scanner for finding common security issues in web applications and APIs.
It is designed to support developers, security engineers, and testers who want a practical tool for automated and manual assessment.

## What It Does

SecureScan helps you:

- scan web applications for security weaknesses
- inspect HTTP traffic and application behavior
- automate repeatable security checks during development and testing
- support manual investigation of suspicious or risky behavior

## Project Layout

This repository contains the application source, build logic, tests, and supporting scripts.
The main application code lives under the `zap/` module, with shared build configuration in the root Gradle files and `buildSrc/`.

## Requirements

- Java 17 or newer
- Gradle Wrapper included in the repository
- A supported desktop environment for running the scanner UI

## Build

Use the Gradle wrapper from the project root:

```bash
./gradlew build
```

On Windows, use:

```powershell
gradlew.bat build
```

## Run

To start the application from source:

```bash
./gradlew :zap:run
```

On Windows:

```powershell
gradlew.bat :zap:run
```

## Tests

Run the main test suite with:

```bash
./gradlew test
```

or, for the application module only:

```bash
./gradlew :zap:test
```

## Packaging

The build includes tasks for creating distributable archives and installers.
See [BUILDING.md](BUILDING.md) for the available distribution tasks and platform-specific packaging options.

## Documentation

- [BUILDING.md](BUILDING.md) - build and packaging instructions
- [CONTRIBUTING.md](CONTRIBUTING.md) - how to contribute
- [docs/](docs/) - project documentation

## License

SecureScan is distributed under the Apache License, Version 2.0.













