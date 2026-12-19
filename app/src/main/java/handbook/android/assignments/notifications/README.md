# Notification and Reminder System

## What this assignment is

A reminder-management flow with create, edit, delete, and scheduled delivery behavior.

## What we solved

ReminderRepository coordinates storage and a scheduler. The Android demo implements those adapters in memory and emits in-app fired events after ten seconds. It does not schedule OS alarms or post system notifications.

## Start here and follow the flow

Start at [RemindersScreen.kt](ui/RemindersScreen.kt). Follow its callbacks into [RemindersViewModel.kt](viewmodel/RemindersViewModel.kt), then follow its feature-local data and domain classes.

**Runtime flow:** RemindersScreen save/edit/delete → RemindersViewModel → ReminderRepository → in-memory store and scheduler → rows/fired flows → screen.

| File | Responsibility |
| --- | --- |
| [ReminderRepository.kt](data/ReminderRepository.kt) | Feature repository, transport or persistence adapter |
| [ReminderModels.kt](domain/ReminderModels.kt) | Feature models, contracts and business rules |
| [RemindersScreen.kt](ui/RemindersScreen.kt) | Compose screen and UI callbacks |
| [RemindersViewModel.kt](viewmodel/RemindersViewModel.kt) | Feature state and scoped UI actions |

Repositories and platform adapters belong in `data/`; assignment-specific models and rules belong in `domain/`. Only reused code lives in [shared](../../shared/README.md).

## Try the example

Enter a reminder and schedule it. Wait ten seconds for an in-app Fired entry; edit or delete a reminder and follow scheduler cancellation/rescheduling.

## Testing and current limits

The [all-assignment smoke test](../../../../../../test/java/handbook/android/SmokeTests.kt) covers all twenty assignment flows. The original edge cases and remaining production work are explained below; simulated adapters remain explicitly labeled.

**Syllabus:** Google Keep Document.pdf, pp. 17-18.

**Implementation status:** Study/demo implementation. The solution and remaining production work are explained in this guide.

**Reference Kotlin:** [ReminderRepository.kt](data/ReminderRepository.kt)

**Compose demo:** [RemindersScreen.kt](ui/RemindersScreen.kt). See the coverage report for remaining integrations.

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
