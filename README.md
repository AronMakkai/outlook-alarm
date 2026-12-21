# Outlook Alarm

Android app that plays a loud alarm-volume sound when an Outlook notification arrives.
Personal sideload app (not on Play Store).

## Setup
1. In Android Studio: New Project > Empty Views Activity, Kotlin, package `com.example.outlookalarm`, Min SDK 26.
2. Copy `app/src/main/java/com/example/outlookalarm/OutlookAlarmService.kt` into the project's package folder.
3. Add the `<service>` block from `app/src/main/AndroidManifest.service-snippet.xml` inside `<application>`.
4. Run on the phone, then enable it under Settings > Notifications > Device and app notifications > Notification access.
5. Set the app's battery use to Unrestricted.

## Narrowing to new mail
Check Logcat (filter `OutlookAlarm`) for the Outlook channel IDs, then filter in `onNotificationPosted`.
