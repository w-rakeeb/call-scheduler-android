# Call Scheduler for Android

[![Call Scheduler for Android with two scheduled calls in the Daybreak layout](docs/showcase/cover.jpg)](https://call-scheduler-android.vercel.app/)

<p align="center"><strong><a href="https://github.com/w-rakeeb/call-scheduler-android/releases/latest/download/Call-Scheduler.apk">Download APK</a></strong> &nbsp; · &nbsp; <a href="https://call-scheduler-android.vercel.app/">Website &amp; interactive tour</a> &nbsp; · &nbsp; <a href="GUIDE.md">User guide</a> &nbsp; · &nbsp; <a href="https://github.com/w-rakeeb/call-scheduler-android/releases">Releases</a></p>

Schedule an automatic call, get a reminder or plan a morning wake-up routine. The Android app works locally without ads, an account or a paid attempt limit.

## Start in under a minute

1. Install **[Call-Scheduler.apk](https://github.com/w-rakeeb/call-scheduler-android/releases/latest/download/Call-Scheduler.apk)** from [GitHub Releases](https://github.com/w-rakeeb/call-scheduler-android/releases/latest). The release includes a SHA-256 checksum. For updates, install over the previous official version.
2. Open **Settings**. Enable Notifications and Alarms & reminders. For automatic calling, also allow Phone and choose the SIM you want to use.
3. Try **Settings → Test alarms → One reminder**. A notification should arrive after 15 seconds. This test never dials.

## Run now

[![Call editor and History on two phones. Run now appears separately from Save changes and Schedule again.](docs/showcase/run-now.jpg)](GUIDE.md#run-now)

Use **Run now** from a draft, a schedule’s **⋯** menu or a History entry. A reminder appears immediately. For an automatic call, review the number and line, then choose **Call now**.

The action runs once. Your saved schedule, pause state, next alarm and retry count stay in place. Tapping Run now does not save an unfinished draft.

## Wake-up routines

[![Five wake-up attempts with growing gaps at 7:00, 7:02, 7:05, 7:10 and 7:20](docs/showcase/wake-up.jpg)](https://call-scheduler-android.vercel.app/#routine)

Choose one morning or specific weekdays. Set a limit, skip dates and use **Stop retries** to finish the current session early. **Stop on connection** optionally checks the call log before retrying. Voicemail can count as an answer. Only schedule repeated calls with the recipient’s agreement.

| What you want | What to choose |
| --- | --- |
| Dial automatically | **Auto call** with your preferred SIM, speakerphone and optional extension. Normal carrier rates apply. |
| Decide when to dial | **Reminder** with a note. Call or snooze for five minutes from the notification. |
| Keep a routine | **Repeat** by minute, hour, day, week, weekday or month. Preview future times and set a limit or end date. |
| Handle a busy line | Choose to skip, defer or post a reminder when already on another call. Wake-up routines stop if the phone is busy. |
| Track elapsed time | The optional **Call timer** alerts from the dial request. It does not hang up. |

## Appearance

[![Daybreak and Classic appearance controls with 14 color palettes](docs/showcase/appearance.jpg)](https://call-scheduler-android.vercel.app/#tour)

[Schedule](docs/screenshots/home.png) · [Editor](docs/screenshots/editor.png) · [History actions](docs/screenshots/options.png) · [Wake-up](docs/screenshots/wake-up.png) · [Settings](docs/screenshots/settings.png) · [Guide](docs/screenshots/guide.png)

The images show real Android screens in device mockups with sample schedules and a standardized status bar. No personal contacts or call history are shown.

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

## Website

The [product site](https://call-scheduler-android.vercel.app/) is in [website/](website/). Open `website/index.html` in a browser to preview it locally. Deploy only the `website` directory as a static site. It uses local fonts, artwork and app screenshots. No build or secrets are required.

## Feedback

Please [report a bug](https://github.com/w-rakeeb/call-scheduler-android/issues/new) with your Android version, device model, app version and steps to reproduce. Remove phone numbers, names, call logs and other private information.

Maintained by [w-rakeeb](https://github.com/w-rakeeb).
