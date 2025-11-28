package com.example.healtha;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class StepsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ExerciseAdapter adapter;
    private List<ExerciseModel> exerciseList;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_steps);

        recyclerView = findViewById(R.id.recyclerViewSteps);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        exerciseList = new ArrayList<>();
        adapter = new ExerciseAdapter(exerciseList);
        recyclerView.setAdapter(adapter);

        // Get the mood from the intent
        String mood = getIntent().getStringExtra("mood");
        if (mood == null) {
            Toast.makeText(this, "Mood not passed!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Firebase reference: health/exe/{mood}
        databaseReference = FirebaseDatabase.getInstance().getReference("health").child("exe").child(mood);

        loadExercises();
    }

    private void loadExercises() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                exerciseList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    ExerciseModel model = data.getValue(ExerciseModel.class);
                    if (model != null) {
                        model.setKey(data.getKey()); // 🔑 Set unique key
                        exerciseList.add(model);
                    }
                }
                adapter.notifyDataSetChanged(); // 🔁 Notify adapter of data change
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(StepsActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
