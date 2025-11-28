package com.example.healtha;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

public class LoginActivity extends AppCompatActivity {

    EditText emailEt, passwordEt;
    MaterialButton loginBtn;
    FirebaseAuth auth;
    DatabaseReference database;
    SharedPreferences prefs;
    ProgressDialog progressDialog;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        prefs = getSharedPreferences("loginSession", MODE_PRIVATE);

        // ✅ One-time login check
        if (prefs.getBoolean("isLoggedIn", false)) {
            String role = prefs.getString("role", "");
            if ("Admin".equalsIgnoreCase(role)) {
                startActivity(new Intent(this, AdminDashboardActivity.class));
                finish();
                return;
            } else {
                Toast.makeText(this, "Only Admins can log in", Toast.LENGTH_SHORT).show();
                return;
            }
        }

//        forget = findViewById(R.id.forget);
        emailEt = findViewById(R.id.emailEt);
        passwordEt = findViewById(R.id.passwordEt);
        loginBtn = findViewById(R.id.loginBtn);

//        forget.setOnClickListener(view -> {
//            Intent i = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
//            startActivity(i);
//        });

        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();

        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setMessage("Logging in...");

        loginBtn.setOnClickListener(v -> {
            String email = emailEt.getText().toString().trim();
            String password = passwordEt.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter credentials", Toast.LENGTH_SHORT).show();
                return;
            }

            progressDialog.show();

            database.child("health").child("users").orderByChild("email").equalTo(email)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                for (DataSnapshot userSnap : snapshot.getChildren()) {
                                    String role = userSnap.child("role").getValue(String.class);
                                    if ("Admin".equalsIgnoreCase(role)) {
                                        auth.signInWithEmailAndPassword(email, password)
                                                .addOnSuccessListener(authResult -> {
                                                    progressDialog.dismiss();
                                                    prefs.edit()
                                                            .putBoolean("isLoggedIn", true)
                                                            .putString("role", "Admin")
                                                            .apply();
                                                    startActivity(new Intent(LoginActivity.this, AdminDashboardActivity.class));
                                                    finish();
                                                })
                                                .addOnFailureListener(e -> {
                                                    progressDialog.dismiss();
                                                    Toast.makeText(LoginActivity.this, "Login Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                });
                                        return;
                                    }
                                }
                                progressDialog.dismiss();
                                Toast.makeText(LoginActivity.this, "Access denied: Only Admins can log in", Toast.LENGTH_SHORT).show();
                            } else {
                                progressDialog.dismiss();
                                Toast.makeText(LoginActivity.this, "No user found with this email", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError error) {
                            progressDialog.dismiss();
                            Toast.makeText(LoginActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}
