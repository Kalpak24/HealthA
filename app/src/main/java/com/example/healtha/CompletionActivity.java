package com.example.healtha;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CompletionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_completion);


        // ⏳ Delay for 3 seconds then start UserDashboardActivity
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(CompletionActivity.this, UserDashboardActivity.class));
            finish(); // Optional: closes CompletionActivity
        }, 3000); // 3000 milliseconds = 3 seconds
    }
}
