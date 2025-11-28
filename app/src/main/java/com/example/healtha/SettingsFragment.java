package com.example.healtha;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class SettingsFragment extends Fragment {

    private RecyclerView recyclerView;
    private SearchView searchView;
    private List<MoodModel> moodList;
    private List<MoodModel> fullMoodList;
    private MoodSchAdapter adapter;
    private DatabaseReference moodRef;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        searchView = view.findViewById(R.id.searchView);
        recyclerView = view.findViewById(R.id.recyclerViewMood);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        moodList = new ArrayList<>();
        fullMoodList = new ArrayList<>();
        adapter = new MoodSchAdapter(requireContext(), moodList);
        recyclerView.setAdapter(adapter);

        moodRef = FirebaseDatabase.getInstance().getReference("health").child("mood");

        moodRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                moodList.clear();
                fullMoodList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    MoodModel model = dataSnapshot.getValue(MoodModel.class);
                    if (model != null) {
                        moodList.add(model);
                        fullMoodList.add(model);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });

        return view;
    }

    private void filter(String text) {
        List<MoodModel> filteredList = new ArrayList<>();
        for (MoodModel item : fullMoodList) {
            if (item.getMood().toLowerCase().contains(text.toLowerCase()) ||
                    item.getQuote().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        adapter.updateList(filteredList);
    }
}
