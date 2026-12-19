# 14. Music Player

## Follow this assignment

1. Start at [MusicScreen.kt](android/MusicScreen.kt), the Compose entry point.
2. Follow `MusicScreen` into [PlaybackService.kt](android/PlaybackService.kt), the Media3 service.
3. Read [A14Player.kt](core/A14Player.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** MusicScreen document picker → MediaController → PlaybackService → ExoPlayer / MediaSession → position and playback state → screen.

**Smoke coverage:** [the shared JVM smoke runner](../../scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 13-14.

**Implementation status:** Compose document picker and MediaController plus MediaSessionService; device verification and durable URI grants pending.

**Reference Kotlin:** [A14Player.kt](core/A14Player.kt)

**Compose demo:** [android/](android/). See the coverage report for missing production integrations.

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
