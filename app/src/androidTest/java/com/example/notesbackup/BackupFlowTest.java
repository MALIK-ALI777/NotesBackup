package com.example.notesbackup;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

// Runs the real app on an emulator: types a note, taps "Back up now",
// then checks the status becomes SUCCEEDED and the backup file exists.
@RunWith(AndroidJUnit4.class)
public class BackupFlowTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void backupButtonWritesFileAndShowsSucceeded() throws Exception {
        onView(withId(R.id.etNote))
                .perform(typeText("MAD practical note"), closeSoftKeyboard());
        onView(withId(R.id.btnBackupNow)).perform(click());

        // WorkManager runs in the background, give it time to finish.
        boolean succeeded = false;
        for (int i = 0; i < 30; i++) {
            Thread.sleep(1000);
            try {
                onView(withId(R.id.tvStatus))
                        .check(matches(withText(containsString("SUCCEEDED"))));
                succeeded = true;
                break;
            } catch (AssertionError | RuntimeException e) {
                // Not finished yet, keep waiting.
            }
        }
        if (!succeeded) {
            fail("Backup status never became SUCCEEDED");
        }

        Context context = ApplicationProvider.getApplicationContext();
        File backup = new File(context.getFilesDir(), "notes_backup.txt");
        assertTrue("notes_backup.txt should exist", backup.exists());

        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(backup))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append('\n');
            }
        }
        assertTrue("backup file should contain the note",
                content.toString().contains("MAD practical note"));
    }
}
