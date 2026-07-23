# GUIDE Development Checklist

This checklist tracks the product work and the Android concepts learned while building it.

## Milestone 1: Speech to tactile Morse

- [ ] Define the communication states: idle, listening, transcript ready, shortening, ready to play, playing, error.
- [x] Add and explain the microphone permission in the manifest.
- [x] Request microphone permission at runtime and handle denial.
- [x] Check whether on-device speech recognition is available.
- [ ] Build the listening screen from the approved design.
- [x] Start and stop speech recognition safely.
- [x] Display live transcript updates.
- [ ] Handle no speech, network/offline-engine, permission, and recognition errors.
- [x] Keep the original transcript available for review.
- [ ] Define Exact, Short, and Minimal message modes.
- [x] Build reliable offline shortening rules for common conversation filler.
- [ ] Preserve names, numbers, times, negation, warnings, and questions.
- [ ] Require review when the transcript or shortening confidence is low.
- [x] Build the standard Morse alphabet mapping.
- [ ] Normalise unsupported punctuation and explain every conversion.
- [x] Convert a confirmed message to dots, dashes, and timing gaps.
- [x] Play Morse using Android haptic feedback.
- [ ] Add pause, stop, replay, speed, and repeat controls.
- [ ] Add distinct haptics for start, end, error, and emergency states.
- [ ] Test the full speech-to-vibration flow on a physical device.

## Milestone 2: Morse learning

- [ ] Create an accessible lesson list and progress indicator.
- [ ] Teach dots, dashes, character timing, and word timing.
- [ ] Create a custom Morse pattern view with Canvas.
- [ ] Add practice feedback and a lesson-completion flow.
- [ ] Save lesson progress locally.

## Milestone 3: Offline data and preferences

- [ ] Learn SharedPreferences and compare it with DataStore.
- [ ] Persist theme, vibration speed, playback repeat count, and preferred language.
- [ ] Learn internal storage by exporting a local progress report.
- [ ] Learn scoped external storage with a user-selected export location.
- [ ] Add Room for durable lesson and conversation history if it improves the product.

## Milestone 4: Navigation and Android components

- [ ] Complete Scaffold top bar, bottom bar, snackbar host, and SOS action.
- [ ] Learn Navigation Compose and connect Home, Listen, Learn, Settings, and SOS.
- [ ] Add tabs/swipe navigation where it genuinely helps learning content.
- [ ] Compare modern Compose navigation with fragments.
- [ ] Build one focused fragment exercise: safe data transfer between two fragments.
- [ ] Use a DatePickerDialog and TimePickerDialog to schedule a practice reminder.
- [ ] Add a branded SplashScreen using the modern Android SplashScreen API.
- [ ] Add accessible custom toast/snackbar feedback.

## Milestone 5: Reminders and emergency assistance

- [ ] Learn explicit and implicit intents.
- [ ] Create emergency call and SMS intents without pretending delivery succeeded.
- [ ] Learn PendingIntent through a notification action.
- [ ] Learn AlarmManager and JobScheduler through a scheduled Morse-practice reminder.
- [ ] Create notification channels and notification permission handling.
- [ ] Add emergency-contact setup and clear failure states.

## Milestone 6: Architecture and quality

- [ ] Move screen state from composables into ViewModels.
- [ ] Learn StateFlow, coroutines, lifecycle collection, and state hoisting.
- [ ] Add a repository layer and clean error models.
- [ ] Add dependency injection.
- [ ] Write unit tests for shortening and Morse conversion.
- [ ] Write ViewModel tests for communication states.
- [ ] Add Compose UI tests for critical controls.
- [ ] Test TalkBack labels, large text, contrast, and touch targets.
- [ ] Create screenshots, architecture documentation, and a CV-quality README.
