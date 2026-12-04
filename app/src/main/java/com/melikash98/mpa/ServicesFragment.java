package com.melikash98.mpa;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.melikash98.mpa.Adapter.ServicesAdapter;
import com.melikash98.mpa.Models.ServicesModel;

import java.util.ArrayList;
import java.util.List;


public class ServicesFragment extends Fragment {
    private RecyclerView rec;
    private ServicesAdapter adapter;
    private DatabaseReference ref;
    private ValueEventListener listener;

    private List<ServicesModel> list = new ArrayList<>();


    public ServicesFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_services, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        rec = view.findViewById(R.id.listCardRec);
        rec.setLayoutManager(new LinearLayoutManager(requireContext()));
        rec.setAdapter(adapter);
        loadServices();
    }

    private void loadServices() {
        ref = FirebaseDatabase.getInstance()
                .getReference("portfolioApp")
                .child("services");

        listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear();
                for (DataSnapshot item : snapshot.getChildren()) {
                    ServicesModel model = item.getValue(ServicesModel.class);
                    if (model != null) {
                        list.add(model);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("ServicesFragment", "Error: " + error.getMessage());
            }
        };

        ref.addValueEventListener(listener);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (ref != null && listener != null) {
            ref.removeEventListener(listener);
        }
    }
}