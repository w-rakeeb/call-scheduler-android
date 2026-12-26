<p align="center">
  <a href="https://call-scheduler-android.vercel.app/"><img src="docs/mark.svg" width="78" height="78" alt="Call Scheduler sunrise and handset logo"></a>
</p>

<h1 align="center">Call Scheduler</h1>

<p align="center"><strong>Schedule a call, set a reminder or plan a wake-up routine on Android.</strong></p>

<p align="center">
  <a href="https://github.com/w-rakeeb/call-scheduler-android/releases/latest"><img src="https://img.shields.io/github/v/release/w-rakeeb/call-scheduler-android?label=release&amp;color=ffbc88" alt="Latest release"></a>
  <a href="https://github.com/w-rakeeb/call-scheduler-android/releases"><img src="https://img.shields.io/github/downloads/w-rakeeb/call-scheduler-android/total?label=asset%20downloads&amp;color=98e2ca" alt="Release asset downloads"></a>
  <a href="#install"><img src="https://img.shields.io/badge/Android-8.0%2B-99cfff" alt="Android 8.0 or later"></a>
  <a href="PRIVACY.md"><img src="https://img.shields.io/badge/privacy-on%20device-c7b5ff" alt="Data stays on your device"></a>
  <a href="https://github.com/w-rakeeb/call-scheduler-android/releases/download/v1.3.0/Call-Scheduler.apk"><img src="https://img.shields.io/badge/APK-822%20KiB-ffb6c6" alt="Version 1.3.0 APK size, 822 KiB"></a>
</p>

<p align="center">
  <a href="https://github.com/w-rakeeb/call-scheduler-android/releases/latest/download/Call-Scheduler.apk"><strong>Download APK</strong></a> &nbsp;·&nbsp;
  <a href="https://call-scheduler-android.vercel.app/#tour">App tour</a> &nbsp;·&nbsp;
  <a href="https://github.com/w-rakeeb/call-scheduler-android/releases/latest">Releases</a>
</p>
<p align="center">
  <a href="GUIDE.md">Guide</a> &nbsp;·&nbsp;
  <a href="CONTRIBUTING.md#build-on-windows">Build</a> &nbsp;·&nbsp;
  <a href="PRIVACY.md">Privacy</a> &nbsp;·&nbsp;
  <a href="SUPPORT.md">Support</a>
</p>

[![Two Android phones showing tomorrow’s calls and a five-attempt wake-up routine in the Daybreak layout](docs/showcase/daybreak.png)](https://call-scheduler-android.vercel.app/)

## A 7 AM wake-up call

Start at **7:00 AM** and allow up to five attempts. With a fixed two-minute gap, the last call is at **7:08**. Growing gaps give the other person more time between tries.

[![Growing gaps of 2, 3, 5 and 10 minutes give calls at 7:00, 7:02, 7:05, 7:10 and 7:20 AM](docs/showcase/morning.png)](https://call-scheduler-android.vercel.app/#routine)

- **Stop retries** ends this morning’s attempts. The next scheduled morning stays in place.
- **Stop on connection** checks the previous call before retrying. This requires optional Call Log access. Voicemail can count as a connection, and a missing record also stops retries.
- **Skip next morning** gives a recurring routine a day off. Use **Exceptions** for specific dates.

Only schedule repeat calls with the recipient’s agreement. [Compare both patterns](https://call-scheduler-android.vercel.app/#routine) or [set up a routine](GUIDE.md#wake-up-calls).

## Calls and reminders

| When you want to… | Choose | What happens |
| --- | --- | --- |
| Dial at a particular time | **Auto call** | Android receives a dial request using the selected line. Choose a SIM in advance on dual-SIM phones. |
| Decide when you’re ready | **Reminder** | A notification shows your note. You can call or snooze for five minutes. |
| Act without changing a schedule | **Run now** | From the editor, a saved schedule or History, send one reminder immediately or confirm a single call. The next alarm and retry count stay intact. |
| Keep a regular appointment | **Repeat** | Pick an interval or weekdays, preview the next dates and set a total or an end date. |

[![Run now in the call editor and the History menu](docs/showcase/run-now.jpg)](GUIDE.md#run-now)

## Install

1. Download the [signed Android APK](https://github.com/w-rakeeb/call-scheduler-android/releases/latest/download/Call-Scheduler.apk) and open it on your phone. For updates, install over the previous official copy to keep your schedules. [Verify the download](SECURITY.md#verify-the-apk).
2. In **Settings**, enable **Notifications** and **Alarms & reminders**. Enable **Phone** if you want automatic dialing.
3. Try **Settings → Test alarms → One reminder**. A notification should arrive after 15 seconds. The test never dials.

**Compatibility** · Android 8.0 or newer. Automatic calls require a voice-capable device and a working line. Carrier rates apply. Devices without calling service can still use reminders. Version 1.3.0 was installed on a OnePlus 15 running Android 17. [Testing and limitations](CONTRIBUTING.md#testing).

**Privacy** · No account, ads, analytics or internet permission. Schedules, notes and up to 250 history entries stay in app storage. There is no paid attempt limit. [See what each permission does](PRIVACY.md).

## Make it yours

Open **Settings → Appearance** to switch between Daybreak and Classic. Choose from 14 palettes and use light, dark or system mode. Each layout remembers its own palette.

[![Daybreak and Classic, light and dark modes, and palette choices on the Appearance screen](docs/showcase/appearance.jpg)](docs/screenshots/themes.png)

<details>
<summary><strong>View all ten app screens</strong></summary>

| Scheduling | Controls | Settings |
| --- | --- | --- |
| [Upcoming calls](docs/screenshots/home.png) | [Wake-up routine](docs/screenshots/wake-up.png) | [Appearance](docs/screenshots/themes.png) |
| [Call editor](docs/screenshots/editor.png) | [Call confirmation](docs/screenshots/confirm.png) | [Permissions and tests](docs/screenshots/settings.png) |
| [Reminder](docs/screenshots/reminder.png) | [History actions](docs/screenshots/options.png) | [Quick guide](docs/screenshots/guide.png) |

[About and project links](docs/screenshots/about.png) · [Browse the gallery](https://call-scheduler-android.vercel.app/#tour)

Screens show sample schedules on Android with a standardized status bar. The contact details are fictional.

</details>

## Project

- **Using the app** · [Full guide](GUIDE.md) · [Troubleshooting](SUPPORT.md) · [Changes](CHANGELOG.md)
- **Development** · [Build and test](CONTRIBUTING.md) · [Android source](source/java) · [Website source](website)
- **Ownership** · Maintained by [w-rakeeb](https://github.com/w-rakeeb). See [project rights and third-party credits](NOTICE.md).

Call Scheduler is unsuitable for emergencies. A dial request does not confirm an answer. The call timer sends an alert and leaves the call running.
