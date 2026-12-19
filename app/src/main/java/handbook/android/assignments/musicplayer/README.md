# Music Player

## What this assignment is

A local audio player whose player and media session belong to a service rather than to a single composable.

## What we solved

MusicScreen connects through MediaController to PlaybackService. The service owns ExoPlayer and MediaSession; the screen releases its controller when disposed. The core contains a separate reference player-state model; this Android screen currently reads controller state directly.

## Start here and follow the flow

Start at [MusicScreen.kt](ui/MusicScreen.kt). Follow the MediaController connection into [PlaybackService.kt](playback/PlaybackService.kt).

**Runtime flow:** MusicScreen document picker → MediaController → PlaybackService → ExoPlayer / MediaSession → position and playback state → screen.

| File | Responsibility |
| --- | --- |
| [PlayerState.kt](domain/PlayerState.kt) | Feature models, contracts and business rules |
| [PlaybackService.kt](playback/PlaybackService.kt) | Feature playback service |
| [MusicScreen.kt](ui/MusicScreen.kt) | Compose screen and UI callbacks |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Select local audio documents, play/pause, seek, and move between tracks. This flow needs emulator/device testing with actual audio files; URI permissions are not persisted across process death.

## Testing and current limits

The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 13-14.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [PlayerState.kt](domain/PlayerState.kt)

**Compose demo:** [MusicScreen.kt](ui/MusicScreen.kt). See the coverage report for remaining integrations.

## Problem statement and acceptance criteria

Songs, play/pause/next/previous/seek, progress, background playback, media notification, audio focus and headset disconnect.

## Architecture and data flow

ExoPlayer owned by MediaSessionService -> MediaSession -> MediaController in repository -> ViewModel -> Compose. Core playerState projects controller values.

## Implementation explanation

PlaybackService creates ExoPlayer and MediaSession once, enables audio focus and becoming-noisy handling, returns session to controller, releases resources on destroy. Core clamps position and maps unknown duration to null. UI should connect asynchronously, observe Player.Listener and poll position while playing; release controller when owner ends.

## Edge cases and testing plan

Unknown duration, seeking past end, rapid next/pause, incoming call/audio focus loss, headset removal, screen rotation and notification interaction. Use a fake player/controller for state transitions; actual audio requires device/instrumentation.

## SDE-2 extensions and remaining work

Playlist IDs and media metadata; MediaController.Builder(...).buildAsync() with safe cancellation and releaseFuture; notification/media controls via session; persist media item and resume position; service lifecycle restrictions. Missing: actual song picker/playlist, controller/UI, playback restoration and device validation.

## Interview questions and answers

### 1. Why service owns player?

Playback lifetime may exceed UI lifetime; service is independent of individual Activities and can provide background media controls.

### 2. What is MediaSession?

It exposes player state and commands to controllers, including system media controls, and coordinates metadata and playback interactions.

### 3. Why use MediaController in UI?

It communicates with service-owned session without creating a second independent player.

### 4. What is audio focus?

OS coordination of competing audio apps; player should pause, duck or resume according to focus and user intent.

### 5. What is becoming-noisy handling?

Pause or adapt when output route changes unexpectedly, e.g. headphones disconnect, to avoid sudden speaker playback.

### 6. How keep progress accurate?

Observe player events and sample controller.currentPosition while needed, rather than incrementing arbitrary counters.

### 7. How handle unknown duration?

Expose nullable duration; avoid division by zero and disable inappropriate seeking until known.

### 8. What should happen when UI rotates?

Controller may reconnect; service playback remains uninterrupted, and UI reads current session state.

### 9. Which resources must be released?

Player, MediaSession, controller/future, listeners and progress jobs by their respective owners.

### 10. Does a foreground service allow any background start?

No. OS restrictions still apply; user-initiated playback and correctly declared media service type are important.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
