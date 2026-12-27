<p align="center">
  <a href="https://call-scheduler-android.vercel.app/"><img src="docs/mark.png" width="84" height="84" alt="Call Scheduler outgoing call logo"></a>
</p>

<h1 align="center">Call Scheduler</h1>

<p align="center"><strong>Make a call now, schedule it for later or get a reminder on Android.</strong></p>

<p align="center">
  <a href="https://github.com/w-rakeeb/call-scheduler-android/releases/latest"><img src="https://img.shields.io/github/v/release/w-rakeeb/call-scheduler-android?label=release&amp;color=blue" alt="Latest release"></a>
  <a href="https://github.com/w-rakeeb/call-scheduler-android/releases"><img src="https://img.shields.io/github/downloads/w-rakeeb/call-scheduler-android/total?label=asset%20downloads&amp;color=blue" alt="Release asset downloads"></a>
  <a href="#install"><img src="https://img.shields.io/badge/Android-8.0%2B-blue" alt="Android 8.0 or later"></a>
  <a href="PRIVACY.md"><img src="https://img.shields.io/badge/privacy-on%20device-blue" alt="Data stays on your device"></a>
</p>

<p align="center">
  <a href="https://github.com/w-rakeeb/call-scheduler-android/releases/latest/download/Call-Scheduler.apk">Download APK</a> &nbsp;·&nbsp;
  <a href="https://call-scheduler-android.vercel.app/#tour">App tour</a> &nbsp;·&nbsp;
  <a href="https://github.com/w-rakeeb/call-scheduler-android/releases/latest">Releases</a>
</p>
<p align="center">
  <a href="GUIDE.md">Guide</a> &nbsp;·&nbsp;
  <a href="CONTRIBUTING.md#build-on-windows">Build</a> &nbsp;·&nbsp;
  <a href="PRIVACY.md">Privacy</a> &nbsp;·&nbsp;
  <a href="SUPPORT.md">Support</a>
</p>

[![Maya Chen’s next scheduled call, with its note and Call now and Edit controls](docs/showcase/dial.png)](docs/showcase/8k/dial.png)

<p align="center"><a href="https://call-scheduler-android.vercel.app/#tour">Explore 20 screens</a> · <a href="docs/showcase/8k">View the 8K artwork</a></p>

## Calls on your terms

You promised to call Maya at **2:30 PM** about a design proposal. Pick her contact, add the note, then choose how to follow up.

| What you want | Choose | What happens |
| --- | --- | --- |
| Dial at 2:30 | **Auto call** | Android receives a dial request on the line you chose. |
| Wait until you’re free | **Reminder** | See your note, call from the notification or snooze for five minutes. |
| Call a little early | **Call now** | Check the number and SIM before dialing. A single run keeps the original schedule. |
| Follow up every week | **Repeat** | Preview dates, set a limit and move one occurrence when plans change. |

### New in 1.6.0

Pin Maya in [Favorites](docs/screenshots/favorites.png). Tap her name to start a new schedule, or hold it to see her [upcoming calls and recent activity](docs/screenshots/profile.png). Pick **+10 min**, **+30 min**, **Tonight** or **Tomorrow** in the [time picker](docs/screenshots/editor.png).

