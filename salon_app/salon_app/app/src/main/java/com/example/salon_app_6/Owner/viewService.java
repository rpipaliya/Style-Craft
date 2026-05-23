package com.example.salon_app_6.Owner;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.salon_app_6.Models.Service;
import com.example.salon_app_6.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class viewService extends Fragment {
    CardView imgPlus;

    private FirebaseDatabase firebaseDatabase;
    private List<Service> serviceList = new ArrayList<>();
    private RecyclerView recyclerView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.activity_view_service, container, false);
        recyclerView = rootView.findViewById(R.id.recyclerview);
        imgPlus = rootView.findViewById(R.id.imgPlus);
        imgPlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                replace(new AddServiceFragment());
            }
        });

        try {
            firebaseDatabase = FirebaseDatabase.getInstance();
            firebaseDatabase.getReference("users")
                    .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                    .child("Service")
                    .addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            serviceList.clear(); // Clear list before adding new data
                            for (DataSnapshot serviceSnapshot : dataSnapshot.getChildren()) {
                                String serviceKey = serviceSnapshot.getKey();
                                Service service = new Service(
                                        serviceSnapshot.child("uid").getValue(String.class),
                                        serviceSnapshot.child("category").getValue(String.class),
                                        serviceSnapshot.child("name").getValue(String.class),
                                        serviceSnapshot.child("price").getValue(String.class),
                                        serviceSnapshot.child("time").getValue(String.class),
                                        serviceSnapshot.child("description").getValue(String.class),
                                        serviceSnapshot.child("image").getValue(String.class)
                                );
                                service.setServiceKey(serviceKey);
                                serviceList.add(service);
                            }
                            ServiceAdapter serviceAdapter = new ServiceAdapter(getActivity(), serviceList);
                            recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
                            recyclerView.setAdapter(serviceAdapter);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                            Toast.makeText(getActivity(), "Failed to load services: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        } catch (Exception e) {
            e.printStackTrace();
            // Handle exceptions here
            Toast.makeText(getActivity(), "Error occurred: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        return rootView;
    }
    private void replace(Fragment fragment) {
        FragmentTransaction fragmentTransaction = getActivity().getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.commit();
    }
}
