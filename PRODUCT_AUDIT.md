# GUIDE product audit

GUIDE serves blind, Deaf, and DeafBlind users, so an incorrect message is a safety problem. The first version must be a bounded communication aid, not an automatic conversation interpreter.

## Problems that must be solved

- The three audiences need different input, output, onboarding, and assistive-technology modes. V1 defines visual, haptic, and haptic-plus-screen-reader modes.
- Continuous listening cannot know whose turn it is, may capture private speech, and creates an unbounded vibration queue. V1 captures one short, user-started phrase at a time.
- Aggressive shortening can remove negation, names, numbers, times, or question intent. The default mode now removes only conversational padding; the original remains authoritative and any changed suggestion requires confirmation before vibration.
- A conservative suggestion can still be wrong for a particular person or context. V1 therefore lets the user edit the short form, regenerates Morse from that exact edit, and requires a fresh confirmation before playback.
- Offline speech depends on Android version, downloaded language data, locale, and device support. The app must detect availability and provide typed input as an offline fallback.
- Speech recognition confidence can be low even when the transcript looks unchanged. Low-confidence speech must pause for review before haptic playback; typed input is explicitly separate.
- Morse may still be too long to feel. Add character/time limits, chunking, pause, stop, replay, speed, and duration estimates.
- Chunk pause must not pretend Android can resume an arbitrary waveform offset. V1 pauses between bounded chunks and restarts the current chunk on resume.
- Triple taps conflict with TalkBack and touch exploration. Keep gestures with semantic custom actions, onboarding, and an alternative accessible action.
- Haptic motors differ by phone. Add calibration, dot/dash preview, speed/intensity settings, capability checks, and start/end/error cues.
- The Learn screen must be haptic-first, not only visual cards; it needs timing explanations, screen-reader semantics, quizzes, and progress.
- SOS opening another app is not delivery. Add verified contacts, explicit confirmation/countdown, cancellation, acknowledgement, and honest failure states.
- Transcript privacy is undefined. Use in-memory processing by default, no network/logs, a clear action, and a privacy explanation.
- Backgrounding the app must not leave the microphone or vibrator active. V1 stops both on activity `ON_STOP` while preserving the reviewed in-memory message.
- Emergency contact, SOS text, learning progress, haptic speed, and message-mode preferences are excluded from Android backup because they are device-local user data.
- MainActivity owns too much state and logic. Move communication state into ViewModel/StateFlow and keep composables as renderers.
- Decorative navigation is misleading. Every visible destination must work or be removed.
- English and Latin Morse are hard-coded. Define supported locales and alphabets before translation.
- Unit tests do not prove TalkBack, permissions, haptics, lifecycle, speech service behavior, or physical-device differences. Add fakes, Compose accessibility tests, and device tests.

## Safer V1 contract

1. One user-started short capture; no continuous recording by default.
2. Original transcript always preserved and shown first.
3. If safe shortening cannot be produced, the short form equals the original; no silent semantic rewrite is allowed.
4. A changed short form must be confirmed before Morse playback.
5. Playback is bounded, stoppable, replayable, and calibrated.
6. Typed text works offline when speech is unavailable.
7. Emergency actions require confirmation and report what actually happened.
   Clearing the saved emergency contact also requires confirmation.
8. Important actions have a TalkBack/custom-action equivalent.
9. Users can choose Exact or Safe Short output; Minimal semantic compression is intentionally deferred until it has stronger tests.
10. A user can clear the in-memory transcript without starting another capture.

