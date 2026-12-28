# Working on Call Scheduler

[Project home](README.md) · [User guide](GUIDE.md) · [Report an issue](SUPPORT.md) · [Project rights](NOTICE.md#project-code)

For a bug, start with the smallest example that reproduces it. A feature suggestion is easiest to evaluate when it describes a specific schedule, the outcome you wanted and what happened instead. Use sample data in every public post.

## Build on Windows

Use a JDK 21 installation, Android SDK Platform 36 and Android SDK Build Tools 36.0.0. Run the following from the repository root with `JAVA_HOME` and `ANDROID_HOME` set.

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\Build.ps1
```

Alternatively, pass the SDK and JDK directories to the script with `-Sdk` and `-Jdk`. [Build.ps1](Build.ps1) compiles the Java app and resources, runs the scheduling tests, creates the APK and verifies its signature. With the toolchain installed, the Android build works offline.

| Path | Purpose |
| --- | --- |
| [MainActivity.java](source/java/MainActivity.java) | Screens, schedule editor, validation and settings |
| [Plan.java](source/java/Plan.java) | Recurrence, exceptions and retrys |
| [Engine.java](source/java/Engine.java) · [Receiver.java](source/java/Receiver.java) | Alarms, notifications, call requests and restoration |
| [Store.java](source/java/Store.java) | Local schedules, preferences and history |
| [PlanTest.java](source/test/PlanTest.java) | Assertions for scheduling and one-time actions |
| [AndroidManifest.xml](source/AndroidManifest.xml) | Android version requirements, permissions and components |
| [website/](website/) | Static product site, type and campaign artwork |

### Local builds and updates

The output is `release/Call Scheduler.apk`. A first build generates a signing key and password in `work/`. Keep these private and backed up. Avoid committing build output, credentials, personal screenshots or device logs.

A locally signed APK cannot update the official installation. Use an emulator or a separate test device. Uninstalling an existing copy removes its local data. For normal use, [download the signed release](https://github.com/w-rakeeb/call-scheduler-android/releases/latest).

The public source includes open fonts. Two optional Classic typefaces fall back to Inter in a default source build. [Font credits and configuration](NOTICE.md#fonts).

## Testing

The automated tests cover independent manual runs, fixed and growing gaps, count limits, date exceptions, end dates, calendar boundaries and number validation. Review changes to the next due time, attempt count and enabled state together.

For a manual check without dialing, use a test installation.

1. Open **Settings → Test alarms → One reminder** and check delivery after 15 seconds.
2. Select **Test repeat**. Stop retries after the first notification and verify the second never appears.
3. Create a **Reminder** with a fictional number and a future time. Tap **Run now**. Check that History records one reminder and the original due time stays in place. Leave the dialing action alone.
4. Open Keypad. Verify that a short number stays in the keypad and a valid sample opens an unsaved draft. Cancel at call confirmation. Preview a five-attempt **Retries** series at 2:30 PM. Compare fixed two-minute gaps with growing gaps. Check the start and finish times in the [guide](GUIDE.md#call-retries).
5. Check Dial and Classic with light and dark modes, a narrow screen and larger text.

For a reminder with retries due within 30 minutes, count the first attempt early. Confirm that the second time stays in place. Stop retries and check the next date and grouped History. Test a one-time move followed by a note edit, a paused backup restore and notification masking. Use only synthetic data for screenshots and backups.

Check the time shortcuts with a fixed zone and verify that **Pause until** respects the repeat pattern. Try overlapping automatic schedules without dialing. Confirm a canceled warning makes no change. Restore the same test file twice, including templates and history. Verify that the second restore adds no entries and new schedules stay paused. Test both swipe directions and Undo on reminders.

Exercise the month, week and upcoming views with recurring schedules. Check overnight quiet hours, wrong backup passwords, search Undo and the missed-call draft. Confirm app lock on a test device with screen credentials. Check updates manually and confirm offline scheduling still works.

The v1.7.0 checks used an Android 15 emulator and a OnePlus 15 running Android 17. The isolated test build blocked outgoing calls. No carrier call was placed during these checks. Carrier behavior, manufacturer power management and other Android versions can vary.

## Proposing a change

Keep related edits together. Describe the user-visible behavior before and after, include the tests you ran and mention any new permissions. For UI work, show both light and dark screenshots using sample data. For changes to timing, include a concrete date, time zone and expected sequence in the tests. Read the [existing project terms](NOTICE.md#project-code) before reusing code.

## Website

Open [website/index.html](website/index.html) locally in a browser. No package installation or build step is needed. The [published site](https://call-scheduler-android.vercel.app/) uses the contents of `website/` as its deployment root. Keep environment files and local Vercel settings out of the repository.
