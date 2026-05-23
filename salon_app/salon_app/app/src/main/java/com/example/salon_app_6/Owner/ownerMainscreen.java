package com.example.salon_app_6.Owner;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.example.salon_app_6.Models.GetToken;
import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.example.salon_app_6.SigninPage;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import me.ibrahimsn.lib.OnItemSelectedListener;
import me.ibrahimsn.lib.SmoothBottomBar;

public class ownerMainscreen extends AppCompatActivity {

    ImageView profileButton;
    private FirebaseAuth auth;
    SmoothBottomBar smoothBottomBar;
    private DatabaseReference userRef;

    FirebaseAuth mAuth = FirebaseAuth.getInstance();
    FirebaseUser user = mAuth.getCurrentUser();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_mainscreen);
        profileButton = findViewById(R.id.profile);
        profileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(ownerMainscreen.this, ownerProfile.class);
                startActivity(i);
            }
        });
        String userId = user.getUid();
        userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);
        setCurrentUserProfileImage();
        updateToken();


        smoothBottomBar = findViewById(R.id.bottomBar);
        smoothBottomBar.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public boolean onItemSelect(int i) {
                switch (i) {
                    case 0:
                        replace(new DashBoard());
                        break;
                    case 1:
                        replace(new viewService());
                        break;
                    case 2:
                        replace(new AllBookingFragment());
                        break;
                    case 3:
                        replace(new OwnerReportsFragment());
                        break;
                    case 4:
                        replace(new SettingsActivity());
                        break;
                    default:
                        new DashBoard();
                        break;
                }
                return true;
            }
        });

        auth = FirebaseAuth.getInstance();

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.frame_layout, new DashBoard())
                .commit();
    }

    private void showLogoutConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Logout");
        builder.setMessage("Are you sure you want to logout?");
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                auth.signOut();
                SharedPreferences pref = getSharedPreferences("login", MODE_PRIVATE);
                SharedPreferences.Editor editor = pref.edit();
                editor.clear();
                editor.apply();
                Intent i = new Intent(ownerMainscreen.this, SigninPage.class);
                startActivity(i);
            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    private void replace(Fragment fragment) {
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.commit();
    }

    private void updateToken() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            GetToken.retrieveFCMToken(new GetToken.TokenCallback() {
                @Override
                public void onTokenReceived(String token) {
                    DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users");
                    String uid = currentUser.getUid();
                    databaseReference.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            dataSnapshot.getRef().child("token").setValue(token);
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                            Log.d("User", databaseError.getMessage());
                        }
                    });
                }
            });
        }
    }


    private void setCurrentUserProfileImage() {
        if (user != null) {
            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    UserDetails userDetails = dataSnapshot.getValue(UserDetails.class);

                    if (userDetails != null) {
                        String profileImageUrl = userDetails.getProfileImageUrl();

                        Log.d("ProfileImage", "Profile Image URL: " + profileImageUrl);

                        RequestOptions requestOptions = new RequestOptions();

                        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                            Glide.with(ownerMainscreen.this)
                                    .load(profileImageUrl)
                                    .apply(requestOptions)
                                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                                    .skipMemoryCache(true)
                                    .into(profileButton);
                        } else {
                            // If the user's profile image URL is not available, you can set a default image
                            Log.d("ProfileImage", "Default Image");
                            Glide.with(ownerMainscreen.this)
                                    .load(R.drawable.profile_icon)  // Replace with your default drawable
                                    .apply(requestOptions)
                                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                                    .skipMemoryCache(true)
                                    .into(profileButton);
                        }
                    } else {
                        Log.d("ProfileImage", "UserDetails is null");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Log.d("ProfileImage", "Database Error: " + databaseError.getMessage());
                }
            });
        } else {
            Log.d("ProfileImage", "User is null");
        }
    }

}
