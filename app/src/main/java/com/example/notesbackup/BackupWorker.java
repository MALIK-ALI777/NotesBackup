package com.example.notesbackup;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Background worker that saves the note into a text file.
// It runs on its own thread, so no UI code is allowed in here.
public class BackupWorker extends Worker {

    public BackupWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        SharedPreferences prefs = getApplicationContext()
                .getSharedPreferences("my_notes", Context.MODE_PRIVATE);
        String note = prefs.getString("note_text", "");

        String time = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                .format(new Date());
        String fileText = "Notes backup - " + time + "\n\n" + note;

        try (FileOutputStream out = getApplicationContext()
                .openFileOutput("notes_backup.txt", Context.MODE_PRIVATE)) {
            out.write(fileText.getBytes(StandardCharsets.UTF_8));
            return Result.success();
        } catch (IOException e) {
            // Writing failed, ask WorkManager to try again later.
            return Result.retry();
        }
    }
}
