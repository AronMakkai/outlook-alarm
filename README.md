# Notification Alarm

Android app that plays a loud alarm when notifications arrive from the apps you choose (Outlook by default).
Personal sideload app (not on Play Store). Styled to match Metro Darts: black, red and gold.

## Open in Android Studio
1. File > New > Project from Version Control > GitHub URL (or Get from VCS).
2. URL: `https://github.com/AronMakkai/outlook-alarm`, then Clone.
3. Let Gradle sync finish, then press Run.

## Home screen
- **Stop / Snooze 2 min:** control the ringing alarm.
- **Open apps:** one button per app that rings the alarm.
- **Holiday mute:** pick a date to silence alarms until the end of that day. The phone sends a notification showing the date.
- **Choose alarm apps:** search installed apps and tick the ones that should ring the alarm. Outlook is ticked by default.
- **Settings:** Test alarm (plays the default sound), alarm volume, Permissions, and a simulated notification for testing.
- **Alarm sounds:** every alarm app and its sound. Tap a row to change that app's sound.

## Setup on the phone
1. Open **Permissions** and turn on each item.
2. Samsung: Settings > Battery > Background usage limits > Never sleeping apps > add Notification Alarm. Also turn off "Put unused apps to sleep" for it.

## Notes
- Each alarm keeps ringing until you tap **Stop** or **Snooze 2 min**. It also stops by itself after 2 minutes.
- Each alarm sets alarm volume to maximum.
- A 10-second cooldown stops repeats from one email.
- Android doesn't let any app beat battery saver or total silence on its own. The app asks for the exemptions in Permissions and, in total silence, briefly switches to Priority mode for 15 seconds.
