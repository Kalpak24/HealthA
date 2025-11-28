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
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class LoginUserActivity extends AppCompatActivity {

    EditText emailEt, passwordEt;
//    Button loginBtn;
    MaterialButton loginBtn;
    TextView forget,signUpTv;
    FirebaseAuth auth;
    DatabaseReference database;
    SharedPreferences prefs;
    ProgressDialog progressDialog; // ✅ Added ProgressDialog

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_user);

        prefs = getSharedPreferences("loginSession", MODE_PRIVATE);

        if (prefs.getBoolean("isLoggedIn", false)) {
            String role = prefs.getString("role", "");
            if ("User".equalsIgnoreCase(role)) {
                startActivity(new Intent(this, UserDashboardActivity.class));
                finish();
                return;
            } else {
                Toast.makeText(this, "Only users can log in here", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        emailEt = findViewById(R.id.emailEt);
        passwordEt = findViewById(R.id.passwordEt);
        loginBtn = findViewById(R.id.loginBtn);
        forget = findViewById(R.id.forget);
        signUpTv = findViewById(R.id.signUpTv);

        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();

        forget.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(LoginUserActivity.this,ForgotPasswordActivity.class);
                startActivity(i);
            }
        });

        signUpTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(LoginUserActivity.this, RegisterActivity.class);
                startActivity(i);
            }
        });
        // ✅ Initialize the progress dialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Logging In");
        progressDialog.setMessage("Please wait...");
        progressDialog.setCancelable(false);
        progressDialog.setCancelable(false);

        loginBtn.setOnClickListener(v -> {
            String email = emailEt.getText().toString().trim();
            String password = passwordEt.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter credentials", Toast.LENGTH_SHORT).show();
                return;
            }

            progressDialog.show(); // ✅ Show the dialog

            auth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> {
                        FirebaseUser user = auth.getCurrentUser();
                        if (user == null || user.getUid() == null) {
                            progressDialog.dismiss();
                            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String uid = user.getUid();

                        database.child("health").child("users").child(uid).child("role").get()
                                .addOnSuccessListener(snapshot -> {
                                    progressDialog.dismiss();
                                    if (snapshot.exists()) {
                                        String role = snapshot.getValue(String.class);
                                        if ("User".equalsIgnoreCase(role)) {
                                            prefs.edit()
                                                    .putBoolean("isLoggedIn", true)
                                                    .putString("role", "User")
                                                    .apply();
                                            startActivity(new Intent(this, UserDashboardActivity.class));
                                            finish();
                                        } else {
                                            auth.signOut();
                                            Toast.makeText(this, "Only users can log in here", Toast.LENGTH_SHORT).show();
                                        }
                                    } else {
                                        auth.signOut();
                                        Toast.makeText(this, "No role assigned to this user.", Toast.LENGTH_SHORT).show();
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    progressDialog.dismiss();
                                    Toast.makeText(this, "Role fetch failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    })
                    .addOnFailureListener(e -> {
                        progressDialog.dismiss();
                        Toast.makeText(this, "Login Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }
}
