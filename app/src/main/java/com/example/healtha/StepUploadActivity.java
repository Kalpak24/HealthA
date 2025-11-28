package com.example.healtha;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class StepUploadActivity extends AppCompatActivity {

    TextView tvKeyDisplay;
    EditText etStepInput;
    MaterialButton btnUploadStep;
    RecyclerView recyclerViewSteps;

    private String mood;
    private String ukey;

    private List<String> stepList = new ArrayList<>();
    private List<String> stepKeys = new ArrayList<>();
    private StepAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_step_upload);

        tvKeyDisplay = findViewById(R.id.tvKeyDisplay);
        etStepInput = findViewById(R.id.etStepInput);
        btnUploadStep = findViewById(R.id.btnUploadStep);
        recyclerViewSteps = findViewById(R.id.recyclerViewSteps);

        mood = getSharedPreferences("health_prefs", MODE_PRIVATE)
                .getString("selected_mood", null);
        ukey = getIntent().getStringExtra("ukey");

        if (ukey != null && mood != null) {
            tvKeyDisplay.setText("Exercise Key: " + ukey);
        } else {
            Toast.makeText(this, "Missing key or mood", Toast.LENGTH_SHORT).show();
            return;
        }

        adapter = new StepAdapter(stepList, stepKeys, mood, ukey);
        recyclerViewSteps.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewSteps.setAdapter(adapter);

        DatabaseReference stepsRef = FirebaseDatabase.getInstance()
                .getReference("health")
                .child("exe")
                .child(mood)
                .child(ukey)
                .child("steps");

        // Upload new step
        btnUploadStep.setOnClickListener(v -> {
            String stepText = etStepInput.getText().toString().trim();
            if (stepText.isEmpty()) {
                Toast.makeText(this, "Please enter a step", Toast.LENGTH_SHORT).show();
                return;
            }

            stepsRef.push().setValue(stepText)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Step uploaded", Toast.LENGTH_SHORT).show();
                        etStepInput.setText("");
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

        // Load steps
        stepsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                stepList.clear();
                stepKeys.clear();
                for (DataSnapshot stepSnap : snapshot.getChildren()) {
                    stepList.add(stepSnap.getValue(String.class));
                    stepKeys.add(stepSnap.getKey());
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(StepUploadActivity.this, "Failed to load steps", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
