# Contributing

Thanks for your interest in SpendWise. This project is a portfolio-quality Android sample, so contributions should keep the codebase clean, readable, and easy to explain.

## Getting Started

1. Fork the repository.
2. Create a branch from the repository's default branch.
3. Open the project in Android Studio and let Gradle sync.
4. Run the app on an emulator or device.
5. Make a focused change with tests where practical.

## Development Commands

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest
./gradlew :app:lintDebug
```

## Code Style

- Follow the existing package structure and Compose patterns.
- Keep composables mostly stateless.
- Expose immutable `StateFlow` from ViewModels.
- Put business rules in use cases or repositories, not composables.
- Use DTOs for fake remote models, Room entities for persistence, domain models for business logic, and UI models where they make screens clearer.
- Prefer small, focused tests over broad tests that are hard to debug.

## Pull Requests

Before opening a pull request:

- Rebase or merge the latest default branch.
- Run unit tests and any relevant instrumentation tests.
- Update docs when behavior, architecture, or commands change.
- Keep the PR focused on one feature, fix, or cleanup.

## Issues

Use the bug report or feature request templates. Include clear reproduction steps for bugs and describe expected behavior.
