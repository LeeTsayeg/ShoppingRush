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
- `ScoreMapFragment` shows an interactive OpenStreetMap map with a marker for the
  selected score. The fragments communicate via the AndroidX Fragment Result API.

Android requests optional foreground location permission when the first game starts.
Scores remain available even when permission is denied or no recent location fix is
available; those records cannot display a map location. Only the selected score
coordinates are sent to OpenStreetMap when the map is opened. Scores are not uploaded
to a server, and the app disables automatic backup. The map requires internet access
but does not require an API key.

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
4. Enable network access so the OpenStreetMap embed can load.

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
- Allow location, wait for a GPS fix, finish a game, open High Scores and tap the row to show the marker.
- Deny location or disable networking; verify scores still save and the map reports missing location or a network error.
- Finish more than ten games, restart the app and verify that only the ten highest scores remain.

## Verification performed

The ten new pure-Kotlin JUnit tests passed. The application Kotlin source was also
compiled separately against Android API 37 and AndroidX library classes (with a
generated temporary resource-ID stub); the XML resources compiled with AAPT2.
A complete Gradle APK build and a real-device gameplay run still need verification
in Android Studio.
