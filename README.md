# Daymark

Daymark is a native Android app for marking days and setting reminders. It uses Kotlin, Jetpack Compose, and a unidirectional state model.

## Development

Open the repository in Android Studio, sync Gradle, and run the `app` configuration on an Android 7.0 (API 24) or newer device. To build a debug APK from the terminal, run `./gradlew :app:assembleDebug`.

The Compose screen and ViewModel live in `ui`, state transitions in `mvi`, local preferences in `data`, and reminder scheduling in `worker`. All four packages are under `app/src/main/java/uz/neopulsar/daymark`.
