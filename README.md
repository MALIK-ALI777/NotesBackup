# Notes Backup

MAD practical task — Malik Ali Hassan (70149553), Section W
Mobile Application Development, BS Software Engineering, University of Lahore

A small app that writes your note to a backup file in the background using
WorkManager, and repeats the backup every day.

## How the tasks are done

1. `androidx.work:work-runtime:2.12.0` is added in `app/build.gradle.kts`.
2. `BackupWorker` extends `Worker`. In `doWork()` it reads the saved note and
   writes it to `notes_backup.txt` in the app's internal storage, with the
   date and time at the top of the file.
3. `doWork()` returns `Result.success()` when the file is written, and
   `Result.retry()` if writing throws an `IOException`, so WorkManager tries
   again later. Every path returns a `Result`, and there is no UI code in
   the worker.
4. The **Back up now** button saves the note text and enqueues the backup work.
5. `MainActivity` observes the `WorkInfo` LiveData and shows the current
   state (ENQUEUED, RUNNING, SUCCEEDED...) in a TextView.
6. The daily backup is a `PeriodicWorkRequest` repeating every 1 day,
   enqueued as unique work. The button also enqueues a one-time request so
   tapping it backs up straight away instead of waiting for the daily run.

## How to run

Open the project in Android Studio, let Gradle sync, and run it on an
emulator. Type a note, tap **Back up now**, and watch the status change.
In Android Studio, the Background Task Inspector (App Inspection) shows the
queued and finished backup work.
