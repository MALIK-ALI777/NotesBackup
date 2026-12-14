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
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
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

            // Back up right now with a one-time request.
            OneTimeWorkRequest backupNow =
                    new OneTimeWorkRequest.Builder(BackupWorker.class).build();
            workManager.enqueue(backupNow);

            // Also make sure the daily backup is scheduled.
            PeriodicWorkRequest dailyBackup =
                    new PeriodicWorkRequest.Builder(BackupWorker.class, 1, TimeUnit.DAYS)
                            .build();
            workManager.enqueueUniquePeriodicWork(
                    DAILY_BACKUP,
                    ExistingPeriodicWorkPolicy.KEEP,
                    dailyBackup);

            // Show the state of this backup on the screen.
            workManager.getWorkInfoByIdLiveData(backupNow.getId())
                    .observe(this, info -> {
                        if (info != null) {
                            tvStatus.setText("Backup status: " + info.getState());
                        }
                    });
        });
    }
}
