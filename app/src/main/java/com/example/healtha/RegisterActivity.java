package com.example.healtha;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.Calendar;
import java.util.HashMap;
import java.util.regex.Pattern;

public class RegisterActivity extends AppCompatActivity {

    EditText usernameEt, dobEt, mobileEt, emailEt, passwordEt;
    MaterialButton registerBtn;
    TextView signInTv;
    FirebaseAuth auth;
    DatabaseReference database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        FirebaseApp.initializeApp(this);

        usernameEt = findViewById(R.id.usernameEt);
        signInTv = findViewById(R.id.signInTv);
        dobEt = findViewById(R.id.dobEt);
        mobileEt = findViewById(R.id.mobileEt);
        emailEt = findViewById(R.id.emailEt);
        passwordEt = findViewById(R.id.passwordEt);
        registerBtn = findViewById(R.id.registerBtn);

        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();

        dobEt.setOnClickListener(v -> showDatePicker());
        signInTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(RegisterActivity.this,LoginUserActivity.class);
                startActivity(i);
            }
        });
        registerBtn.setOnClickListener(v -> {
            String username = usernameEt.getText().toString().trim();
            String dob = dobEt.getText().toString().trim();
            String mobile = mobileEt.getText().toString().trim();
            String email = emailEt.getText().toString().trim();
            String password = passwordEt.getText().toString().trim();
            final String role = "User"; // 👈 Forcefully set role to "User"

            if (username.isEmpty() || username.length() < 3) {
                usernameEt.setError("Enter a valid name");
                return;
            }
            if (!Pattern.matches("^\\d{2}/\\d{2}/\\d{4}$", dob)) {
                dobEt.setError("DOB must be in dd/mm/yyyy format");
                return;
            }
            if (mobile.length() != 10 || !mobile.matches("\\d+")) {
                mobileEt.setError("Enter valid 10-digit mobile number");
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailEt.setError("Enter a valid email");
                return;
            }
            if (password.length() < 6) {
                passwordEt.setError("Password must be at least 6 characters");
                return;
            }

            auth.createUserWithEmailAndPassword(email, password).addOnSuccessListener(authResult -> {
                String uid = auth.getCurrentUser().getUid();

                HashMap<String, String> userMap = new HashMap<>();
                userMap.put("username", username);
                userMap.put("dob", dob);
                userMap.put("mobile", mobile);
                userMap.put("email", email);
                userMap.put("role", role); // 👈 Always store as User

                database.child("health").child("users").child(uid).setValue(userMap).addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Registered as User", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, PhysicalInfoInputActivity.class);
                    intent.putExtra("dob", dob);
                    startActivity(intent);
                    finish();
                });

            }).addOnFailureListener(e ->
                    Toast.makeText(this, "Registration Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
            );
        });
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String formattedDate = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear);
                    dobEt.setText(formattedDate);
                },
                year, month, day);

        datePickerDialog.show();
    }
}
