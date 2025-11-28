package com.example.healtha;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;
import android.widget.TimePicker;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SchActivity extends AppCompatActivity {

    private ChipGroup chipGroupDays;
    private TimePicker timePicker;
    private AutoCompleteTextView activityDropdown;
    private SwitchMaterial switchReminder;
    private MaterialButton btnSaveSchedule, btnResetSchedule;
    private FirebaseDatabase database;
    private FirebaseAuth auth;
    private String mood;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sch);

        mood = getIntent().getStringExtra("mood");

        chipGroupDays = findViewById(R.id.chipGroupDays);
        timePicker = findViewById(R.id.timePicker);
        activityDropdown = findViewById(R.id.activityDropdown);
        switchReminder = findViewById(R.id.switchReminder);
        btnSaveSchedule = findViewById(R.id.btnSaveSchedule);
        btnResetSchedule = findViewById(R.id.btnResetSchedule);

        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance();

        // Populate Dropdown
        String[] activities = {"Yoga", "Meditation", "Exercise", "Walking"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, activities);
        activityDropdown.setAdapter(adapter);

        btnSaveSchedule.setOnClickListener(v -> saveSchedule());

        btnResetSchedule.setOnClickListener(v -> {
            if (auth.getCurrentUser() != null) {
                String email = auth.getCurrentUser().getEmail();
                String sanitizedEmail = email.replace(".", "_");
                database.getReference("health")
                        .child("sch")
                        .child(sanitizedEmail)
                        .child(mood)
                        .removeValue()
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(this, "Schedule reset!", Toast.LENGTH_SHORT).show();
                            clearUI();
                        })
                        .addOnFailureListener(e -> Toast.makeText(this, "Reset failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });

        prefillScheduleIfExists();
    }

    private void saveSchedule() {
        String email = auth.getCurrentUser().getEmail();
        if (email == null) {
            Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
            return;
        }

        String sanitizedEmail = email.replace(".", "_");

        List<String> selectedDays = new ArrayList<>();
        for (int i = 0; i < chipGroupDays.getChildCount(); i++) {
            Chip chip = (Chip) chipGroupDays.getChildAt(i);
            if (chip.isChecked()) selectedDays.add(chip.getText().toString());
        }

        int hour = timePicker.getHour();
        int minute = timePicker.getMinute();
        String time = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);

        String activity = activityDropdown.getText().toString().trim();
        boolean reminder = switchReminder.isChecked();

        if (selectedDays.isEmpty() || activity.isEmpty()) {
            Toast.makeText(this, "Please select days and activity!", Toast.LENGTH_SHORT).show();
            return;
        }

        ScheduleModel model = new ScheduleModel(selectedDays, time, activity, reminder);

        database.getReference("health")
                .child("sch")
                .child(sanitizedEmail)
                .child(mood)
                .setValue(model)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Schedule saved!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void prefillScheduleIfExists() {
        String email = auth.getCurrentUser().getEmail();
        if (email == null) return;

        String sanitizedEmail = email.replace(".", "_");

        database.getReference("health")
                .child("sch")
                .child(sanitizedEmail)
                .child(mood)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        ScheduleModel model = snapshot.getValue(ScheduleModel.class);
                        if (model == null) return;

                        // Set selected days
                        for (int i = 0; i < chipGroupDays.getChildCount(); i++) {
                            Chip chip = (Chip) chipGroupDays.getChildAt(i);
                            chip.setChecked(model.getDays().contains(chip.getText().toString()));
                        }

                        // Set time
                        String[] timeParts = model.getTime().split(":");
                        if (timeParts.length == 2) {
                            int hour = Integer.parseInt(timeParts[0]);
                            int minute = Integer.parseInt(timeParts[1]);
                            timePicker.setHour(hour);
                            timePicker.setMinute(minute);
                        }

                        // Set activity
                        activityDropdown.setText(model.getActivity(), false);

                        // Set reminder switch
                        switchReminder.setChecked(model.isReminder());
                    }
                });
    }

    private void clearUI() {
        // Uncheck all chips
        for (int i = 0; i < chipGroupDays.getChildCount(); i++) {
            Chip chip = (Chip) chipGroupDays.getChildAt(i);
            chip.setChecked(false);
        }

        // Reset time to 00:00
        timePicker.setHour(0);
        timePicker.setMinute(0);

        // Clear dropdown
        activityDropdown.setText("");

        // Reset switch
        switchReminder.setChecked(false);
    }
}
