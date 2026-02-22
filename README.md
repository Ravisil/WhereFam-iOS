<p align="center">
  <img src="images/Logo.png" alt="Image 1" width="400" />
  <img src="images/Mobile.png" alt="Image 2" width="200" />
</p>

# WhereFam (Android)

This is the Android version of the WhereFam application, enabling real-time location sharing without relying on the cloud, utilizing a peer-to-peer (P2P) connection using the Holepunch stack.

## About

The goal of the project is to enable real-time location sharing without relying on the cloud, utilizing a peer-to-peer (P2P) connection instead!! This was possible due to hard work of [Holepunch](https://holepunch.to/) Team.

## Roadmap

- [ ] Group Based location sharing
- [ ] Places alerts
- [ ] Location History
- [ ] Local Roadside Assitance
- [ ] SOS alerts / Emergency services

## Chat

- [ ] Download [Keet](https://keet.io)
- [ ] Copy the invite below and join the room

```plaintext
pear://keet/yfou1k336h5ieixwah4qjxsbx1x889fnefmfkr3o6e5amwfqqjy343qk8ze35f8mbtu4podrmpqm3tqfnc1a3xphpe5btjsinxurjsq17omodj3jne9ho3xmh5g6gqkhtu1gq5uhk1mt9x88a9q1jgfhbumanye
```

## Building

To build the project:

1.  Install dependencies:

    ```console
    npm install
    ```

2.  Build using Gradle:

    ```console
    ./gradlew build
    ```

    Or open the project in Android Studio.

### Prerequisites

- Android SDK
- Android NDK (version specified in `app/build.gradle`, e.g., 27.2.12479018)
- Bare Kit (already placed in `app/libs/bare-kit`)

### Addons

Native addons will be linked into `app/src/main/addons` as part of the build process.

## Migration Note

This repository has been ported from iOS to Android. The core JavaScript logic (Hypercore stack) is preserved in `app/src/main/js`. However, the native Android implementation (UI, Location Services, IPC bridge) requires further development to match the iOS functionality.

- **UI**: Currently uses a basic activity. Native UI needs to be implemented.
- **Location**: Location services need to be hooked up to `location-manager.js` via IPC.
- **IPC**: The IPC mechanism needs to be bridged between Kotlin and `ipc.js`.
