package com.example.healtha;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class MoodAdapter extends RecyclerView.Adapter<MoodAdapter.MoodViewHolder> {

    private List<MoodModel> moodList;

    public MoodAdapter(List<MoodModel> moodList) {
        this.moodList = moodList;
    }

    @NonNull
    @Override
    public MoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mood1, parent, false);
        return new MoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MoodViewHolder holder, int position) {
        MoodModel model = moodList.get(position);
        holder.tvMood.setText(model.getMood());
        holder.tvQuote.setText(model.getQuote());

        holder.itemView.setOnClickListener(view -> {
            Intent i = new Intent(view.getContext(), YogaActivity.class);
            i.putExtra("mood", model.getMood());
            i.putExtra("quote", model.getQuote());
            view.getContext().startActivity(i);
        });

        holder.btnDelete.setOnClickListener(v -> {
            // Use Firebase key, not mood text
            String key = model.getKey();
            if (key != null) {
                FirebaseDatabase.getInstance().getReference("health")
                        .child("mood")
                        .child(key)
                        .removeValue()
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(v.getContext(), "Deleted", Toast.LENGTH_SHORT).show();
                            // ✅ No manual remove – let Firebase auto-refresh
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(v.getContext(), "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }

    @Override
    public int getItemCount() {
        return moodList.size();
    }

    static class MoodViewHolder extends RecyclerView.ViewHolder {
        TextView tvMood, tvQuote;
        ImageView btnDelete;

        @SuppressLint("WrongViewCast")
        public MoodViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMood = itemView.findViewById(R.id.tvMood);
            tvQuote = itemView.findViewById(R.id.tvQuote);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
