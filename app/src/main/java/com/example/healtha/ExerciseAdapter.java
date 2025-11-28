package com.example.healtha;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder> {

    private List<ExerciseModel> exerciseList;

    public ExerciseAdapter(List<ExerciseModel> exerciseList) {
        this.exerciseList = exerciseList;
    }

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exercise, parent, false);
        return new ExerciseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        ExerciseModel model = exerciseList.get(position);
        holder.tvName.setText(model.getName());
        holder.tvDescription.setText(model.getDescription());
        holder.tvDuration.setText(model.getTime());

        // ✅ Load image using Glide
        Glide.with(holder.itemView.getContext())
                .load(model.getImage())
//                .placeholder(R.drawable.placeholder_image) // Optional
//                .error(R.drawable.error_image)             // Optional
                .into(holder.imgExercise);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(view.getContext(), StepUploadActivity.class);
                i.putExtra("ukey", model.getKey());
                view.getContext().startActivity(i);

            }
        });
        holder.btnStartExercise.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(view.getContext(), StepUploadActivity.class);
                i.putExtra("ukey", model.getKey());
                view.getContext().startActivity(i);

            }
        });
    }

    @Override
    public int getItemCount() {
        return exerciseList.size();
    }

    static class ExerciseViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDescription, tvDuration;
        ImageView imgExercise;
        MaterialButton btnStartExercise;

        public ExerciseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvExerciseName);
            tvDescription = itemView.findViewById(R.id.tvExerciseDesc);
            tvDuration = itemView.findViewById(R.id.tvExerciseDuration);
            imgExercise = itemView.findViewById(R.id.imgExercise);
            btnStartExercise = itemView.findViewById(R.id.btnStartExercise);
        }
    }
}
