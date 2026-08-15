# GUIDE architecture

## Communication flow

```mermaid
flowchart LR
    A[Speech or typed text] --> B[ListeningScreen event]
    B --> C[CommunicationViewModel]
    C --> D[MessageShortener + selected CompressionMode]
    D --> E[CommunicationStateReducer]
    E --> F{Changed short form or low speech confidence?}
    F -- yes --> G[AwaitingConfirmation]
    F -- no --> H[ReadyToPlay]
    G --> I[User reviews or edits]
    I -- confirm --> H
    I -- edit --> E
    H --> J[MorseCodeConverter]
    J --> K[MorsePlaybackPlanner]
    K --> L{<= 60 seconds, <= 240 chars, bounded chunks?}
    L -- no --> M[Error + error cue]
    L -- yes --> N[MorseHapticPlayer]
```

## State model

`CommunicationStateReducer` is pure Kotlin. It is deliberately the only place
that decides whether playback may begin:

`Idle -> Listening -> AwaitingConfirmation -> ReadyToPlay -> Playing <-> Paused`

Recognition failures and invalid input enter `Error`. Leaving the screen stops
active hardware work while preserving a reviewed message. Clearing the
transcript returns to a fresh `Idle` state.

An edited short message is sent back through the reducer, which regenerates
its Morse representation and returns to `AwaitingConfirmation`. This prevents
an old waveform from being played after the text has changed.

The speech adapter invalidates its session before stopping or destroying the
platform recognizer. Final-result and error callbacks also close that capture
immediately, so a late Android callback cannot replace a newer message.

## Why the UI does not shorten text

Compose sends events and renders immutable `StateFlow` state. The ViewModel
owns compression and Morse conversion so the policy can be tested without an
Android device. This is state hoisting plus unidirectional data flow:

`event -> ViewModel -> new state -> UI`

Morse timing has one shared policy: persisted settings, the converter, planner,
and haptic player all clamp the dot unit to 40–500 ms. Playback is still bounded
to 60 seconds and 240 characters before the vibrator is called. A playable
message is split into chunks of at most 24 content characters plus one trailing
word separator when needed; pausing cancels the current waveform and resuming
restarts that chunk from its beginning, never from an unknown position inside a
waveform.

## Accessibility contract

- Double/triple taps are optional shortcuts, not the only controls.
- TalkBack custom actions expose listening, confirmation, Morse play/pause/resume,
  Morse stop, SOS, typed input, and transcript clearing.
- Decorative Morse glyphs on the dashboard are hidden from accessibility output.
- The listening surface remains visually blank while retaining semantic actions.

## Deliberate V1 limits

GUIDE does not claim to summarize arbitrary conversation, deliver an SOS, or
support every Morse alphabet. Semantic `MINIMAL` compression, language packs,
and physical-device validation remain explicit follow-up work.

