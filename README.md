# Appointment Organizer

An Android app to keep track of appointments and service bookings (doctor, dentist, car service, haircut, home repair...) in one place, with a reminder before each one.

**Who it's for:** people who need to keep track of upcoming appointments, service bookings and follow-ups. Usually those details end up spread across calls, messages and calendar notes.

## Feature shown for the progress evaluation

**Create an appointment → see it in the Upcoming list → set up a reminder.**

- Add an appointment with a title, category, date, time and notes
- It shows up in the **Upcoming** tab (nearest first)
- Choose when to be reminded (at the time, 5 min, 15 min, 1 hour or 1 day before), and a notification appears

Also working: editing, marking as completed (moves to the **Completed** tab), deleting, and saving everything locally so it's still there after closing the app.

## Requirements

- **Android Studio Quail (2026.1)** or newer. The JDK comes with Android Studio.
- **Android SDK Platform 37**. Android Studio will offer to install it during sync if it's missing.
- An emulator or phone running **Android 8.0 (API 26)** or newer

## How to run

1. Clone this repository, or download it from GitHub (**Code → Download ZIP**) and unzip it.
2. In Android Studio, go to **File → Open** and select the `AppointmentOrganizer` folder (the one with `settings.gradle.kts` in it).
3. Wait for **Gradle sync** to finish. The first time it downloads the libraries, which can take a few minutes.
4. Pick a device at the top (an emulator from Device Manager, or a phone with USB debugging on).
5. Press **Run ▶**.
6. When the app asks to send notifications, tap **Allow**. Reminders won't show otherwise.

## How to try the feature

1. Tap **+** to add an appointment.
2. Type a title (e.g. "Car oil change") and pick a category, date and time.
3. In **Reminder**, choose **Test (10 seconds after saving)**.
4. Tap **Create appointment**. It appears in the **Upcoming** tab.
5. Wait about 10 seconds and the reminder notification appears.

To edit an appointment, tap its card. To mark it as done, tap ✓ and it moves to **Completed**.

> WorkManager can be a few seconds late. That's normal, because Android groups background work together.

## Built with

Kotlin, Jetpack Compose, Material 3, Navigation Compose, Room (local database), WorkManager (reminders)

## Project structure

```
app/src/main/java/com/example/appointmentorganizer/
├── data/        Room database: Appointment, Converters, AppointmentDao, AppDatabase, AppointmentRepository
├── ui/          Screens: list, add/edit form, reminder options, navigation, ViewModel
├── reminder/    ReminderScheduler, ReminderWorker, NotificationHelper
└── MainActivity.kt
```

## Team

| Member | Part |
|---|---|
| Member 1 | Local storage (Room) |
| Member 2 | Screens and navigation (Compose) |
| Member 3 | Reminders (WorkManager and notifications) |

## Next steps

- Search and filter appointments by category
- Group appointments by week or month
- Snooze or "remind me again" from the notification
- More testing on real phones

Not included on purpose: medical records, payments, login, online booking.
