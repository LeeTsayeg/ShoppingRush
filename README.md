# Shopping Rush — Homework 2

A Black Friday themed obstacle game for Android, written in Kotlin with XML layouts.
This is an extension of the original Homework 1 game; the character, bags, carts, boxes,
hearts and pink/black visual style are preserved.

## Gameplay

The shopper moves along a five-lane, ten-row shopping aisle. Avoid bags, boxes and
shopping carts; each collision costs one of three lives and triggers a crash sound,
vibration and feedback. Collect gold coins without losing a life.

From the main menu, choose:
- **Buttons · Slow** — left/right buttons, 650 ms per road step.
- **Buttons · Fast** — left/right buttons, 300 ms per road step.
- **Tilt · Sensor** — tilt the phone left/right using its accelerometer. Hold the tilt to
  change lanes continuously. The bonus changes speed when pitch moves forward/back
  relative to the initial phone position. The normal interval is 500 ms. If no
  accelerometer exists, the game falls back to slow buttons.

The distance counter increases by 10 in-game meters per road step. Each coin adds
50 score points; **score = distance + 50 × coins**. After all lives are lost, the score
is recorded and the player can replay or return to the menu.

## High scores

The Top 10 screen is made from two separate fragments:
- `ScoreListFragment` contains the ten highest scores, sorted by points, then by distance,
  then by time (earlier wins a tie). Scores persist in private SharedPreferences.
- `ScoreMapFragment` uses Google's `SupportMapFragment` and adds markers for all
  saved scores with valid coordinates. Selecting a score animates the camera to its
  marker. The fragments communicate via the AndroidX Fragment Result API.

Android requests optional foreground location permission when the first game starts.
At game over, Google's `FusedLocationProviderClient.getCurrentLocation()` requests a
fresh location once, with a 15-second request timeout. The score is saved inside the
result callback and a missing location does not prevent saving. Selecting a record
without coordinates leaves the map where it was. Scores are stored locally; map
display uses Google Maps services and needs internet access. The app disables
automatic backup.

## Google Maps setup

This implementation follows the [course's Maps and Location self-learning guide](https://tomco2210.github.io/27A-10208-MapSelfLearning/).
Dependencies: Maps SDK 20.1.0, Play Services Location 21.4.0, Secrets Gradle Plugin 2.0.1.

1. Open [Google Cloud Console](https://console.cloud.google.com/) and create or select a project with billing enabled.
2. In APIs & Services, enable **Maps SDK for Android**. Then create an API key in Credentials.
3. Restrict the key to Android apps: package `com.example.shoppingrush` and the debug signing certificate SHA-1 from `./gradlew :app:signingReport`. Restrict the key to Maps SDK for Android.
4. In the project root (next to `settings.gradle.kts`), create `secrets.properties` containing:

   ```properties
   MAPS_API_KEY=YOUR_API_KEY
   ```

   Replace only `YOUR_API_KEY` with your actual key. This file is ignored by Git.
   The checked-in `local.defaults.properties` contains a safe placeholder, not a real key.
   A restricted key needs the SHA-1 of the machine/signing key used to build the submitted app as well.
5. Sync Gradle in Android Studio. Use an emulator with Google Play services or a compatible physical device.

No API key is needed to obtain the device location with the Fused Location Provider.
Without a Maps key the high-score table still opens and explains how to configure the map.
See Google's [API key instructions](https://developers.google.com/maps/documentation/android-sdk/get-api-key)
and [Secrets Gradle Plugin setup](https://developers.google.com/maps/documentation/android-sdk/secrets-gradle-plugin).

## Implementation

- `GameManager`: board state, movement, collisions, coins and distance.
- `MainActivity`: XML-based UI grid, Handler game loop, sensor lifecycle, game-over dialog.
- `MenuActivity`: three modes, records and location permission.
- `TiltController`: filtered movement, lane-change cooldown and relative pitch speed.
- `SignalManager`: original short crash sound via SoundPool, vibration and toast.
- `ScoreStore`, `HighScore`, `ScoreLocationTracker`: local ranking, storage and foreground location.
- `HighScoresActivity`, `ScoreListFragment`, `ScoreMapFragment`: ranking and map.

No Canvas-based x/y game rendering: the board is made of weighted LinearLayouts and ImageViews.

## Running

1. Open this project's root folder in Android Studio (use the original project's SDK and Gradle/JDK versions).
2. Sync Gradle and run on a portrait Android emulator or phone (minSdk 24).
3. For sensor and GPS tests, use a phone or an emulator's extended controls for virtual sensors and location.
4. Enable network access and complete the Google Maps setup above.

Unit tests cover lane boundaries, road shifts, safe spawning, collisions, coins, reset,
score ordering, coordinate validation and sensor interpretation. To run in Android Studio
or a configured Android SDK environment:

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

## Manual test checklist

- Open the menu and launch all three modes.
- Move to both edges; verify five lanes and no out-of-range movement.
- Confirm fast mode scrolls faster than slow; in sensor mode hide buttons, test both tilt directions and pitch speed.
- Collect a coin and confirm that points rise without a lost heart.
- Hit three obstacles; check crash sound, vibration (if available), final score and replay.
- Allow location, set a virtual GPS location, finish a game, open High Scores and tap the row to move the camera. Repeat with a different location and verify both markers are present.
- Deny location or disable location services; verify scores still save and selecting a score without coordinates does not move the map. Test also with no Maps key, no internet, and an emulator without Play services.
- Finish more than ten games, restart the app and verify that only the ten highest scores remain.

## Verification performed

The original Homework 2 version passed ten pure-Kotlin tests. For this Google Maps
update, the patch and resource references were checked locally, but the full Gradle
build could not be run because the build environment could not download Gradle and
does not have an Android SDK configured. Sync, build and run the manual tests above
in Android Studio before submission.
