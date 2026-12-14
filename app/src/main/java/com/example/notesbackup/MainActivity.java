package com.example.notesbackup;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private static final String DAILY_BACKUP = "notes_daily_backup";

    private EditText etNote;
    private TextView tvStatus;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etNote = findViewById(R.id.etNote);
        tvStatus = findViewById(R.id.tvStatus);
        Button btnBackupNow = findViewById(R.id.btnBackupNow);

        prefs = getSharedPreferences("my_notes", MODE_PRIVATE);
        etNote.setText(prefs.getString("note_text", ""));

        WorkManager workManager = WorkManager.getInstance(this);

        btnBackupNow.setOnClickListener(v -> {
            // Save the note first, the worker reads it from here.
            prefs.edit().putString("note_text", etNote.getText().toString()).apply();

            // Daily backup. CANCEL_AND_REENQUEUE restarts the schedule,
            // so the backup also runs right now when the button is tapped.
            PeriodicWorkRequest dailyBackup =
                    new PeriodicWorkRequest.Builder(BackupWorker.class, 1, TimeUnit.DAYS)
                            .build();
            workManager.enqueueUniquePeriodicWork(
                    DAILY_BACKUP,
                    ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                    dailyBackup);
        });

        // Show the current state of the backup work on the screen.
        workManager.getWorkInfosForUniqueWorkLiveData(DAILY_BACKUP)
                .observe(this, workInfos -> {
                    if (workInfos == null || workInfos.isEmpty()) {
                        tvStatus.setText("Backup status: not started yet");
                        return;
                    }
                    WorkInfo info = workInfos.get(0);
                    tvStatus.setText("Backup status: " + info.getState());
                });
    }
}
