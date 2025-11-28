package com.example.healtha;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class PhysicalInfoInputActivity extends AppCompatActivity {

    TextView dobText, ageText;
    EditText weightEt, heightEt;
    RadioGroup genderGroup;
    Button submitBtn;
    Calendar dobCalendar;

    FirebaseAuth auth;
    DatabaseReference dbRef;
    String userEmailEncoded;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_physical_info_input);

        auth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("health").child("phy");

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null && currentUser.getEmail() != null) {
            userEmailEncoded = currentUser.getEmail().replace(".", "_");
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dobText = findViewById(R.id.dobText);
        ageText = findViewById(R.id.ageText);
        weightEt = findViewById(R.id.weightEt);
        heightEt = findViewById(R.id.heightEt);
        genderGroup = findViewById(R.id.genderGroup);
        submitBtn = findViewById(R.id.submitBtn);
        dobCalendar = Calendar.getInstance();

        // ✅ Get DOB from intent
        String dobFromRegister = getIntent().getStringExtra("dob");
        if (dobFromRegister != null && !dobFromRegister.isEmpty()) {
            dobText.setText(dobFromRegister);
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                Date date = sdf.parse(dobFromRegister);
                Calendar cal = Calendar.getInstance();
                cal.setTime(date);
                dobCalendar = cal;
                int age = calculateAge(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
                ageText.setText("Age: " + age);
            } catch (Exception ignored) {
            }
        }

        dobText.setOnClickListener(v -> showDatePicker());
        submitBtn.setOnClickListener(v -> {
            String dob = dobText.getText().toString();
            String age = ageText.getText().toString().replace("Age: ", "").trim();
            String weightStr = weightEt.getText().toString().trim();
            String heightStr = heightEt.getText().toString().trim();
            int selectedGenderId = genderGroup.getCheckedRadioButtonId();

            if (dob.isEmpty() || age.isEmpty() || weightStr.isEmpty() || heightStr.isEmpty() || selectedGenderId == -1) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            double weight = Double.parseDouble(weightStr);
            double heightCm = Double.parseDouble(heightStr);
            double heightM = heightCm / 100.0;
            double bmi = weight / (heightM * heightM);

            // ✅ Get BMI category string
            String bmiCategory;
            if (bmi < 18.5) {
                bmiCategory = "Underweight";
            } else if (bmi < 25) {
                bmiCategory = "Healthy";
            } else if (bmi < 30) {
                bmiCategory = "Overweight";
            } else {
                bmiCategory = "Obese";
            }

            RadioButton selectedGender = findViewById(selectedGenderId);
            String gender = selectedGender.getText().toString();

            HashMap<String, String> userData = new HashMap<>();
            userData.put("dob", dob);
            userData.put("age", age);
            userData.put("weight", weightStr);
            userData.put("height", heightStr);
            userData.put("gender", gender);
            userData.put("bmi", bmiCategory); // ✅ Save category like "Healthy", "Obese", etc.

            dbRef.child(userEmailEncoded).setValue(userData)
                    .addOnSuccessListener(unused -> Toast.makeText(this, "Data uploaded", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());

            startActivity(new Intent(this, LoginUserActivity.class));
        });


    }

    private void showDatePicker() {
        int year = dobCalendar.get(Calendar.YEAR);
        int month = dobCalendar.get(Calendar.MONTH);
        int day = dobCalendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(this, (view, y, m, d) -> {
            dobCalendar.set(y, m, d);
            dobText.setText(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(dobCalendar.getTime()));
            ageText.setText("Age: " + calculateAge(y, m, d));
        }, year, month, day);
        datePicker.show();
    }

    private int calculateAge(int year, int month, int day) {
        Calendar today = Calendar.getInstance();
        int age = today.get(Calendar.YEAR) - year;
        if (today.get(Calendar.DAY_OF_YEAR) < dobCalendar.get(Calendar.DAY_OF_YEAR)) {
            age--;
        }
        return age;
    }
}
