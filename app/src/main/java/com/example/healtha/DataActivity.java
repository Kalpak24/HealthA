package com.example.healtha;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class DataActivity extends AppCompatActivity {

    EditText etMood, etQuote;
    MaterialButton btnUpload;
    ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_data);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        etMood = findViewById(R.id.etMood);
        etQuote = findViewById(R.id.etQuote);
        btnUpload = findViewById(R.id.btnUpload);

        // Initialize ProgressDialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Uploading");
        progressDialog.setMessage("Please wait...");
        progressDialog.setCancelable(false);

        btnUpload.setOnClickListener(v -> {
            String mood = etMood.getText().toString().trim();
            String quote = etQuote.getText().toString().trim();

            if (mood.isEmpty() || quote.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Show progress dialog
            progressDialog.show();

            // Upload to Firebase
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("health/mood");

            HashMap<String, String> moodData = new HashMap<>();
            moodData.put("mood", mood);
            moodData.put("quote", quote);

            ref.push().setValue(moodData)
                    .addOnSuccessListener(unused -> {
                        progressDialog.dismiss();
                        Toast.makeText(this, "Uploaded successfully", Toast.LENGTH_SHORT).show();

                        // Clear fields
                        etMood.setText("");
                        etQuote.setText("");

                        // Navigate to dashboard
                        Intent i = new Intent(DataActivity.this, AdminDashboardActivity.class);
                        startActivity(i);
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        progressDialog.dismiss();
                        Toast.makeText(this, "Failed to upload: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }
}
