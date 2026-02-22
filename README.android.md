# WhereFam Android

This is the Android version of WhereFam, enabling real-time location sharing using P2P connection.

## Prerequisites

- Android Studio
- Node.js & npm

## Setup

1.  **Install dependencies**:
    ```bash
    npm install
    ```

2.  **Download BareKit for Android**:
    You need the `bare-kit` library for Android.
    Download the latest release from [holepunchto/bare-kit](https://github.com/holepunchto/bare-kit/releases) (look for Android artifacts, e.g., `.aar` or zip containing it).
    Extract/Place the `bare-kit.aar` (or similar) into `android/app/libs/`.

3.  **Build the JS Bundle**:
    ```bash
    npm run android
    ```
    This command generates `app.bundle` in `android/app/src/main/assets/`.

4.  **Open in Android Studio**:
    - Open Android Studio.
    - Select "Open an existing Android Studio project".
    - Navigate to the `android/` directory of this repo.
    - Sync Gradle project.

5.  **Run the App**:
    - Connect an Android device or start an emulator.
    - Click "Run".

## Note

The project assumes `bare-kit` is available in `android/app/libs` as an `.aar` or `.jar` file. If the library structure differs, you may need to update `android/app/build.gradle` dependencies.
