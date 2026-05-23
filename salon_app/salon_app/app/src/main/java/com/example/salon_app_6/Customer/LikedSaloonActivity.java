package com.example.salon_app_6.Customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.salon_app_6.Models.GetToken;
import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class LikedSaloonActivity extends AppCompatActivity {
    List<UserDetails> userList = new ArrayList<>();
    RecyclerView recyclerView;
    FirebaseDatabase firebaseDatabase;
    DatabaseReference userRef;
    private FirebaseAuth auth;
    ImageView imgBack;
    List<String> sidList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liked_saloon);
        recyclerView = findViewById(R.id.recyclerviewsaloon);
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
            Toast.makeText(LikedSaloonActivity.this, "Something wrong: User details not available", Toast.LENGTH_SHORT).show();
        } else {
            fetchLikedSaloonIds();
        }
    }

    private void fetchLikedSaloonIds() {
        DatabaseReference likeRef = FirebaseDatabase.getInstance().getReference("users").child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child("LikedSaloon");
        likeRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot childSnapshot : dataSnapshot.getChildren()) {
                    String sid = childSnapshot.child("sid").getValue(String.class);
                    if (sid != null) {
                        sidList.add(sid);
                    }
                }
                fetchSaloonData();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(LikedSaloonActivity.this, "Failed to load liked saloon data: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchSaloonData() {
        DatabaseReference userRef = firebaseDatabase.getReference("users");
        userRef.orderByChild("usertype").equalTo(1).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userList.clear();
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    UserDetails user = userSnapshot.getValue(UserDetails.class);
                    if (user != null) {
                        String imageUrl = null;
                        if (userSnapshot.child("shopimage").exists()) {
                            imageUrl = userSnapshot.child("shopimage").child("0").getValue(String.class);
                        }
                        String contact = userSnapshot.child("shopcontact").getValue(String.class);
                        String saloonId = userSnapshot.child("oid").getValue(String.class);
                        if (saloonId != null && sidList.contains(saloonId)) {
                            if (imageUrl != null) {
                                user.setOneImage(imageUrl);
                            }
                            user.setUsercontact(contact);
//                            GetToken.retrieveFCMToken(new GetToken.TokenCallback() {
//                                @Override
//                                public void onTokenReceived(String token) {
//                                    user.setToken(token);
//                                }
//                            });
                            userList.add(user);
                        }
                    }
                }

                LikedSaloonAdapter salonAdapter = new LikedSaloonAdapter(LikedSaloonActivity.this, userList);
                recyclerView.setLayoutManager(new LinearLayoutManager(LikedSaloonActivity.this));
                recyclerView.setAdapter(salonAdapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LikedSaloonActivity.this, "Failed to load user data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
