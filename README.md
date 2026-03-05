## CoPlay

CoPlay is an Android application (module: `app`) that integrates Firebase and includes helper scripts for test data generation. This repository contains the Android Gradle project and supporting artifacts used for local development, testing, and CI.

## Quick facts
- Project type: Android (Gradle/Kotlin DSL)
- Module: `app`
- Build tool: Gradle (wrapper included)
- Platform: Android (use Android Studio or command-line Gradle)

## Prerequisites
- JDK 11 or newer
- Android SDK (platforms & build-tools matching project `compileSdk`/`targetSdk`)
- Android Studio (recommended) or command-line tools
- Node.js (for helper scripts like `create_test_users.js`)
- adb (Android platform-tools)

If your environment is Windows and you use the included wrapper, commands below use `cmd.exe`-style invocation.

## Useful files in the repo
- `app/` — Android application module
- `create_test_users.js` — helper script to create test users (requires Node.js)
- `firebase_import_template.json` — template you can import into Firebase
- `google-services.json` — Firebase config for the app (app module)
- Various docs: `MANUAL_TEST_GUIDE.md`, `IMPLEMENTATION_GUIDE.md`, `README_TESTING.md` etc.

## Build (Windows, cmd.exe)
Open a command prompt at the repository root and run the Gradle wrapper.

Build debug APK:

    .\gradlew.bat :app:assembleDebug

Install debug APK to a connected device or emulator:

    .\gradlew.bat :app:installDebug

Or install the built APK directly via adb (adjust path if output location differs):

    adb install -r app\build\outputs\apk\debug\app-debug.apk

Build release (prepare signing configs first):

    .\gradlew.bat :app:assembleRelease

## Run in Android Studio
1. Open the project folder in Android Studio.
2. Let Gradle sync and allow Studio to install any missing SDK components.
3. Run the app on an emulator or device via the Run menu or the green play button.

## Testing & helper scripts
- Unit & instrumentation tests (if present) can be run via Gradle:

    .\gradlew.bat test
    .\gradlew.bat connectedAndroidTest

- Create test users using the bundled Node script (ensure Node is installed):

    node create_test_users.js

- To import example data into Firebase, use the Firebase console or Firebase CLI. Example with Firebase CLI (requires `firebase-tools` installed and authenticated):

    firebase auth:import firebase_import_template.json --hash-algo=SCRYPT --project <your-project-id>

Replace `<your-project-id>` with your Firebase project id. Review `firebase_import_template.json` before importing.

## Linting & static checks
If the project includes lint or static checks, run them with Gradle.

    .\gradlew.bat lint
    .\gradlew.bat ktlintCheck  (if ktlint is configured)

## CI / Automation notes
- The project uses Gradle and includes the Gradle wrapper at the repo root. CI systems should call the wrapper (e.g., `./gradlew`) and set up required Android SDK packages.

## Troubleshooting
- Gradle sync fails: ensure `local.properties` points to a valid `sdk.dir`.
- Missing SDK/build-tools: open SDK Manager in Android Studio and install the required components.
- Firebase issues: confirm `google-services.json` matches the app package name and Firebase project.

## Contributing
- Read existing docs (`IMPLEMENTATION_GUIDE.md`, `MANUAL_TEST_GUIDE.md`) before contributing.
- Open an issue for feature requests or bugs.
- Fork, create a topic branch, make changes, add tests where appropriate, and submit a pull request.

## License
This repository does not include an explicit license file. Add a `LICENSE` file to declare licensing for the project.

## Contact
For questions about the code or setup, reference the repository issues or contact the maintainer(s) listed in the project settings.

---

Requirements coverage:
- Create `README.md`: Done
