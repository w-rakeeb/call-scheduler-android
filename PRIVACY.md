# Privacy in Call Scheduler

[Project home](README.md) · [Permission setup](GUIDE.md#permissions-and-privacy) · [APK verification](SECURITY.md)

This page describes **Call Scheduler 1.7.0** for Android, package `com.wrakeeb.callscheduler`.

## What stays on your phone

The Android app has no analytics, advertising or cloud account. When you tap **Check GitHub**, the app requests the latest release URL from GitHub. GitHub receives ordinary connection information such as your IP address. The request includes no contact, schedule or history data. No background update checks run. It uses private app storage for your schedules, favorites, contact templates, settings and the most recent **250 history entries**. A history entry can include a snapshot of a schedule, including its number, title, note, line and timing. This is how **Schedule again** can reopen the details.

A favorite stores its name and number separately. If you select a photo in the system picker, the app stores a 192 × 192 thumbnail in private storage. Remove a photo or favorite from its profile to erase the thumbnail. The original image stays with its provider. A profile uses only schedules and activity already in Call Scheduler.

Deleting a schedule leaves its past activity in History. Use **History → Clear history** to remove that activity and dismiss past reminders while keeping future schedules. Clearing app data or uninstalling removes the app’s records. The app disables automatic backup and excludes its preferences from cloud backup and device transfer.

## What you control

**App lock** gates access to the interface and hides notification details. It leaves scheduled activity running. Contact defaults, including SIM preferences, stay on this phone. The missed-call picker reads the last seven days locally and opens a draft only when you choose a number.

**Privacy mode** clears current alerts, masks identifying details in notifications and on the home screen widget, and blocks app screenshots and Recents previews. It leaves contact information visible when you open the app. The dialer and carrier keep their own records.

**Export schedules** defaults to an encrypted .csb file (AES-256-GCM with a random salt and nonce, PBKDF2-HMAC-SHA256 with 600,000 iterations). The app does not save the password. Turning protection off writes readable JSON to a destination you select in the Android file picker. It contains selected names, phone numbers, notes and timing preferences. Templates and History are off by default. If selected, they include all saved entries in that category, including numbers and notes from other schedules. Favorites, photos and SIM identifiers are excluded. A cloud storage provider may sync the file. Keep it private and delete it separately when finished. Imported schedules are added as paused copies.

## Why the app asks for access

| Android access | What the app uses it for |
| --- | --- |
| Phone | Dialing, checking for another active call and choosing a line. Reminders work without automatic dialing. |
| Notifications | Reminders, upcoming retry controls, timer alerts and status messages. Alerts may display names, numbers and notes. Check your lock screen settings if these are sensitive. |
| Alarms & reminders | Scheduling precise alarms, including snoozed reminders. Availability depends on Android settings. |
| Call Log, optional | On request, viewing recent missed numbers and checking whether the previous outgoing call connected before retrying. Manual stopping works without it. |
| Vibration | Reminder vibration, subject to Android notification settings. |
| Internet | Checking GitHub for updates when requested. |
| Biometrics | Android verifies your identity for app lock. The app receives no biometric templates. |
| Boot completed | Restoring saved schedules when Android restarts. |

**Contacts** use Android’s picker. The app reads the selected phone number and display name. It does not request access to your full address book.

**Stop on connection** looks for an outgoing call near the last dial request and compares the number and recorded duration. A positive duration can include voicemail. Missing information stops the retry sequence. The app records the outcome, without copying system call log rows into its own history.

## Outside the app

Your phone app, Android and mobile carrier handle calls and may keep their own records. Clearing Call Scheduler history leaves those records alone. GitHub, downloads and the product website open outside the app. Their hosting providers handle the resulting web requests.

Public reports can expose private information. Replace names and numbers with examples and remove personal details from screenshots before [asking for help](SUPPORT.md).

## Inspect the implementation

[Permissions](source/AndroidManifest.xml) · [Storage](source/java/Store.java) · [Connection checks](source/java/Engine.java) · [Backup rules](source/res/xml/backup_rules.xml)
