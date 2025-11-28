package com.example.healtha;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class StepStringAdapter extends RecyclerView.Adapter<StepStringAdapter.StepViewHolder> {

    private Context context;
    private List<String> stepsList;
    private String mood, uid;

    public StepStringAdapter(Context context, List<String> stepsList, String mood, String uid) {
        this.context = context;
        this.stepsList = stepsList;
        this.mood = mood;
        this.uid = uid;
    }

    @NonNull
    @Override
    public StepViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_step, parent, false);
        return new StepViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StepViewHolder holder, int position) {
        String step = stepsList.get(position);
        holder.stepText.setText(step);

        holder.uploadBtn.setOnClickListener(v -> {
            // Upload step to Firebase at: health/exe/{mood}/{uid}/steps/
            DatabaseReference stepRef = FirebaseDatabase.getInstance()
                    .getReference("health").child("exe").child(mood)
                    .child(uid).child("steps");

            stepRef.push().setValue(step)
                    .addOnSuccessListener(unused ->
                            Toast.makeText(context, "Step uploaded", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(context, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }

    @Override
    public int getItemCount() {
        return stepsList.size();
    }

    public static class StepViewHolder extends RecyclerView.ViewHolder {
        TextView stepText;
        Button uploadBtn;

        public StepViewHolder(@NonNull View itemView) {
            super(itemView);
            stepText = itemView.findViewById(R.id.tvStep);
            uploadBtn = itemView.findViewById(R.id.btnUpload);
        }
    }
}
