package com.example.salon_app_6.Customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.media.Image;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.example.salon_app_6.View.SalonAdapter;
import com.example.salon_app_6.View.SeeAllSaloonAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class SeeAllSaloon extends AppCompatActivity {
    List<UserDetails> userList = new ArrayList<>();
    RecyclerView recyclerview;
    FirebaseDatabase firebaseDatabase;
    DatabaseReference userRef;
    private FirebaseAuth auth;
    ImageView imgBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_see_all_saloon);
        recyclerview = findViewById(R.id.recyclerviewsaloon);
        imgBack = findViewById(R.id.imgBack);
        firebaseDatabase = FirebaseDatabase.getInstance();
        auth = FirebaseAuth.getInstance();
        FirebaseUser firebaseUser = auth.getCurrentUser();
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        if (firebaseUser == null) {
            Toast.makeText(SeeAllSaloon.this, "Something wrong: User details not available", Toast.LENGTH_SHORT).show();
        } else {
//            showUserProfile(firebaseUser);
        }

        // Assuming recyclerview is your RecyclerView instance
        LinearLayoutManager layoutManager = new LinearLayoutManager(SeeAllSaloon.this, LinearLayoutManager.VERTICAL, false);
        recyclerview.setLayoutManager(layoutManager);
        DatabaseReference userRef = firebaseDatabase.getReference("users");
        userRef.orderByChild("usertype").equalTo(1).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userList.clear();
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    UserDetails user = userSnapshot.getValue(UserDetails.class);
                    if (user != null) {
                        String imageUrl = userSnapshot.child("shopimage").child("0").getValue(String.class);
                        String contact = userSnapshot.child("shopcontact").getValue(String.class);
                        user.setOneImage(imageUrl);
                        user.setUsercontact(contact);
                        userList.add(user);
                    }
                }
                SeeAllSaloonAdapter salonAdapter = new SeeAllSaloonAdapter(SeeAllSaloon.this, userList);
                recyclerview.setAdapter(salonAdapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SeeAllSaloon.this, "Failed to load user data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}