package com.example.healtha;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MoodSchAdapter extends RecyclerView.Adapter<MoodSchAdapter.MoodViewHolder> {

    private final List<MoodModel> moodList;
    private final Context context;

    public MoodSchAdapter(Context context, List<MoodModel> moodList) {
        this.context = context;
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
            Intent intent = new Intent(context, SchActivity.class);
            intent.putExtra("mood", model.getMood());
            intent.putExtra("quote", model.getQuote());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return moodList.size();
    }

    public void updateList(List<MoodModel> newList) {
        moodList.clear();
        moodList.addAll(newList);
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
