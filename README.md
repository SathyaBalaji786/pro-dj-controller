# Pro DJ Controller (Android) — starter v0.1.0

A standalone Android DJ-mixer starter project.

## What works in v0.1.0
- Load one local audio file into Deck A and another into Deck B using Android's document picker.
- Play / pause / stop each deck.
- Independent deck gain.
- Equal-power crossfader and master output level.
- Best-effort 3-band EQ through Android's `Equalizer` audio effect. Availability and behavior depend on the phone's audio-effect implementation.
- Local/offline playback. No account or network connection is required.

## Important limitations
This is a working first-stage two-player mixer, not yet a complete club-grade DJ system.
- Bluetooth output can have noticeable latency. Use wired headphones or a compatible USB audio interface for cue monitoring.
- The Android `MediaPlayer` backend is a compatibility-first starter. It does not provide guaranteed low-latency beatmatching or sample-accurate synchronization.
- Separate headphone cue routing, jog-wheel scratching, pitch/time-stretch, BPM/key analysis, beat loops, hot cues, sampler, recording, MIDI mapping, and a native Oboe mixing engine are planned next stages and are not implemented in this version.
- USB/MIDI controller support depends on device class, Android USB host support, permissions, and controller compatibility; it is not enabled by this starter build.

## Build with Android Studio
1. Install Android Studio and its Android SDK Platform 36, Build Tools 36.0.0, and JDK 17.
2. Extract this ZIP.
3. Open the extracted `ProDJController` folder in Android Studio.
4. Allow Gradle Sync to finish.
5. Select Build > Build Bundle(s) / APK(s) > Build APK(s).
6. Install `app/build/outputs/apk/debug/app-debug.apk` on the Android phone.

## Build with GitHub Actions
1. Create a new GitHub repository named `pro-dj-controller`.
2. Upload the contents of this folder to the repository's `main` branch.
3. Open the repository's Actions tab and run `Build Android APK` (or push a commit).
4. Open the successful workflow run and download the `pro-dj-controller-debug` artifact.
5. Extract the artifact ZIP to get `app-debug.apk`.

## Project identity
- App label: Pro DJ Controller
- Application ID: `com.prodj.controller`
- Minimum Android version: Android 8.0 (API 26)
- Target SDK: 35
- Version: 0.1.0

## Roadmap
1. Native low-latency audio engine using Google's Oboe.
2. Separate cue/headphone output routing and audio-device selection.
3. Jog wheels, pitch fader, pitch bend, beat sync, BPM/key analysis.
4. Beat loops, hot cues, sampler pads, FX rack.
5. Android MIDI host and controller mapping.
6. Mix recording and export.
7. Landscape/portrait responsive UI and performance testing on the target phone.
