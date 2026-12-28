# Call Scheduler guide

[Download the APK](https://github.com/w-rakeeb/call-scheduler-android/releases/latest/download/Call-Scheduler.apk) · [Project home](README.md) · [Interactive tour](https://call-scheduler-android.vercel.app/#tour) · [Support](SUPPORT.md)

[Run now](#run-now) · [Schedule](#schedule-a-call-or-reminder) · [Call retries](#call-retries) · [Other repeats](#other-repeats) · [Daily tools](#daily-tools) · [Backups](#backup-and-restore) · [Permissions](#permissions-and-privacy)

## First run

Install the [official release](https://github.com/w-rakeeb/call-scheduler-android/releases/latest). Open **Settings** and allow **Notifications** and **Alarms & reminders**. For automatic calling, allow **Phone** and choose a line. You can leave **Call Log** off unless you use Stop on connection.

Open **Settings → Test alarms**. **One reminder** fires after 15 seconds. **Test repeat** adds a second notification a minute after the first. Neither test places a call. For the repeat test, try **Stop retries** after the first notification.

## Keypad and call list

Tap the nine dots at the top of **Calls**. Enter a phone number or use the contact icon to open the Android picker. Use **+** for an international prefix. Tap backspace to delete a digit or hold it to clear the number.

- **Schedule** opens a draft. Choose a time, line and call behavior, then save.
- **Call now** on a voice-capable phone opens a review before dialing. Check the number and SIM. Use the system phone app for emergency or service numbers.
- In the **Dial** layout, the first active schedule shows its contact, time, note and actions together. Tap **Edit** to change it. The menu beside a later contact includes **Pause**, **Duplicate** and **Save as template**.
- If you used Wake-up in 1.4, your saved schedules are still there. Open **Repeat → Retries** to edit the same attempt limit, gaps and days.

## Run now

Open the editor, a saved schedule’s **⋯** menu, or a **History** entry. Tap **Run now**.

- **Reminder** posts one notification immediately. Use its actions to call or snooze for five minutes.
- **Auto call** shows the number and line. Choose a SIM if prompted, then tap **Call now** to dial once. Cancel to leave the phone idle. Usual carrier rates apply.
- In the editor, Run now uses the current number, note and settings, including unsaved changes. It leaves the draft open. Use **Schedule call**, **Set reminder** or **Save changes** separately to save it.
- For the first attempt of an enabled retry series due within 30 minutes on the same day, a matching number, extension and mode bring up a choice. **Call once** or **Send once** leaves the routine intact. **Count as first try** replaces its first attempt once Android accepts the dial request or reminder. This choice returns you to the schedule.
- For example, at **2:28 PM**, counting a 2:30 PM first try keeps the next attempt at **2:32 PM**. A rejected request leaves the original attempt in place. [See the choices](docs/screenshots/early.png).
- History shows the result of the request. A dial request does not confirm that someone answered.

## Schedule a call or reminder

1. Choose a quick action on the Dial home screen. If schedules already exist, tap **+**. In Classic, use **Schedule call**.
2. Tap the time and date. Enter a phone number or choose a contact. A title is optional. The app accepts 5–15 digits and an optional leading plus sign. Service codes and emergency numbers are excluded from automatic calling.
3. Choose **Auto call** to dial automatically or **Reminder** to decide later. Notifications can be snoozed for five minutes. Your Android version, dialer and permissions determine which dialing action appears.
4. For unattended calling, select a specific SIM, especially if your phone normally asks you to choose. Speakerphone requests the loudspeaker when dialing. Headsets and phone software can override that request.
5. Tap **Repeat** or **Retries** to change the pattern. Review the preview and tap **Apply repeat**. Back discards edits to the pattern.
6. Add an optional note, then save. Review the confirmation for repeating automatic calls. Carrier charges can apply to each attempt.

## Call retries

Choose **Repeat → Retries**. Set the first time in the editor. The initial preset allows five attempts with a two-minute gap. Adjust both before saving. Choose **Just once**, **Mon–Fri**, **Every day**, or tap weekday initials individually. The selected weekdays use the same start time and get a fresh attempt count each day.

| Attempt | Fixed, two minutes | Growing |
| --- | --- | --- |
| 1 | 2:30 PM | 2:30 PM |
| 2 | 2:32 PM | 2:32 PM |
| 3 | 2:34 PM | 2:35 PM |
| 4 | 2:36 PM | 2:40 PM |
| 5 | 2:38 PM | 2:50 PM |

Growing gaps are 2, 3, 5, then 10 minutes. Later gaps stay at 10 minutes. A series supports 2–30 total attempts and must finish before midnight. Use repeated calls only with permission from the person receiving them.

- **Exceptions** appears after selecting recurring dates. Tap + to exclude a date. Tap an excluded date to restore it.
- **Skip next session** skips one upcoming session from the home screen.
- **Stop retries** on the schedule or notification cancels the rest of the current session. Future dates stay scheduled. A call in progress continues.
- **Stop on connection** checks the previous outgoing call before retrying. A positive logged duration stops retries, including possible voicemail. A zero-second entry can trigger a retry. If records cannot be checked, retries stop as a precaution. The app cannot tell who picked up.
- If another call is in progress when a retry is due, this session’s series stops. To suspend all future sessions, tap **Pause**.

## Live routines

Tap the preview in the repeat editor to inspect all attempts. During a routine, the countdown shows the next time and attempt number. Tap the name to see remaining times. **Delay** moves the next attempt later and shifts the remaining attempts that day. The last attempt must fit before midnight. **Stop retries** keeps the next scheduled date. The completion card shows the outcome and the next active date when available.

A late attempt can push back the next retry to protect the gap. A scheduled retry over 90 seconds late ends that session. Open **History** and tap a session to review the individual results. A dial request alone cannot confirm a connection.

## Other repeats

Choose **Repeat → Repeat**, then pick minutes, hours, days, weeks, months or selected weekdays. Tap the minus and plus controls, or type a value in the middle. The first occurrence counts toward the total. Turn **Limit repeats** off to remove the count limit. If an end date is set, the schedule stops when either condition is reached. The end date is inclusive.

Minute and hour intervals use elapsed time. Day, week and month schedules use the device’s local calendar. Shorter months use their last available day. If a monthly call normally falls on the 31st, check the next date before saving edits in a shorter month. Saving can make the shorter month’s date the new monthly repeat day. Review important schedules after travel or changes to the device clock.

## Advanced controls

| Setting | Behavior |
| --- | --- |
| Extension | Sends digits after two dial pauses. Carrier and automated menu timing can vary. |
| If already on a call | For regular auto calls, skip, notify or snooze for five minutes up to three times. A retry series stops for the day. |
| Call timer | Select minutes and seconds from dialing. This is a notification only. Hang up in the phone app. |
| Sound and vibration | Choose how reminders alert you. Android notification channel settings and Do Not Disturb still apply. |

## Daily tools

### Planner and callbacks

Open the calendar beside the keypad. Tap a date in **Month** or **Week** and choose **Schedule**. Dots indicate planned calls or reminders. **Upcoming** lists the next 31 calendar days, including planned retry attempts, in phone time. Opening an occurrence opens its schedule. Use **Move next only** to change the next occurrence independently.

**Missed calls** shows up to 20 distinct dialable numbers from the past week when Android allows Call Log access. Pick a number to create a reminder draft. Confirm the number and time before saving. **Statistics** counts attempts, reminders, retries and errors from the last 30 days within the 250 most recent saved events. Retries also contribute to call or reminder counts.

Choose **Save contact defaults** from the menu on a saved schedule. It remembers the call type, SIM, speaker and retry pattern. Start the next draft from a favorite or profile. A missed call always starts as a reminder. Use **Clear contact defaults** in the profile to reset preferences.

### Quiet hours and app lock

In **Settings → Quiet hours**, choose start and end times on the phone clock. The interval can cross midnight. Scheduled automatic calls in this window are skipped. An active retry series stops for the day. There is no catch-up call. Manual calls and reminders are unaffected.

Enable **App lock** in Settings. Unlock with an eligible biometric or your device screen lock. Older Android devices use the screen lock. Locking hides details on notifications and widgets, restricts their actions and blocks screenshots. Scheduled calls still run in the background. Turn off app lock before removing the device screen lock.

**About & GitHub → Check for updates → Check GitHub** checks the stable release. If a newer version is available, open its release page and install the APK over your existing official copy.


### Favorites and profiles

Open a schedule’s **⋯ → Contact profile → Add to favorites**. You can also open **Settings → Favorites** to find a number from your schedules or history. Profiles group records by the saved number. A number with and without a country code may appear separately.

- Tap a favorite to start a fresh schedule. The name and number are filled in. Check the time, call type and line before saving.
- Hold a favorite to open the profile, see its scheduled calls and review up to three recent events. **Manage** opens the list without a long press.
- **Choose photo** saves a small copy on this phone. Removing the favorite also removes its photo. Schedules and history stay in place.

### Shortcuts and conflicts

Tap **+10 min** or **+30 min** to jump ahead from the current clock minute. **Tonight** selects 8 PM if still available. **Tomorrow** selects 9 AM the next day. These times use the schedule’s time zone. You can still adjust the date or clock before saving.

When you save or resume an automatic call, a warning highlights another automatic call planned within five minutes in the first 31 days from the proposed start. Planned retries count. Cancel to adjust the time or choose **Keep both**. Calls can run long, so different start minutes can still overlap. Busy-call handling applies when a call is due.

### Taking a break

Swipe right on a schedule to pause or resume it, or left for the menu. The same actions are available from **⋯**. Tap **Undo** within eight seconds after pausing or deleting. If the previous time has passed, the recovered schedule stays paused for review.

Choose **Pause until** for a recurring schedule. Pick the first day you’re available. For example, a weekday call paused until Saturday resumes on Monday. Check the actual date and time before confirming. Skipped dates do not consume attempts. Choose **End pause early** to return to the next regular time. Single calls and one-day retry sessions have no later date to resume on.

### Other tools

- **Readiness check** in Settings checks alarms and notifications, the selected calling line and optional permissions used by active schedules. Test a reminder before relying on a new setup. Network service and manufacturer battery limits can still affect delivery.
- **Home screen widget** in Settings opens the launcher’s pinning prompt where available. Tap the widget to open schedules or **+** to draft a reminder. Resize it vertically to see the following schedule. The button pauses the next schedule or stops the rest of an active retry series.
- **Move next only** in a repeating schedule’s menu changes one time on the same date. The following regular occurrence keeps its time. A move cannot cross the next occurrence.
- **Save as template** stores the contact, timing and settings. Open **Templates** in the call list or **Settings → Templates** to start a fresh draft. Review the date and line before saving. **Duplicate** also keeps the clock time, weekdays and applicable end date.
- **Advanced options → Time zone** lets the schedule follow your phone or stay tied to a city. Changing this option keeps the time you entered. Check the phone’s local time before saving. Minute and hour intervals use elapsed time.
- **Privacy mode** clears current alerts, hides identifying details in notifications and the widget, and prevents screenshots and Recents previews. It leaves schedules readable inside the app.

## Backup and restore

1. Open **Settings → Backup and restore → Export schedules**. Uncheck any schedules you want to leave out. Turn on **Templates** or **History** only if you want to include all entries in that category.
2. Choose a private location. Password protection is on by default. Choose a file location and enter a password of at least 10 characters twice. Save the password separately. To restore a .csb file, enter the same password. If protection is disabled, the JSON file exposes phone numbers, notes, timing and activity. SIM identifiers, favorites and photos stay on the original phone. A running retry series exports its usual start time.
3. Choose **Restore schedules** on the destination phone. Review how many entries will be added or skipped. Existing schedules and templates are preserved. Matching schedules, template names and history events are skipped. History keeps the newest 250 entries. Schedule-only backups from earlier releases also work.
4. New schedules start paused. Open each copy and check the recipient, time zone, date, repeat pattern and SIM before saving. Delete the file when you no longer need it.

## Manage your schedules

Tap a schedule to edit it or use its menu to duplicate, pause, resume or delete it. History records actions and errors. **Dial requested** means Android received a call request. It cannot prove anyone answered. Tap a history item to schedule it again. Clear history removes local records and dismisses past notifications. It keeps upcoming schedules.

Tap the gear at the top of the call list and open **Appearance**. Choose **Dial** for a contact-first call list with a bottom toolbar or **Classic** for the original layout. Select **System** to follow Android, or choose **Light** or **Dark**.

**Apricot** is the default when you haven’t picked a palette. Each layout remembers its own selection. If you chose Mint or another palette before updating, tap **Apricot** at the top of the list to try the signature theme.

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
| Call Log | Optional missed-call picker and connection check for automatic retries and minute repeats. The app checks outgoing calls near the previous attempt and matches the number. It does not copy call-log records into history. |
| Boot completed | Restores saved schedules after restarting and unlocking the phone. |

This app uses local storage. It does not upload schedules, notes or history. No account is required. Internet access is used only for the update check. GitHub links open externally. Your system dialer and carrier can keep their own call records. Clearing app data or uninstalling removes local schedules and history.

## Troubleshooting

- **No alert** — check the app’s notification channels, alarms access and background battery settings. Try the test reminder again. Force-stopped apps need to be reopened.
- **SIM picker appears** — edit the schedule, pick an active line and save. Check it again after changing SIMs.
- **Unexpected stop** — review History, look for a busy call or unavailable call record, and check Call Log access. Some Android installers restrict this permission. Manual stop works without it.
- **Missed time** — the app skips stale alarms instead of dialing a backlog. Reopen it after restoring permissions or restarting the phone.
- **Installing updates** — use the APK from [Releases](https://github.com/w-rakeeb/call-scheduler-android/releases). Android requires the same signing key to update in place. Keep your existing install until you have verified the new APK.

For help, use **Settings → About & GitHub → Report an issue**. Remove identifying details before posting.
