# Modern File Manager

An Android file-manager starting point using Kotlin, AndroidX, Material, coroutines and Flow. The app opens at its private `filesDir` and lists files and folders with a `RecyclerView`; directory I/O runs off the main thread. Use **Choose shared folder** to grant ongoing read access to a folder through the Storage Access Framework.

## Requirements

- Android Studio with Android SDK Platform 37 and a Java 17-compatible toolchain; for command-line builds, set `ANDROID_HOME` or let Android Studio create `local.properties`
- Gradle 9.6.0 (the wrapper distribution is configured in `gradle/wrapper/gradle-wrapper.properties`)

Open the repository in Android Studio and run the `app` configuration, or run `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug` from the repository root on Windows (`./gradlew` on macOS/Linux).

## Structure

- `domain/model`, `domain/repository`, `domain/usecase`: storage-independent file models and app operations
- `data/filesystem`: guarded app-private filesystem access
- `data/saf`: SAF tree-permission handling and document-provider directory listing
- `data/repository`: maps filesystem results into domain models
- `ui`: Activity, ViewModel/StateFlow and RecyclerView adapter

The initial browser deliberately opens app-private internal storage, not the shared `/storage/emulated/0` volume. App-private files need no storage permission and remain compatible with API 21 through current Android releases. API 21 added `ACTION_OPEN_DOCUMENT_TREE`; legacy shared-storage permissions were install-time on API 21-22 and became runtime permissions on API 23-28. Android 10 (API 29) introduced scoped storage, and Android 11 (API 30) further restricted broad filesystem access and disallowed SAF access to certain locations (including some storage roots). The shared-folder picker persists a narrow read grant rather than requesting broad storage access. The code does not use AOSP DocumentsUI source.
