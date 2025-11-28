package com.example.healtha;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import android.text.TextUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class YogaActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri imageUri;
    private RecyclerView recyclerView;
    private List<ExerciseModel> exerciseList = new ArrayList<>();
    private ExerciseDelAdapter adapter;

    private TextView tvMood, tvQuote;
    private EditText etExerciseName, etDescription, etTime;
    private ImageView imgExercise;
    private MaterialButton btnUpload;

    private ProgressDialog progressDialog;
    private String mood;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_yoga);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        tvMood = findViewById(R.id.tvMood);
        tvQuote = findViewById(R.id.tvQuote);
        etExerciseName = findViewById(R.id.etExerciseName);
        etDescription = findViewById(R.id.etDescription);
        etTime = findViewById(R.id.etTime);
        imgExercise = findViewById(R.id.imgExercise);
        btnUpload = findViewById(R.id.btnUploadExercise);

        // Get intent data
        Intent intent = getIntent();
        mood = intent.getStringExtra("mood");
        String quote = intent.getStringExtra("quote");

        tvMood.setText("Mood: " + mood);
        tvQuote.setText("Quote: " + quote);

        imgExercise.setOnClickListener(v -> {
            Intent pickIntent = new Intent(Intent.ACTION_PICK);
            pickIntent.setType("image/*");
            startActivityForResult(pickIntent, PICK_IMAGE_REQUEST);
        });

        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Uploading Exercise...");
        progressDialog.setCancelable(false);

        recyclerView = findViewById(R.id.recyclerViewExercises);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExerciseDelAdapter(this, exerciseList, mood);
        recyclerView.setAdapter(adapter);

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("health/exe/" + mood);
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                exerciseList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    ExerciseModel model = snap.getValue(ExerciseModel.class);
                    if (model != null) {
                        model.setKey(snap.getKey()); // ✅ Correct setter
                        exerciseList.add(model);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(YogaActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });

        btnUpload.setOnClickListener(v -> uploadExercise());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            imgExercise.setImageURI(imageUri);
        }
    }

    private void uploadExercise() {
        String name = etExerciseName.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String time = etTime.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(desc) || TextUtils.isEmpty(time) || imageUri == null) {
            Toast.makeText(this, "All fields & image are required", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.show();

        StorageReference storageRef = FirebaseStorage.getInstance().getReference("exercise_images")
                .child(System.currentTimeMillis() + ".jpg");

        storageRef.putFile(imageUri).addOnSuccessListener(taskSnapshot -> {
            storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                String imageUrl = uri.toString();

                HashMap<String, String> data = new HashMap<>();
                data.put("name", name);
                data.put("description", desc);
                data.put("time", time + " min");
                data.put("image", imageUrl);

                DatabaseReference ref = FirebaseDatabase.getInstance()
                        .getReference("health/exe/" + mood);

                ref.push().setValue(data).addOnSuccessListener(unused -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Exercise uploaded", Toast.LENGTH_SHORT).show();
                    etExerciseName.setText("");
                    etDescription.setText("");
                    etTime.setText("");
                    imgExercise.setImageResource(R.drawable.ic_launcher_background);
                }).addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });

            });
        }).addOnFailureListener(e -> {
            progressDialog.dismiss();
            Toast.makeText(this, "Image upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
