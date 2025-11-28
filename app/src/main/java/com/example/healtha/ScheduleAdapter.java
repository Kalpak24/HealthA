package com.example.healtha;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;

import java.util.List;
import java.util.Map;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ViewHolder> {

    private Context context;
    private List<Map.Entry<String, ScheduleModel>> scheduleList;
    private String email;

    public ScheduleAdapter(Context context, List<Map.Entry<String, ScheduleModel>> scheduleList, String email) {
        this.context = context;
        this.scheduleList = scheduleList;
        this.email = email.replace(".", "_");
    }

    @NonNull
    @Override
    public ScheduleAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_schedule, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleAdapter.ViewHolder holder, int position) {
        Map.Entry<String, ScheduleModel> entry = scheduleList.get(position);
        String exerciseName = entry.getKey();
        ScheduleModel model = entry.getValue();

        holder.tvExercise.setText(exerciseName);
        holder.tvTime.setText(model.time);
        holder.switchReminder.setChecked(model.reminder);

        holder.switchReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            FirebaseDatabase.getInstance().getReference("health")
                    .child("sch")
                    .child(email)
                    .child(exerciseName)
                    .child("reminder")
                    .setValue(isChecked)
                    .addOnSuccessListener(aVoid -> Toast.makeText(context, "Reminder updated", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(context, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        // 🚀 On item click: Open SchActivity and pass the mood (exerciseName)
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, SchActivity.class);
            intent.putExtra("mood", exerciseName);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return scheduleList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvExercise, tvTime;
        SwitchCompat switchReminder;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExercise = itemView.findViewById(R.id.tvExercise);
            tvTime = itemView.findViewById(R.id.tvTime);
            switchReminder = itemView.findViewById(R.id.switchReminder);
        }
    }
}
