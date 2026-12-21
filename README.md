# Outlook Alarm

Android app that plays a loud alarm-volume sound when an Outlook notification arrives.
Personal sideload app (not on Play Store).

## Open in Android Studio
1. File > New > Project from Version Control > GitHub URL (or Get from VCS).
2. URL: `https://github.com/AronMakkai/outlook-alarm`, then Clone.
3. Let Gradle sync finish, then press Run and choose the Galaxy Z Fold 8.

## On the phone
1. Enable developer options and USB debugging.
2. Open the app and tap **Open notification access**, then turn on **Outlook Alarm**.
3. Set the app's battery use to Unrestricted.

## Narrowing to new mail
Check Logcat (filter `OutlookAlarm`) for the Outlook channel IDs, then filter in `OutlookAlarmService.onNotificationPosted`.
