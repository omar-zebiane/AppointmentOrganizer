# Appointment Organizer

An Android app to keep track of personal appointments and service bookings (doctor, dentist, car service, haircut, home repair, meetings...) in one place. It warns you about double bookings, opens directions to the place, reminds you before each appointment, and lets you back up your appointments.

**Download the app:** [latest APK on the Releases page](https://github.com/omar-zebiane/AppointmentOrganizer/releases/latest)
**Demo video (backup for the live demo):** attached to the same [release](https://github.com/omar-zebiane/AppointmentOrganizer/releases/latest)

---

## 1. Project idea and intended users

People book a lot of small appointments: a check-up, a car service, a haircut, a plumber visit. The details usually end up spread across phone calls, messages and calendar notes, so it's easy to forget one or book two things at the same time.

Appointment Organizer keeps all of them in one simple app:

- see what's coming up and what's already done
- get a reminder before each appointment
- get warned when two appointments overlap
- get directions to the place in one tap
- keep the appointments safe when changing phones

**Intended users:** anyone who manages their own or their family's appointments and services (students, working people, parents) and wants something simpler than a full calendar app.

**Out of scope on purpose:** medical records, payments, provider accounts and online booking. The app is a personal organizer, not a booking platform.

## 2. Team members and contribution summary

| Member | Part of the app | Main files |
|---|---|---|
| Member 1 | **Data layer (Room).** Appointment entity, DAO queries, date converter, database and repository. Database version 2 with a migration that keeps existing data. Conflict detection logic and its unit tests. | `data/Appointment.kt`, `AppointmentDao.kt`, `AppDatabase.kt`, `AppointmentRepository.kt`, `Converters.kt`, `ConflictChecker.kt` |
| Member 2 | **Screens and navigation (Compose).** Appointment list with Upcoming/Completed tabs, add/edit form with date and time pickers, month calendar screen, location field with Map/Directions buttons, navigation between screens. | `ui/AppointmentListScreen.kt`, `AppointmentFormScreen.kt`, `CalendarScreen.kt`, `MapsLauncher.kt`, `AppNavigation.kt` |
| Member 3 | **Reminders, backup and release.** WorkManager reminders, notification channel and permission, backup & restore (export/import file and Android auto backup), signed release APK. | `reminder/*`, `data/BackupJson.kt`, `BackupManager.kt`, `ui/BackupScreen.kt`, `res/xml/*` |

All three of us worked on the shared `AppointmentViewModel`, testing on the emulator and this README.

## 3. Main features implemented

**Appointments (MVP)**
- Create and edit appointments with a title, category, date, time, duration, location, notes and status
- **Upcoming** tab (nearest first) and **Completed** tab (completed and cancelled)
- Mark as completed with ✓, delete, and an "Overdue" flag for scheduled appointments that already passed
- Everything is saved in a local Room database and is still there after closing the app or restarting the phone

**Reminders**
- Choose when to be reminded: at the time, 5 min, 15 min, 1 hour or 1 day before, or no reminder
- A notification shows the title, category, time and location. Tapping it opens the app
- A **Test (10 seconds after saving)** option to demo reminders quickly
- Reminders are cancelled or rescheduled when an appointment is edited, completed or deleted

**Calendar and conflict detection**
- Month calendar with a dot on days that have appointments. Tap a day to see its appointments
- "Add on <day>" button to create an appointment on the selected day
- Every appointment has a duration, so the app can tell when two appointments overlap
- The form shows a **Time conflict** warning while you pick the time, the list marks overlapping appointments, and the calendar shows a red dot and a ⚠ icon

**Locations and directions**
- Optional location/address field
- **Map** opens the place in Google Maps and **Directions** opens turn-by-turn directions (Google Maps app, or the browser if it isn't installed)

**Backup and restore**
- **Automatic backup:** Android backs up the database to the phone's Google account and restores it when setting up a new phone
- **Backup file:** export all appointments to a JSON file (you can choose Google Drive, Downloads...) and import it on any phone. Importing skips appointments you already have, so importing twice doesn't create duplicates

**End-to-end example (create an appointment):**
`AppointmentFormScreen` (Compose form) → `AppointmentViewModel.save()` → `AppointmentRepository.save()` → `AppointmentDao.insert()` (Room/SQLite) → the DAO's `Flow` emits the new list → `StateFlow` in the ViewModel → the Upcoming list and calendar update by themselves, and `ReminderScheduler` queues the WorkManager reminder → notification.

## 4. Technologies and Android concepts used

| Concept | Where it's used |
|---|---|
| **Kotlin** | The whole app |
| **Jetpack Compose + Material 3** | All screens: lists, cards, tabs, dropdowns, date and time pickers, dialogs, calendar grid |
| **Navigation Compose** | 4 routes: list, form (`form?id=&date=` with arguments), calendar, backup |
| **ViewModel / MVVM** | `AppointmentViewModel` exposes `StateFlow`s and survives rotation. Screens only talk to the ViewModel |
| **Coroutines and Flow** | Room queries return `Flow`, turned into `StateFlow` with `stateIn`. Saving, deleting and backups run in `viewModelScope` / `Dispatchers.IO` |
| **Room** | Entity, DAO, `TypeConverter` for `LocalDateTime`, singleton database, **migration from version 1 to 2** |
| **WorkManager** | One-time work per appointment with an initial delay, unique work names so edits replace the old reminder |
| **Notifications and permissions** | Notification channel, `POST_NOTIFICATIONS` runtime permission on Android 13+ |
| **Intents** | Opening Google Maps for map and directions |
| **Storage Access Framework** | System file picker to export/import the backup file (no storage permission needed) |
| **Auto Backup** | `data_extraction_rules.xml` / `backup_rules.xml` |
| **Secure release practices** | Release APK signed with our own key. The keystore and passwords are kept out of Git (`keystore.properties` and `*.jks` are in `.gitignore`) |
| **Unit tests (JUnit)** | 15 tests for conflict detection, backup export/import, reminder times and calendar layout |

**Architecture**

```
Compose screens  ──►  AppointmentViewModel  ──►  AppointmentRepository  ──►  AppointmentDao (Room / SQLite)
 (list, form,          (StateFlows, save,          (insert or update,            ▲
  calendar, backup)     delete, backup)             backup manager)               │ Flow updates the UI
        ▲                     │                                                   │
        └──── StateFlow ◄─────┘──►  ReminderScheduler ──► WorkManager ──► ReminderWorker ──► NotificationHelper
```

**Project structure**

```
app/src/main/java/com/example/appointmentorganizer/
├── data/        Appointment, Converters, AppointmentDao, AppDatabase, AppointmentRepository,
│                ConflictChecker, BackupJson, BackupManager
├── ui/          AppointmentListScreen, AppointmentFormScreen, CalendarScreen, BackupScreen,
│                ReminderSection, MapsLauncher, AppNavigation, AppointmentViewModel, DateFormats, theme/
├── reminder/    ReminderScheduler, ReminderWorker, NotificationHelper
└── MainActivity.kt
app/src/test/    ConflictCheckerTest, BackupJsonTest, DateLogicTest
```

## 5. Setup and run instructions

**Option A: install the APK (quickest)**
1. On an Android 8.0+ phone or emulator, download `AppointmentOrganizer-v2.0.apk` from the [Releases page](https://github.com/omar-zebiane/AppointmentOrganizer/releases/latest).
2. Open it and allow installing from this source if Android asks.
   On an emulator you can also drag the APK onto the emulator window.

**Option B: run from Android Studio**

Requirements:
- **Android Studio Quail (2026.1)** or newer (the JDK comes with it)
- **Android SDK Platform 37** (Android Studio offers to install it during sync)
- An emulator or phone with **Android 8.0 (API 26)** or newer

Steps:
1. Clone the repository: `git clone https://github.com/omar-zebiane/AppointmentOrganizer.git`
   (or **Code → Download ZIP** on GitHub and unzip it).
2. In Android Studio, **File → Open** and select the `AppointmentOrganizer` folder (the one with `settings.gradle.kts`).
3. Wait for **Gradle sync** to finish. The first time it downloads the libraries, which can take a few minutes.
4. Pick a device at the top and press **Run ▶**.
5. When the app asks to send notifications, tap **Allow**. Reminders won't show otherwise.

**Run the unit tests:** right-click `app/src/test` → **Run 'Tests in ...'**, or from a terminal: `./gradlew testDebugUnitTest`

**Release build:** `./gradlew assembleRelease` makes a signed APK only if a `keystore.properties` file is present (it isn't in the repo on purpose). Without it, use the debug build or the APK from Releases.

### Quick demo script

1. Tap **+**. Type a title, pick a category, date and time, a duration and a location.
2. In **Reminder**, choose **Test (10 seconds after saving)** and tap **Create appointment**. It appears in **Upcoming** and a notification shows about 10 seconds later.
3. Add a second appointment at the same time. The form shows **Time conflict**, and both cards say "Overlaps with another appointment".
4. Tap the calendar icon at the top. The day has a red dot. Tap another day, then **Add on <day>**.
5. On a card with a location, tap **Directions** to open Google Maps.
6. Tap ✓ to complete an appointment. It moves to **Completed**.
7. **⋮ → Backup & restore → Export backup file**, delete an appointment, then **Import backup file** to get it back.

## 6. Known limitations and future improvements

**Known limitations**
- **No user accounts or live sync between two phones.** Appointments move between phones through Android's automatic backup or the backup file, not through a sign-in. Automatic backup only works if Google backup is turned on for the phone, and Android decides when it runs (about once a day).
- **The map opens in Google Maps** instead of inside the app. That way we didn't need a Google Maps API key.
- **Reminders can be a few minutes late.** WorkManager respects battery saving (Doze), so it's not an exact alarm.
- **Conflicts are only warnings.** You can still save overlapping appointments on purpose.
- Only a **month** calendar view (no week view yet), and no recurring appointments.
- Times are saved in the phone's time zone, so travelling to another time zone shifts them.
- Tested on the Android emulator (API 35). Not yet tested on many real phones.

**Future improvements**
- Sign-in and real-time sync across devices (e.g. Firebase Authentication + Cloud Firestore)
- Map shown inside the app with the Google Maps SDK, and travel time to the appointment
- Week view and recurring appointments (every week, every 6 months...)
- Search and filter by category or status
- Snooze / "remind me again" from the notification
- Suggest a free time when there's a conflict
- Home screen widget with the next appointment
- UI tests with Compose testing and more testing on real phones
