package com.example.healtha;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class ProfileFragment extends Fragment {

    TextView tvUsername, tvEmail, tvMobile, tvRole, tvUserDob;
    TextView tvAge, tvGender, tvPhyDob, tvHeight, tvWeight, tvBmi;
    MaterialButton btnLogout;
    LinearLayout show,layoutContactUs;

    DatabaseReference userRef, phyRef;
    FirebaseAuth mAuth;

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

//        // Init Views
        tvUsername = view.findViewById(R.id.tvUsername);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvMobile = view.findViewById(R.id.tvMobile);
        tvRole = view.findViewById(R.id.tvRole);
        tvUserDob = view.findViewById(R.id.tvUserDob);
        show = view.findViewById(R.id.show);
        layoutContactUs = view.findViewById(R.id.layoutContactUs);
//
        tvAge = view.findViewById(R.id.tvAge);
        tvGender = view.findViewById(R.id.tvGender);
        tvPhyDob = view.findViewById(R.id.tvPhyDob);
        tvHeight = view.findViewById(R.id.tvHeight);
        tvWeight = view.findViewById(R.id.tvWeight);
        tvBmi = view.findViewById(R.id.tvBmi);
        btnLogout = view.findViewById(R.id.btnLogout);
//
//
        show.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i =  new Intent(getContext(),ShowActivity.class);
                startActivity(i);
            }
        });
        layoutContactUs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i =  new Intent(getContext(),Contact_Us.class);
                startActivity(i);
            }
        });
//
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();
//
        if (user != null) {
            String uid = user.getUid();
            String emailKey = user.getEmail().replace(".", "_");

            // Login Info
            userRef = FirebaseDatabase.getInstance().getReference("health").child("users").child(uid);
            // Physical Info
            phyRef = FirebaseDatabase.getInstance().getReference("health").child("phy").child(emailKey);

            // Fetch Login Info
            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        tvUsername.setText(snapshot.child("username").getValue(String.class));
                        tvEmail.setText( snapshot.child("email").getValue(String.class));
                        tvMobile.setText( snapshot.child("mobile").getValue(String.class));
                        tvRole.setText(snapshot.child("role").getValue(String.class));
                        tvUserDob.setText( snapshot.child("dob").getValue(String.class));
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
//
//            // Fetch Physical Info
            phyRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        tvAge.setText(snapshot.child("age").getValue(String.class));
                        tvGender.setText(snapshot.child("gender").getValue(String.class));
//                        tvPhyDob.setText("Physical DOB: " + snapshot.child("dob").getValue(String.class));
                        tvHeight.setText(snapshot.child("height").getValue(String.class));
                        tvWeight.setText(snapshot.child("weight").getValue(String.class));
                        tvBmi.setText(snapshot.child("bmi").getValue(String.class));
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {}
            });
//        }
//
//        // Logout
        btnLogout.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Logout", (dialog, which) -> {
                        SharedPreferences prefs = requireActivity().getSharedPreferences("loginSession", getContext().MODE_PRIVATE);
                        prefs.edit().clear().apply(); // ✅ Clear login session

                        mAuth.signOut(); // ✅ Firebase logout
                        startActivity(new Intent(getActivity(), MainActivity.class));
                        requireActivity().finish(); // ✅ Close current activity
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> {
                        dialog.dismiss(); // ❌ Do nothing on cancel
                    })
                    .show();
        });

}
            return view;
        }
    }
