# Call Scheduler guide

[Download the APK](https://github.com/w-rakeeb/call-scheduler-android/releases/latest/download/Call-Scheduler.apk) · [Project home](README.md) · [Interactive tour](https://call-scheduler-android.vercel.app/#tour) · [Support](SUPPORT.md)

[Run now](#run-now) · [Schedule](#schedule-a-call-or-reminder) · [Wake-up calls](#wake-up-calls) · [Other repeats](#other-repeats) · [Daily tools](#daily-tools) · [Backups](#backup-and-restore) · [Permissions](#permissions-and-privacy)

## First run

Install the [official release](https://github.com/w-rakeeb/call-scheduler-android/releases/latest). Open **Settings** and allow **Notifications** and **Alarms & reminders**. For automatic calling, allow **Phone** and choose a line. You can leave **Call Log** off unless you use Stop on connection.

Open **Settings → Test alarms**. **One reminder** fires after 15 seconds. **Test repeat** adds a second notification a minute after the first. Neither test places a call. For the repeat test, try **Stop retries** after the first notification.

## Run now

Open the editor, a saved schedule’s **⋯** menu, or a **History** entry. Tap **Run now**.

- **Reminder** posts one notification immediately. Use its actions to call or snooze for five minutes.
- **Auto call** shows the number and line. Choose a SIM if prompted, then tap **Call now** to dial once. Cancel to leave the phone idle. Usual carrier rates apply.
- In the editor, Run now uses the current number, note and settings, including unsaved changes. It leaves the draft open. Use **Schedule call**, **Set reminder** or **Save changes** separately to save it.
- For the first attempt of an enabled wake-up routine due within 30 minutes on the same day, a matching number, extension and mode bring up a choice. **Call once** or **Send once** leaves the routine intact. **Count as first try** replaces its first attempt once Android accepts the dial request or reminder. This choice returns you to the schedule.
- For example, at **6:58 AM**, counting a 7:00 AM first try keeps the next attempt at **7:02 AM**. A rejected request leaves the original attempt in place. [See the choices](docs/screenshots/early.png).
- History shows the result of the request. A dial request does not confirm that someone answered.

## Schedule a call or reminder

1. Choose a quick action on the Daybreak home screen. If schedules already exist, tap **+**. In Classic, use **Schedule call**.
2. Tap the time and date. Enter a phone number or choose a contact. A title is optional. The app accepts 5–15 digits and an optional leading plus sign. Service codes and emergency numbers are excluded from automatic calling.
3. Choose **Auto call** to dial automatically or **Reminder** to decide later. Notifications can be snoozed for five minutes. Your Android version, dialer and permissions determine which dialing action appears.
4. For unattended calling, select a specific SIM, especially if your phone normally asks you to choose. Speakerphone requests the loudspeaker when dialing. Headsets and phone software can override that request.
5. Tap **Repeat** or **Wake-up** to change the pattern. Review the preview and tap **Apply repeat**. Back discards edits to the pattern.
6. Add an optional note, then save. Review the confirmation for repeating automatic calls. Carrier charges can apply to each attempt.

## Wake-up calls

Choose **Repeat → Wake-up**. The shortcut starts at the next 7 AM with five total attempts and a two-minute gap. Adjust both before saving. Choose **Just once**, **Mon–Fri**, **Every day**, or tap weekday initials individually. The selected weekdays use the same start time and get a fresh attempt count each day.

| Attempt | Fixed, two minutes | Growing |
| --- | --- | --- |
| 1 | 7:00 AM | 7:00 AM |
| 2 | 7:02 AM | 7:02 AM |
| 3 | 7:04 AM | 7:05 AM |
| 4 | 7:06 AM | 7:10 AM |
| 5 | 7:08 AM | 7:20 AM |

Growing gaps are 2, 3, 5, then 10 minutes. Later gaps stay at 10 minutes. A series supports 2–30 total attempts and must finish before midnight. Use repeated calls only with permission from the person receiving them.

- **Exceptions** appears after selecting recurring mornings. Tap + to exclude a date. Tap an excluded date to restore it.
- **Skip next morning** skips one upcoming session from the home screen.
- **Stop retries** on the schedule or notification cancels the rest of the current morning. Future mornings stay scheduled. A call in progress continues.
- **Stop on connection** checks the previous outgoing call before retrying. A positive logged duration stops retries, including possible voicemail. A zero-second entry can trigger a retry. If records cannot be checked, retries stop as a precaution. The app cannot determine whether someone is awake.
- If another call is in progress when a wake-up attempt is due, this morning’s series stops. To suspend all future sessions, tap **Pause**.

## Live routines

Tap the preview in the repeat editor to inspect all attempts. During a routine, the countdown shows the next time and attempt number. Tap the name to see remaining times. **Delay** moves the next attempt later and shifts the remaining attempts that morning. The last attempt must fit before midnight. **Stop retries** keeps the next scheduled morning. The completion card shows the outcome and the next active date when available.

A late attempt can push back the next retry to protect the gap. A wake-up alarm over 90 seconds late ends that session. Open **History** and tap a morning to review the individual results. A dial request alone cannot confirm a connection.

## Other repeats

Choose **Repeat → Repeat**, then pick minutes, hours, days, weeks, months or selected weekdays. Tap the minus and plus controls, or type a value in the middle. The first occurrence counts toward the total. Turn **Limit repeats** off to remove the count limit. If an end date is set, the schedule stops when either condition is reached. The end date is inclusive.

Minute and hour intervals use elapsed time. Day, week and month schedules use the device’s local calendar. Shorter months use their last available day. If a monthly call normally falls on the 31st, check the next date before saving edits in a shorter month. Saving can make the shorter month’s date the new monthly repeat day. Review important schedules after travel or changes to the device clock.

## Advanced controls

| Setting | Behavior |
| --- | --- |
| Extension | Sends digits after two dial pauses. Carrier and automated menu timing can vary. |
| If already on a call | For regular auto calls, skip, notify or snooze for five minutes up to three times. Wake-up calls stop for that morning. |
| Call timer | Select minutes and seconds from dialing. This is a notification only. Hang up in the phone app. |
| Sound and vibration | Choose how reminders alert you. Android notification channel settings and Do Not Disturb still apply. |

## Daily tools

- **Readiness check** in Settings checks alarms and notifications, the selected calling line and optional permissions used by active schedules. Test a reminder before relying on a new setup. Network service and manufacturer battery limits can still affect delivery.
- **Home screen widget** in Settings opens the launcher’s pinning prompt where available. Tap the widget to open schedules. The button pauses the next schedule or stops the rest of an active wake-up routine.
- **Move next only** in a repeating schedule’s menu changes one time on the same date. The following regular occurrence keeps its time. A move cannot cross the next occurrence.
- **Save as template** stores the contact, timing and settings. Open the bookmark or **Settings → Templates** to start a fresh draft. Review the date and line before saving. **Duplicate** also keeps the clock time, weekdays and applicable end date.
- **Advanced options → Time zone** lets the schedule follow your phone or stay tied to a city. Changing this option keeps the time you entered. Check the phone’s local time before saving. Minute and hour intervals use elapsed time.
- **Privacy mode** clears current alerts, hides identifying details in notifications and the widget, and prevents screenshots and Recents previews. It leaves schedules readable inside the app.

## Backup and restore

1. Open **Settings → Backup and restore → Export schedules**. Turn off any schedules you want to leave out, tap **Choose file** and save the JSON file somewhere private.
2. The file includes readable phone numbers, notes, times and repeat settings. It excludes History, templates and SIM identifiers. A running wake-up routine exports its usual start time.
3. On the destination phone choose **Restore schedules** and select the file. Confirm the number of copies. All imported schedules start paused. Existing schedules remain in place, so importing twice creates duplicates.
4. Open each copy and check the recipient, time zone, date, repeat pattern and SIM before saving. Delete the file when you no longer need it.

## Manage your schedules

Tap a schedule to edit it or use its menu to duplicate, pause, resume or delete it. History records actions and errors. **Dial requested** means Android received a call request. It cannot prove anyone answered. Tap a history item to schedule it again. Clear history removes local records and dismisses past notifications. It keeps upcoming schedules.

Under **Settings → Appearance**, choose **Daybreak** for the landscape and floating toolbar or **Classic** for the original layout. Set system, light or dark mode. The two designs remember their own palette choices.

<p align="center">
<img src="docs/screenshots/settings.png" width="30%" alt="Settings">
<img src="docs/screenshots/guide.png" width="30%" alt="In-app guide">
<img src="docs/screenshots/about.png" width="30%" alt="About and GitHub links">
</p>

## Permissions and privacy

[Data storage, retention and deletion](PRIVACY.md) · [Verify the APK](SECURITY.md#verify-the-apk)

| Access | Purpose |
| --- | --- |
| Phone | Automatic dialing, checking whether the phone is busy and selecting a line. Reminders work without this permission. |
| Alarms & reminders | Precise scheduling on Android 12 and later. Upcoming schedules can appear in Android’s next alarm indicator. |
| Notifications and vibration | Reminders, notes, timer alerts and controls to stop retries. |
| Call Log | Optional connection check for automatic wake-up and minute repeats. The app checks outgoing calls near the previous attempt and matches the number. It does not copy call-log records into history. |
| Boot completed | Restores saved schedules after restarting and unlocking the phone. |

This app uses local storage. It does not upload schedules, notes or history. No account or internet permission is required. GitHub links open externally. Your system dialer and carrier can keep their own call records. Clearing app data or uninstalling removes local schedules and history.

## Troubleshooting

- **No alert** — check the app’s notification channels, alarms access and background battery settings. Try the test reminder again. Force-stopped apps need to be reopened.
- **SIM picker appears** — edit the schedule, pick an active line and save. Check it again after changing SIMs.
- **Unexpected stop** — review History, look for a busy call or unavailable call record, and check Call Log access. Some Android installers restrict this permission. Manual stop works without it.
- **Missed time** — the app skips stale alarms instead of dialing a backlog. Reopen it after restoring permissions or restarting the phone.
- **Installing updates** — use the APK from [Releases](https://github.com/w-rakeeb/call-scheduler-android/releases). Android requires the same signing key to update in place. Keep your existing install until you have verified the new APK.

For help, use **Settings → About & GitHub → Report an issue**. Remove identifying details before posting.
