# GUIDE

GUIDE is an accessibility-focused Android app for blind, Deaf, and DeafBlind
users. It turns a short spoken or typed message into a reviewable Morse-code
message and plays it through the phone's haptic motor.

## V1 contract

- One user-started capture at a time; no continuous recording by default.
- The full transcript stays visible and is always the source of truth.
- The default offline shortener removes only conversational padding such as a
  leading greeting or filler words. It does not silently remove names, numbers,
  negation, warnings, or intent.
- A changed suggestion must be confirmed before Morse playback.
- The suggested short message can be edited; Morse is regenerated from the
  edited text and confirmation is required again.
- A low-confidence speech result must also be reviewed before Morse playback,
  even when the short form did not change. Typed messages do not carry speech
  confidence and remain immediately playable.
- Settings offers `EXACT` and `SAFE SHORT`; the experimental semantic `MINIMAL` mode is intentionally not part of V1.
- Playback uses the saved dot speed and is rejected when it exceeds the safety
  duration or message-size limit.
- Typed input is available when Android's speech service is unavailable.
- SOS opens the phone's dialer or SMS composer only after an explicit
  confirmation; GUIDE never claims that a call or message was delivered.

## Interaction model

On the Listen screen, double-tap anywhere to start or stop one capture. If a
short suggestion needs review, double-tap confirms it. Triple-tap plays Morse,
pauses it, or resumes it from the current bounded chunk. TalkBack users can use the equivalent custom accessibility actions,
including an SOS action that remains available on the visually blank listening
surface, plus Clear Transcript and Save Edited Short Message actions. Typed
input has a keyboard Done action.

## Architecture

- `CommunicationViewModel` exposes immutable `StateFlow` state.
- `CommunicationStateReducer` makes communication transitions pure and testable.
- The ViewModel applies the selected compression policy; Compose only sends user events and renders state.
- `MessageShortener`, `MorseCodeConverter`, and `MorsePlaybackPlanner` are
  offline domain logic with JVM tests.
- SharedPreferences currently stores emergency contact, learning progress,
  haptic speed, the Exact/Safe Short preference, and the pure black/white
  theme choice. These device-local preferences are excluded from Android
  backup. A future milestone compares this with DataStore.
- The Learn route teaches the complete English A–Z Morse alphabet, beginning
  with E/T/A/N/I/M and including haptic practice plus quizzes.
- `PRODUCT_AUDIT.md` records product, privacy, accessibility, and safety risks.

## Build

Open the project in Android Studio, install Android SDK 37.1, and run the
`app` configuration on a physical device with a vibrator. Speech recognition
availability and offline language packs vary by device; the typed fallback is
there for that reason.

From PowerShell, the normal verification command is:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

The current checklist and learning roadmap are in
`docs/guide-checklist.md`.

The event/state architecture is described in `docs/architecture.md`.

