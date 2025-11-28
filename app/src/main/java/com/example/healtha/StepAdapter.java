package com.example.healtha;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class StepAdapter extends RecyclerView.Adapter<StepAdapter.StepViewHolder> {

    private List<String> stepList;
    private List<String> stepKeys;
    private String mood, ukey;

    public StepAdapter(List<String> stepList, List<String> stepKeys, String mood, String ukey) {
        this.stepList = stepList;
        this.stepKeys = stepKeys;
        this.mood = mood;
        this.ukey = ukey;
    }

    @NonNull
    @Override
    public StepViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_step, parent, false);
        return new StepViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StepViewHolder holder, int position) {
        String step = stepList.get(position);
        String key = stepKeys.get(position);

        holder.tvStep.setText(step);

        holder.btnDelete.setOnClickListener(v -> {
            FirebaseDatabase.getInstance()
                    .getReference("health")
                    .child("exe")
                    .child(mood)
                    .child(ukey)
                    .child("steps")
                    .child(key)
                    .removeValue()
                    .addOnSuccessListener(unused ->
                            Toast.makeText(v.getContext(), "Step deleted", Toast.LENGTH_SHORT).show()
                    )
                    .addOnFailureListener(e ->
                            Toast.makeText(v.getContext(), "Failed to delete: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });
    }

    @Override
    public int getItemCount() {
        return stepList.size();
    }

    static class StepViewHolder extends RecyclerView.ViewHolder {
        TextView tvStep;
        MaterialButton btnDelete;

        public StepViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStep = itemView.findViewById(R.id.tvStep);
            btnDelete = itemView.findViewById(R.id.btnDeleteStep);
        }
    }
}
