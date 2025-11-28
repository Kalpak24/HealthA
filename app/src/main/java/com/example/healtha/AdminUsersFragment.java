package com.example.healtha;

import android.annotation.SuppressLint;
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

public class AdminUsersFragment extends Fragment {

    private RecyclerView recyclerView;
    private List<MoodModel> moodList;
    private AdminMoodAdapter adapter;
    private DatabaseReference moodRef;
    private SearchView searchView;
    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_users, container, false);

        searchView = view.findViewById(R.id.searchViewMood);
        recyclerView = view.findViewById(R.id.recyclerViewMood);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        moodList = new ArrayList<>();
        adapter = new AdminMoodAdapter(moodList);
        recyclerView.setAdapter(adapter);

        moodRef = FirebaseDatabase.getInstance().getReference("health").child("mood");

        moodRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                moodList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    MoodModel model = dataSnapshot.getValue(MoodModel.class);
                    if (model != null) {
                        moodList.add(model);
                    }
                }
                adapter.setFullList(new ArrayList<>(moodList)); // set full list for search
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
                adapter.filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return false;
            }
        });

        return view;
    }
}
