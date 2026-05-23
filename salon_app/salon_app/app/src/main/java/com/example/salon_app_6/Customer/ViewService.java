package com.example.salon_app_6.Customer;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.salon_app_6.Models.Service;
import com.example.salon_app_6.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ViewService extends Fragment {

    private RecyclerView recyclerView;
    private CustServiceAdapter adapter;
    private List<Service> serviceList;
    private DatabaseReference servicesRef;
    private String salonId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_view_service, container, false);

        // Get the salonId from the arguments
        Bundle bundle = getArguments();
        if (bundle != null) {
            salonId = bundle.getString("SalonId");
        }

        // Initialize RecyclerView and services list
        recyclerView = rootView.findViewById(R.id.recyclerviewservice);
        serviceList = new ArrayList<>();
        adapter = new CustServiceAdapter(serviceList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        // Initialize DatabaseReference for fetching services
        servicesRef = FirebaseDatabase.getInstance().getReference("users").child(salonId).child("Service");

        // Fetch and display services
        fetchAndDisplayServices();

        return rootView;
    }

    // Method to fetch and display services
    private void fetchAndDisplayServices() {
        servicesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                serviceList.clear(); // Clear the list before adding new services
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Service service = snapshot.getValue(Service.class);
                    if (service != null) {
                        serviceList.add(service);
                    }
                }
                // Notify the adapter that the data set has changed
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle database error
                Toast.makeText(getContext(), "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
