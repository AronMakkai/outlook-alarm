# Outlook Alarm

Android app that plays a loud alarm-volume sound when an Outlook notification arrives.
Personal sideload app (not on Play Store). Styled to match Metro Darts: black, red and gold.

## Open in Android Studio
1. File > New > Project from Version Control > GitHub URL (or Get from VCS).
2. URL: `https://github.com/AronMakkai/outlook-alarm`, then Clone.
3. Let Gradle sync finish, then press Run and choose the Galaxy Z Fold 8.

## Screens
- **Choose alarm apps:** search the installed apps and tick any that should ring the alarm. Outlook is ticked by default. Changes save when you leave the screen.
- **Home:** status, Open Outlook, alarm sound, volume, test, holiday mute, and a Permissions button.
- **Permissions:** notifications (for holiday reminders), Outlook notification access, Do Not Disturb access, battery restrictions, and a Samsung tip.

## Setup on the phone
1. Open **Permissions** and turn on each item.
2. Samsung: Settings > Battery > Background usage limits > Never sleeping apps > add Outlook Alarm. Also turn off "Put unused apps to sleep" for it.
3. Choose an alarm sound, then **Test alarm**.

## Holiday mute
- Pick the last day you want silenced. Alarms stay off until the end of that day, and Outlook notifications still show normally.
- The phone sends a notification showing the mute end date (needs notification permission).
- **Turn alarms back on** clears the mute.

## Notes
- Android doesn't let any app beat battery saver or total silence on its own. The app asks for the exemptions above, and while in total silence it briefly switches to Priority mode for 15 seconds.
- Each alarm sets alarm volume to maximum and keeps ringing until you tap **Stop** or **Snooze 2 min**. It also stops by itself after 2 minutes.
- The ringing notification on the lock screen has the same Snooze and Stop buttons.
- Snooze uses the app's background process, so it works while the app is running (which the notification listener keeps alive).
- A 10-second cooldown stops repeats from one email.