- Going away? Choose **Pause until** from the [schedule menu](docs/screenshots/options.png). The next eligible date appears before you confirm.
- Planning two calls at once? A warning flags matching minutes across the first seven days, including retries.
- Switching phones? [Back up](GUIDE.md#backup-and-restore) schedules with optional templates and history. Review new entries before adding them.

[Apricot](docs/screenshots/themes.png) is the signature theme. Preview the call list in [dark](docs/screenshots/home.png) and [light](docs/screenshots/light.png) mode.

Open the **Keypad** to enter a number or pick a contact. Choose **Schedule** to set a time, or **Call now** to review the number and line before dialing.

[![Keypad with a sample phone number, Schedule and Call now](docs/showcase/keypad.png)](docs/showcase/8k/keypad.png)

## When you need a second try

Use **Repeat → Retries** for a series of calls or reminders. Choose a limit and fixed or growing gaps. Tap the contact beneath the countdown to see upcoming attempts. Delay one or stop for today.

[![Retry countdown with the next attempt, Delay and Stop retries controls](docs/showcase/callbacks.png)](docs/showcase/8k/callbacks.png)

- **Count as first try** can replace an upcoming first attempt within 30 minutes. [See the choices](docs/screenshots/early.png).
- **Stop on connection** checks the previous outgoing call with optional Call Log access. Voicemail can count. Unavailable records also stop retries.
- **Stop retries** ends the active session. Future dates stay scheduled. Use repeat calls only with the recipient’s agreement.

[Compare retry timings](https://call-scheduler-android.vercel.app/#routine) · [Set up retries](GUIDE.md#call-retries) · [Home screen widget and templates](GUIDE.md#daily-tools) · [Backup and restore](GUIDE.md#backup-and-restore)

## Install

1. Download the [signed Android APK](https://github.com/w-rakeeb/call-scheduler-android/releases/latest/download/Call-Scheduler.apk) and open it on your phone. For updates, install over the previous official copy to keep your schedules. [Verify the download](SECURITY.md#verify-the-apk).
2. In **Settings**, enable **Notifications** and **Alarms & reminders**. Enable **Phone** if you want automatic dialing.
3. Try **Settings → Test alarms → One reminder**. A notification should arrive after 15 seconds. The test never dials.

**Compatibility** · Android 8.0 or newer. Automatic calls require a voice-capable device and a working line. Carrier rates apply. Devices without calling service can still use reminders. Version 1.6.0 was installed on a OnePlus 15 running Android 17. [Testing and limitations](CONTRIBUTING.md#testing).

**Privacy** · No account, ads, analytics or internet permission. Schedules, favorites, templates and the last 250 events live on your device. Manual exports include readable contact details. There is no paid attempt limit. [See what each permission does](PRIVACY.md).

## Apricot in light and dark

Apricot pairs peach with graphite at night and warm brown with cream in light mode. In **Settings → Appearance**, choose a mode or follow Android. Dial and Classic each remember your selection from 15 palettes.

[![The same call in Apricot’s light and dark modes, side by side](docs/showcase/appearance.png)](docs/showcase/8k/appearance.png)

<details>
<summary><strong>View all 18 app screens</strong></summary>

| Scheduling | Controls | Settings |
| --- | --- | --- |
| [Upcoming calls](docs/screenshots/home.png) | [Retries](docs/screenshots/retries.png) | [Appearance](docs/screenshots/themes.png) |
| [Keypad](docs/screenshots/keypad.png) | [Quick start](docs/screenshots/empty.png) | [Light mode](docs/screenshots/light.png) |
| [Call editor](docs/screenshots/editor.png) | [Call confirmation](docs/screenshots/confirm.png) | [Daily tools](docs/screenshots/settings.png) |
| [Reminder](docs/screenshots/reminder.png) | [Schedule actions](docs/screenshots/options.png) | [Quick guide](docs/screenshots/guide.png) |
| [Countdown](docs/screenshots/live.png) | [Early call choices](docs/screenshots/early.png) | [Readiness](docs/screenshots/readiness.png) |
| [Grouped history](docs/screenshots/history.png) | [Time zones](docs/screenshots/travel.png) | [About and project links](docs/screenshots/about.png) |

[Browse the gallery](https://call-scheduler-android.vercel.app/#tour)

Screens show sample schedules on Android with a standardized status bar. The contact details are fictional.

</details>

## Project

- **Using the app** · [Full guide](GUIDE.md) · [Troubleshooting](SUPPORT.md) · [Changes](CHANGELOG.md)
- **Development** · [Build and test](CONTRIBUTING.md) · [Android source](source/java) · [Website source](website)
- **Ownership** · Maintained by [w-rakeeb](https://github.com/w-rakeeb). See [project rights and third-party credits](NOTICE.md).

Call Scheduler is unsuitable for emergencies. A dial request does not confirm an answer. The call timer sends an alert and leaves the call running.
