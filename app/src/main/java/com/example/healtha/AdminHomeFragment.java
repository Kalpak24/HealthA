package com.example.healtha;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AdminHomeFragment extends Fragment {

    FloatingActionButton add;
    private RecyclerView recyclerView;
    private MoodAdapter moodAdapter;
    private List<MoodModel> moodList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_home, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewMood);
        add = view.findViewById(R.id.add);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        moodList = new ArrayList<>();
        moodAdapter = new MoodAdapter(moodList);
        recyclerView.setAdapter(moodAdapter);

        add.setOnClickListener(view1 -> {
            Intent i = new Intent(getContext(), DataActivity.class);
            startActivity(i);
        });

        fetchData();

        return view;
    }

    private void fetchData() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("health/mood");
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                moodList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    MoodModel model = snap.getValue(MoodModel.class);
                    if (model != null) {
                        model.setKey(snap.getKey()); // Set Firebase key
                        moodList.add(model);
                    }
                }
                moodAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to fetch: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}
