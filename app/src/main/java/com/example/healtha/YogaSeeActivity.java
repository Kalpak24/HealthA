package com.example.healtha;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class YogaSeeActivity extends AppCompatActivity {

    private List<ExerciseModel> exerciseList = new ArrayList<>();
    private int currentIndex = 0;

    private TextView tvName, tvDesc, tvTime, timerText, tvStep, tvStepCounter;
    private ImageView imageView;
    FloatingActionButton btnPrevStep,btnNextStep;
    private MaterialButton btnNext, btnPrev ;
    private ProgressBar stepProgressBar;

    private CountDownTimer countDownTimer;
    private long timeLeftInMillis;

    private String mood;
    private List<String> stepList = new ArrayList<>();
    private int currentStepIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_yoga_see);

        tvName = findViewById(R.id.tvName);
        tvDesc = findViewById(R.id.tvDesc);
        tvTime = findViewById(R.id.tvTime);
        timerText = findViewById(R.id.timerText);
        imageView = findViewById(R.id.imageView);
        tvStep = findViewById(R.id.tvStep);
        tvStepCounter = findViewById(R.id.tvStepCounter);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);
        btnNextStep = findViewById(R.id.btnNextStep);
        btnPrevStep = findViewById(R.id.btnPrevStep);
        stepProgressBar = findViewById(R.id.stepProgressBar);

        mood = getIntent().getStringExtra("mood");

        loadExercises(mood);

        btnNext.setOnClickListener(v -> showNext());
        btnPrev.setOnClickListener(v -> showPrevious());
        btnNextStep.setOnClickListener(v -> showNextStep());
        btnPrevStep.setOnClickListener(v -> showPreviousStep());
    }

    private void loadExercises(String mood) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("health/exe").child(mood);
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                exerciseList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    ExerciseModel model = data.getValue(ExerciseModel.class);
                    if (model != null) {
                        model.setKey(data.getKey());
                        exerciseList.add(model);
                    }
                }
                if (!exerciseList.isEmpty()) {
                    displayExercise(currentIndex);
                } else {
                    Toast.makeText(YogaSeeActivity.this, "No data found", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(YogaSeeActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayExercise(int index) {
        if (countDownTimer != null) countDownTimer.cancel();

        ExerciseModel model = exerciseList.get(index);
        tvName.setText(model.getName());
        tvDesc.setText(model.getDescription());
        tvTime.setText(model.getTime());
        Glide.with(this).load(model.getImage()).into(imageView);

        try {
            String minStr = model.getTime().replaceAll("[^0-9]", "");
            int minutes = Integer.parseInt(minStr);
            timeLeftInMillis = minutes * 60 * 1000L;
        } catch (Exception e) {
            timeLeftInMillis = 60000;
        }

        startTimer();
        loadStepsForExercise(model.getKey());
    }

    private void loadStepsForExercise(String exerciseKey) {
        DatabaseReference stepRef = FirebaseDatabase.getInstance()
                .getReference("health/exe")
                .child(mood)
                .child(exerciseKey)
                .child("steps");

        stepList.clear();
        currentStepIndex = 0;

        stepRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                for (DataSnapshot stepSnap : snapshot.getChildren()) {
                    String step = stepSnap.getValue(String.class);
                    if (step != null) stepList.add(step);
                }

                if (!stepList.isEmpty()) {
                    stepProgressBar.setMax(stepList.size());
                    updateStepView();
                } else {
                    tvStep.setText("No steps uploaded.");
                    tvStepCounter.setText("");
                    stepProgressBar.setProgress(0);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(YogaSeeActivity.this, "Failed to load steps", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateStepView() {
        if (currentStepIndex >= stepList.size()) {
            showNext();  // Auto move to next exercise
            return;
        }

        // Animate step text
        Animation fadeOut = new AlphaAnimation(1, 0);
        fadeOut.setDuration(200);
        fadeOut.setFillAfter(true);

        Animation fadeIn = new AlphaAnimation(0, 1);
        fadeIn.setDuration(200);
        fadeIn.setFillAfter(true);

        fadeOut.setAnimationListener(new Animation.AnimationListener() {
            @Override public void onAnimationStart(Animation animation) {}
            @Override public void onAnimationEnd(Animation animation) {
                tvStep.setText(stepList.get(currentStepIndex));
                tvStep.startAnimation(fadeIn);
            }
            @Override public void onAnimationRepeat(Animation animation) {}
        });

        tvStep.startAnimation(fadeOut);
        tvStepCounter.setText("Step " + (currentStepIndex + 1) + " of " + stepList.size());
        stepProgressBar.setProgress(currentStepIndex + 1);
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerText();
            }

            public void onFinish() {
                showNext();
            }
        }.start();
    }

    private void updateTimerText() {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(timeLeftInMillis);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(timeLeftInMillis) % 60;
        timerText.setText(String.format("%02d:%02d", minutes, seconds));
    }

    private void showNext() {
        if (countDownTimer != null) countDownTimer.cancel();
        currentIndex++;
        if (currentIndex < exerciseList.size()) {
            displayExercise(currentIndex);
        } else {
            startActivity(new Intent(this, CompletionActivity.class));
            finish();
        }
    }

    private void showPrevious() {
        if (countDownTimer != null) countDownTimer.cancel();
        if (currentIndex > 0) {
            currentIndex--;
            displayExercise(currentIndex);
        }
    }

    private void showNextStep() {
        if (currentStepIndex < stepList.size() - 1) {
            currentStepIndex++;
            updateStepView();
        } else {
            Toast.makeText(this, "Step completed!", Toast.LENGTH_SHORT).show();
            showNext(); // Auto move to next exercise
        }
    }

    private void showPreviousStep() {
        if (currentStepIndex > 0) {
            currentStepIndex--;
            updateStepView();
        }
    }
}