# 19. Notification System

## Follow this assignment

1. Start at [RemindersScreen.kt](android/RemindersScreen.kt), the Compose entry point.
2. Follow callbacks and state in [RemindersViewModel.kt](android/RemindersViewModel.kt).
3. Read [A19Reminders.kt](core/A19Reminders.kt) for this assignment's Kotlin models and core behavior.
4. Continue below for the original problem, edge cases, revision notes, and interview Q&A.

**Runtime flow:** RemindersScreen save/edit/delete → RemindersViewModel → ReminderRepository → in-memory store and scheduler → rows/fired flows → screen.

**Smoke coverage:** [the shared JVM smoke runner](../../scripts/Smoke.kt) exercises this assignment alongside the other 19.

**Syllabus:** Google Keep Document.pdf, pp. 17-18.

**Implementation status:** Compose in-app reminder scheduler; OS alarms/notifications, persistence and reboot recovery pending.

**Reference Kotlin:** [A19Reminders.kt](core/A19Reminders.kt)

**Compose demo:** [android/](android/). See the coverage report for missing production integrations.

## Problem statement and acceptance criteria

Create/edit/delete reminders, schedule notifications, action buttons, permission and channels, persistence, reboot reschedule.

## Architecture and data flow

ReminderViewModel -> ReminderRepository -> Room store (authority) -> ReminderScheduler (AlarmManager or WorkManager) -> BroadcastReceiver -> NotificationManager.

## Implementation explanation

save validates ID/title, persists then cancels old system schedule and schedules enabled reminder. delete removes DB then cancels pending alarm. reconcile schedules enabled future entries. Scheduler must use stable PendingIntent identity and receiver must re-read DB to guard against races or stale alarms.

## Edge cases and testing plan

Edit same ID, disable, delete before firing, notification permission denied, exact alarm access unavailable, reboot, clock/timezone changes, duplicate receive. Fake scheduler asserts cancel/schedule calls; test receiver on device.

## SDE-2 extensions and remaining work

Use immutable PendingIntent with stable request code or unique data URI, notification channels on API 26+, POST_NOTIFICATIONS permission on API 33+, BOOT_COMPLETED receiver where applicable, exact scheduling only with eligibility/access. Missing: concrete Room/AlarmManager/notification code, receiver, reboot and UI.

## Interview questions and answers

### 1. AlarmManager versus WorkManager?

AlarmManager for time-based user events; WorkManager for deferrable persistent work. Exact alarm use requires appropriate access and justification.

### 2. What is a notification channel?

User-controllable category required on Android 8+; notification importance and sound settings are associated with channel.

### 3. What does POST_NOTIFICATIONS control?

Android 13+ runtime permission to post most notifications; denied permission requires graceful behavior and contextual request.

### 4. How identify a PendingIntent?

Matching depends on operation, request code and Intent filter identity; extras alone do not distinguish otherwise identical intents.

### 5. Why FLAG_IMMUTABLE?

Prevent other senders from modifying intent fields when mutability is unnecessary, reducing risk.

### 6. Why re-read DB on alarm delivery?

An old scheduled event may arrive after edit/delete; verify current enabled flag and matching schedule version before showing.

### 7. How survive reboot?

Persist reminder definitions and reconcile/reschedule using appropriate boot receiver; alarms generally do not survive reboot.

### 8. How avoid duplicate notifications?

Stable notification ID, idempotent processing and persisted delivery marker/version when needed.

### 9. Wall clock or elapsed time?

Wall clock for calendar reminders; elapsed time for relative durations. Handle timezone/clock changes explicitly.

### 10. What should happen if exact access is denied?

Explain limitation when exactness is core, offer inexact fallback where acceptable and don't bypass OS restrictions.

## Quick revision

Read the reference Kotlin file, trace the architecture above, and be able to explain every trade-off in the interview Q&A. Implement the remaining work before claiming full syllabus coverage.
