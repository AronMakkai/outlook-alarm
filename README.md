# Outlook Alarm

Android app that plays a loud alarm-volume sound when an Outlook notification arrives.
Personal sideload app (not on Play Store).

## Open in Android Studio
1. File > New > Project from Version Control > GitHub URL (or Get from VCS).
2. URL: `https://github.com/AronMakkai/outlook-alarm`, then Clone.
3. Let Gradle sync finish, then press Run and choose the Galaxy Z Fold 8.

## Setup on the phone
1. Tap **Allow notification access** and turn on Outlook Alarm.
2. Tap **Allow Do Not Disturb access** and turn on Outlook Alarm.
3. Tap **Remove battery restrictions** and choose Allow.
4. Samsung: Settings > Battery > Background usage limits > Never sleeping apps > add Outlook Alarm. Also turn off "Put unused apps to sleep" for it.
5. Tap **Choose alarm sound**, pick a tone (or Silent), then **Test alarm** to check.

## Notes
- Android doesn't let any app beat battery saver or total silence on its own. The app asks for the exemptions above, and while it's in total silence the app briefly switches to Priority mode for 15 seconds.
- Each alarm sets alarm volume to maximum and plays for 10 seconds.
- **Mute alarms until a date:** pick the last day you want silenced (e.g. your return date minus one). Alarms stay off until the end of that day, and Outlook notifications still show normally. **Turn alarms back on** clears it.
- A 10-second cooldown stops repeats from one email.
