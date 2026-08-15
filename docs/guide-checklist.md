# GUIDE Development Checklist

Product risks and the V1 safety contract are documented in `PRODUCT_AUDIT.md`.

This checklist tracks the product work and the Android concepts learned while building it.

## Milestone 1: Speech to tactile Morse

- [x] Define the communication states: idle, listening, transcript ready, shortening, ready to play, playing, error.
- [x] Require confirmation before playing a changed short-message suggestion.
- [x] Add and explain the microphone permission in the manifest.
- [x] Request microphone permission at runtime and handle denial.
- [x] Route a permanent microphone denial to GUIDE's app settings through gestures and TalkBack actions.
- [x] Check whether on-device speech recognition is available.
- [ ] Build the listening screen from the approved design.
- [x] Start and stop speech recognition safely.
- [x] Invalidate stale speech callbacks and close a capture after final/error.
- [x] Stop microphone capture and haptic playback when the activity enters the background.
- [x] Display live transcript updates.
- [x] Handle no speech, network/offline-engine, permission, and recognition errors.
- [x] Keep the original transcript available for review.
- [x] Provide an accessibility action to clear the in-memory transcript.
- [x] Explain the in-memory, on-device speech privacy model in Settings.
- [x] Define Exact and Short message modes; keep Minimal out of V1 until it has semantic-safety tests.
- [x] Build conservative offline shortening for conversational filler.
- [x] Preserve names, numbers, times, negation, warnings, and questions in the default mode.
- [x] Require review when the speech transcript confidence is low.
- [x] Let the user edit the suggested short message before confirmation; regenerate Morse from the edited text.
- [x] Build the standard Morse alphabet mapping.
- [x] Detect unsupported punctuation and explain what will be omitted from Morse.
- [x] Convert a confirmed message to dots, dashes, and timing gaps.
- [x] Play Morse using Android haptic feedback.
- [x] Bound Morse duration and reject overlong playback before vibration starts.
- [x] Enforce one safe dot-timing range across preferences, conversion, planning, and playback.
- [x] Apply the persisted haptic speed setting to communication playback.
- [x] Add distinct haptic cues for start, end, error, emergency, pause, and resume states.
- [x] Add stop, replay, and speed controls through gestures and accessibility actions.
- [x] Add chunked playback with pause, resume, replay, and stop controls.
- [ ] Test the full speech-to-vibration flow on a physical device.

## Milestone 2: Morse learning

- [x] Create an accessible lesson list and progress indicator.
- [x] Teach dots, dashes, character timing, and word timing.
- [ ] Create a custom Morse pattern view with Canvas.
- [x] Add practice feedback and a lesson-completion flow.
- [x] Save lesson progress locally.
- [x] Exclude private SharedPreferences from Android backup.

## Milestone 3: Offline data and preferences

- [x] Use SharedPreferences for emergency contact setup; compare it with DataStore next.
- [x] Persist vibration speed and message mode.
- [x] Persist the pure black/white theme choice; playback repeat count and preferred language remain future settings.
- [ ] Learn internal storage by exporting a local progress report.
- [ ] Learn scoped external storage with a user-selected export location.
- [ ] Add Room for durable lesson and conversation history if it improves the product.

## Milestone 4: Navigation and Android components

- [x] Complete Scaffold top bar, bottom bar, snackbar host, and SOS action.
- [x] Learn Navigation Compose and connect Home, Listen, Learn, Settings, and SOS.
- [ ] Add tabs/swipe navigation where it genuinely helps learning content.
- [ ] Compare modern Compose navigation with fragments.
- [ ] Build one focused fragment exercise: safe data transfer between two fragments.
- [ ] Use a DatePickerDialog and TimePickerDialog to schedule a practice reminder.
- [ ] Add a branded SplashScreen using the modern Android SplashScreen API.
- [x] Add accessible Snackbar feedback for non-Listen route changes.

## Milestone 5: Reminders and emergency assistance

- [x] Learn explicit and implicit intents through dialer and SMS actions.
- [x] Create emergency call and SMS intents without pretending delivery succeeded.
- [ ] Learn PendingIntent through a notification action.
- [ ] Learn AlarmManager and JobScheduler through a scheduled Morse-practice reminder.
- [ ] Create notification channels and notification permission handling.
- [x] Add emergency-contact setup and clear failure states.
- [x] Require confirmation before clearing the saved emergency contact.

## Milestone 6: Architecture and quality

- [x] Move communication screen state from composables into a ViewModel.
- [x] Learn StateFlow, coroutines, lifecycle collection, and state hoisting.
- [ ] Add a repository layer and clean error models.
- [ ] Add dependency injection.
- [x] Write unit tests for shortening and Morse conversion.
- [x] Unit-test emergency contact validation independently of Android intents.
- [x] Write ViewModel tests for communication states.
- [x] Add a Compose UI test for critical Listen accessibility actions.
- [ ] Test TalkBack labels, large text, contrast, and touch targets.
- [x] Create architecture documentation and a CV-quality README.
- [ ] Capture verified physical-device screenshots.

