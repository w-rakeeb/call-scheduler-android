<div align="center">
  <img src="docs/mark.svg" width="96" alt="Call Scheduler sunrise and handset">
  <h1>Call Scheduler</h1>
  <p>Schedule a call, get a reminder, or plan a morning wake-up routine on Android.</p>
  <p><strong><a href="https://github.com/w-rakeeb/call-scheduler-android/releases/latest/download/Call-Scheduler.apk">Download APK</a></strong> &nbsp; · &nbsp; <a href="GUIDE.md">User guide</a> &nbsp; · &nbsp; <a href="https://github.com/w-rakeeb/call-scheduler-android/releases">Releases</a></p>
  <p>Android 8.0+ &nbsp; · &nbsp; No account &nbsp; · &nbsp; No ads &nbsp; · &nbsp; No scheduling quota</p>
</div>

<p align="center">
  <img src="docs/screenshots/home.png" width="30%" alt="Daybreak home with three quick actions">
  <img src="docs/screenshots/editor.png" width="30%" alt="Call editor with time, contact, SIM and speakerphone options">
  <img src="docs/screenshots/wake-up.png" width="30%" alt="Weekday wake-up routine with growing retry gaps">
</p>

## Get started

1. Install **Call-Scheduler.apk** from the [latest release](https://github.com/w-rakeeb/call-scheduler-android/releases/latest). If prompted, allow installation from your browser or file manager for this install.
2. Open **Settings** in Call Scheduler. Allow notifications and exact alarms when requested. Phone access is needed for automatic dialing.
3. Try **Settings → Test alarms → One reminder**. A notification should arrive after 15 seconds. The test does not dial.
4. Pick **Auto call**, **Wake-up calls**, or **Reminder**. Choose the time and number, check the SIM and repeat settings, then save.

## What you can schedule

| Mode | What happens |
| --- | --- |
| Auto call | Asks Android to dial a number at the scheduled time. Choose a SIM on dual-SIM phones. Normal carrier charges apply. |
| Reminder | Sends a notification. Snooze it for five minutes or use the available dialing action. |
| Wake-up | Runs a bounded series on one morning or selected weekdays. Skip dates, choose fixed or growing gaps, and stop the remaining attempts from the notification. |

A five-call **Growing** routine starting at 7 AM tries at 7:00, 7:02, 7:05, 7:10 and 7:20. Stop on connection can end retries earlier. Voicemail can count as connected. Schedule repeated calls only with the recipient’s agreement.

You can also choose minute, hour, day, week or month intervals, a count limit, an inclusive end date and individual weekdays. The editor previews upcoming times. Daybreak and Classic include light, dark and system modes with 14 palettes.

## Compatibility and privacy

- The universal APK targets Android API 36 with a minimum of API 26. It contains no native CPU-specific code. The release was tested on a OnePlus 15 running Android 17. Other devices and Android versions have not all been tested.
- Automatic calls need a voice-capable phone, a working line and Android permissions. Devices without voice service can use reminders. Phone software and battery restrictions can affect delivery and call routing.
- No internet permission, analytics or cloud account. Schedules and up to 250 history entries stay in app storage. The system contact picker shares the selected number. Call Log access is optional. See [permissions and limitations](GUIDE.md#permissions-and-privacy).
- The timer is an alert measured from dialing. It does not disconnect calls. This app is unsuitable for emergencies.

## Build on Windows

Install a JDK 21, Android SDK Platform 36 and Android Build Tools 36.0.0. Set `JAVA_HOME` and `ANDROID_HOME`, or pass `-Jdk` and `-Sdk` paths.

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\Build.ps1
```

The script runs the Java scheduling tests, builds the APK and verifies its signature. The output is `release/Call Scheduler.apk`. The first local build creates its own signing key under `work/`. Keep that folder private and back up the key for future updates. A locally signed build cannot update the published app in place.

The source builds offline with the bundled open fonts. Two Classic typefaces fall back to Inter unless installed separately. See [credits and optional fonts](NOTICE.md).

## Feedback

Please [report a bug](https://github.com/w-rakeeb/call-scheduler-android/issues/new) with your Android version, device model, app version and steps to reproduce. Remove phone numbers, names, call logs and other private information.

Maintained by [w-rakeeb](https://github.com/w-rakeeb).
