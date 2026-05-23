package com.example.salon_app_6.Customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.salon_app_6.Models.Service;
import com.example.salon_app_6.R;
import com.example.salon_app_6.View.BookSelectedItemAdapter;
import com.example.salon_app_6.View.ServiceAdapterBook;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HomeServiceFragment extends Fragment {

    FirebaseDatabase firebaseDatabase;
    List<Service> serviceList = new ArrayList<>();
    RecyclerView recyclerview;
    ImageView imgBack;
    BookSelectedItemAdapter serviceAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home_service, container, false);
        recyclerview = view.findViewById(R.id.recyclerview1);

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });

        firebaseDatabase = FirebaseDatabase.getInstance();

        Intent i = getActivity().getIntent();
        String saloonId = i.getStringExtra("SaloonId");

        if (saloonId != null) {
            firebaseDatabase.getReference("users")
                    .child(saloonId)
                    .child("Service")
                    .addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            serviceList.clear();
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
                            serviceAdapter = new BookSelectedItemAdapter(getActivity(), serviceList);
                            recyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
                            recyclerview.setAdapter(serviceAdapter);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                            Toast.makeText(getActivity(), "Failed to load services: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        }

        return view;
    }

    private void showToast(String message) {
        Toast.makeText(getActivity(), message, Toast.LENGTH_SHORT).show();
    }
}
