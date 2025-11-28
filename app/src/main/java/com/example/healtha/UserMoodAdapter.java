package com.example.healtha;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class UserMoodAdapter extends RecyclerView.Adapter<UserMoodAdapter.MoodViewHolder> {

    private List<MoodModel> moodList;

    public UserMoodAdapter(List<MoodModel> moodList) {
        this.moodList = moodList;
    }

    @NonNull
    @Override
    public MoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mood, parent, false);
        return new MoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MoodViewHolder holder, int position) {
        MoodModel model = moodList.get(position);
        holder.tvMood.setText(model.getMood());
        holder.tvQuote.setText(model.getQuote());

        holder.itemView.setOnClickListener(view -> {
            Intent i = new Intent(view.getContext(), YogaSeeActivity.class);
            i.putExtra("mood", model.getMood());
            i.putExtra("quote", model.getQuote());
            view.getContext().startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return moodList.size();
    }

    public void filterList(List<MoodModel> filteredList) {
        this.moodList = filteredList;
        notifyDataSetChanged();
    }

    static class MoodViewHolder extends RecyclerView.ViewHolder {
        TextView tvMood, tvQuote;

        public MoodViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMood = itemView.findViewById(R.id.tvMood);
            tvQuote = itemView.findViewById(R.id.tvQuote);
        }
    }
}
