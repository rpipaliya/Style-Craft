package com.example.salon_app_6.Customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.salon_app_6.Models.Service;
import com.example.salon_app_6.R;
import com.example.salon_app_6.View.ServiceAdapterBook;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ViewServiceBook extends AppCompatActivity {
    FirebaseDatabase firebaseDatabase;
    List<Service> serviceList = new ArrayList<>();
    RecyclerView recyclerview;
    ImageView imgBack;
    Button btnBook;
    ServiceAdapterBook serviceAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_service_book);

        recyclerview = findViewById(R.id.recyclerview);
        btnBook = findViewById(R.id.bookNow);
        imgBack = findViewById(R.id.imgBack);
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        firebaseDatabase = FirebaseDatabase.getInstance();
        Intent i = getIntent();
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
                                Service service = new Service(                                        serviceSnapshot.child("uid").getValue(String.class),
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
                            serviceAdapter = new ServiceAdapterBook(ViewServiceBook.this, serviceList, new ServiceAdapterBook.OnItemClickListener() {
                                @Override
                                public void onItemClicked(Service service) {

                                }
                            });
                            recyclerview.setLayoutManager(new LinearLayoutManager(ViewServiceBook.this));
                            recyclerview.setAdapter(serviceAdapter);
                        }
                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                            Toast.makeText(ViewServiceBook.this, "Failed to load services: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });

            btnBook.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    List<Service> selectedServices = serviceAdapter.getSelectedItems();
                    if(selectedServices.isEmpty()) {
                        showToast("Please select at least one service.");
                    }
                    else {
                        Intent i = new Intent(ViewServiceBook.this, BookingTImeSloat.class);
                        i.putExtra("Modal", (Serializable) selectedServices);
                        startActivity(i);
                    }
                }
            });

        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
