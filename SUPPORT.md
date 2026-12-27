# Help with Call Scheduler

[Project home](README.md) · [Full guide](GUIDE.md) · [Downloads](https://github.com/w-rakeeb/call-scheduler-android/releases/latest) · [Privacy](PRIVACY.md)

## Check delivery first

Open **Settings → Test alarms → One reminder**. Keep notifications enabled and wait 15 seconds. No call is placed. To check repeat delivery, use **Test repeat** and allow a minute after the first alert for the second one.

| Symptom | What to check |
| --- | --- |
| The test never arrived | Start with **Settings → Readiness check**. Review Notifications and Alarms & reminders. Check individual notification channels and background restrictions. Reopen the app if it was force-stopped. |
| A reminder arrived silently | Check the reminder’s sound and vibration settings, its Android notification channel and Do Not Disturb. |
| Android asks which SIM to use | Edit the schedule and choose an active line under **SIM card**. Recheck it after a SIM change. |
| History says “Dial requested” | Android received the request. The entry does not prove the call connected. Check the system dialer if needed. |
| A retry series ended early | Check History for an active call, a missed time or an unavailable call record. When **Stop on connection** is on, voicemail or a missing call record can stop retries. |
| Run now worked but the original call is still due | A single run keeps the scheduled time. Within 30 minutes of a matching retry series, choose **Count as first try** to replace its first attempt. Pause the saved schedule separately or use **Stop retries** for the active retry session. |
| A call moved after a trip or a short month | Review the next date and time before saving. Check the local time zone, especially after travel. [Calendar behavior](GUIDE.md#other-repeats). |
| An update won’t install | Use the [official signed APK](https://github.com/w-rakeeb/call-scheduler-android/releases/latest/download/Call-Scheduler.apk). Keep the existing installation until you have [checked the package](SECURITY.md). |

## Still need help?

[Search existing issues](https://github.com/w-rakeeb/call-scheduler-android/issues) or [open a report](https://github.com/w-rakeeb/call-scheduler-android/issues/new/choose). In the app, use **Settings → About & GitHub → Report an issue**.

For a missing restore entry, check the skipped count, existing template names and the 250-event History limit. For a paused schedule, open its menu and check the next eligible date.

Include the app version, Android version, device model, type of schedule, expected outcome and the result of the test reminder. For timing problems, include a sample time and time zone. **Never post exported schedules, real phone numbers, contact names, call logs, private notes or unredacted screenshots.**

For sensitive reports, see [security and safe reporting](SECURITY.md#report-a-security-concern).
