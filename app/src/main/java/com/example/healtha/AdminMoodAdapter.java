package com.example.healtha;

import android.content.Intent;
import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;

public class AdminMoodAdapter extends RecyclerView.Adapter<AdminMoodAdapter.MoodViewHolder> {

    private List<MoodModel> moodList;
    private List<MoodModel> fullList; // full data for filtering

    public AdminMoodAdapter(List<MoodModel> moodList) {
        this.moodList = moodList;
        this.fullList = new ArrayList<>(moodList);
    }

    public void setFullList(List<MoodModel> fullList) {
        this.fullList = fullList;
    }

    public void filter(String text) {
        moodList.clear();
        if (text.isEmpty()) {
            moodList.addAll(fullList);
        } else {
            text = text.toLowerCase(Locale.getDefault());
            for (MoodModel model : fullList) {
                if ((model.getMood() != null && model.getMood().toLowerCase().contains(text)) ||
                        (model.getQuote() != null && model.getQuote().toLowerCase().contains(text))) {
                    moodList.add(model);
                }
            }
        }
        notifyDataSetChanged();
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
            view.getContext().getSharedPreferences("health_prefs", android.content.Context.MODE_PRIVATE)
                    .edit()
                    .putString("selected_mood", model.getMood())
                    .apply();

            Intent i = new Intent(view.getContext(), StepsActivity.class);
            i.putExtra("mood", model.getMood());
            i.putExtra("quote", model.getQuote());
            view.getContext().startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return moodList.size();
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
