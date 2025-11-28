package com.example.healtha;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Random;

public class UserDashboardActivity extends AppCompatActivity {

    BottomNavigationView bottomNav;
    private long backPressedTime;
    private Toast backToast;

    private final String[] quotes = {
            "You have survived 100% of your worst days. You’re stronger than you think.",
            "Be proud of how hard you're trying, even if progress feels slow.",
            "You are not broken, you are breaking through.",
            "Progress, not perfection. One step at a time is still moving forward.",
            "You have survived 100% of your worst days. You’re stronger than you think."
    };

    private final int[] images = {
            R.drawable.think,
            R.drawable.progress,
            R.drawable.broken,
            R.drawable.grow,
            R.drawable.survive
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);



        Intent serviceIntent = new Intent(this, MyForegroundService.class);
        startService(serviceIntent);

        Intent serviceIntent2 = new Intent(this, DatabaseService.class);
        ContextCompat.startForegroundService(this, serviceIntent2);

        bottomNav = findViewById(R.id.bottom_navigation);
        loadFragment(new HomeFragment()); // Default fragment

        showInspirationPopup(); // Show popup on first load

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            if (item.getItemId() == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (item.getItemId() == R.id.nav_settings) {
                fragment = new SettingsFragment();
            }else if (item.getItemId() == R.id.nav_profile) {
                fragment = new ProfileFragment();
            }
            return loadFragment(fragment);
        });
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }

    private void showInspirationPopup() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_inspiration);
        dialog.setCancelable(true);

        ImageView imageView = dialog.findViewById(R.id.imageQuote);
        TextView textQuote = dialog.findViewById(R.id.textQuote);
        ImageView btnClose = dialog.findViewById(R.id.btnClose);

        Random random = new Random();
        int index = random.nextInt(quotes.length);

        textQuote.setText(quotes[index]);
        imageView.setImageResource(images[index]);

        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
    @Override
    public void onBackPressed() {
        if (backPressedTime + 2000 > System.currentTimeMillis()) {
            if (backToast != null) backToast.cancel();

            // Close all activities and exit the app
            finishAffinity(); // 🔥 Closes all activities in the task stack
            System.exit(0);   // Optional: Kill the process (used for full exit)

        } else {
            backToast = Toast.makeText(this, "Press back again to exit", Toast.LENGTH_SHORT);
            backToast.show();
        }

        backPressedTime = System.currentTimeMillis();
    }
}
