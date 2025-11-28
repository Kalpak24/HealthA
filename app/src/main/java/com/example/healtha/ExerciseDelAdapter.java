package com.example.healtha;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class ExerciseDelAdapter extends RecyclerView.Adapter<ExerciseDelAdapter.ExerciseViewHolder> {
    private final Context context;
    private final List<ExerciseModel> exerciseList;
    private final String mood;

    public ExerciseDelAdapter(Context context, List<ExerciseModel> exerciseList, String mood) {
        this.context = context;
        this.exerciseList = exerciseList;
        this.mood = mood;
    }

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_exercise_del, parent, false);
        return new ExerciseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        ExerciseModel model = exerciseList.get(position);

        holder.tvName.setText(model.getName());
        holder.tvDesc.setText(model.getDescription());
        holder.tvTime.setText("Time: " + model.getTime());
        Glide.with(context).load(model.getImage()).into(holder.imgExercise);

        holder.btnDelete.setOnClickListener(v -> {
            FirebaseDatabase.getInstance()
                    .getReference("health/exe/" + mood)
                    .child(model.getKey())
                    .removeValue();
        });
    }

    @Override
    public int getItemCount() {
        return exerciseList.size();
    }

    public static class ExerciseViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDesc, tvTime;
        ImageView imgExercise;
        Button btnDelete;

        public ExerciseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            tvTime = itemView.findViewById(R.id.tvTime);
            imgExercise = itemView.findViewById(R.id.imgExercise);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
