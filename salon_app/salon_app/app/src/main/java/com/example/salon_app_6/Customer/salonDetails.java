package com.example.salon_app_6.Customer;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.bumptech.glide.Glide;
import com.example.salon_app_6.Customer.aboutFragment;
import com.example.salon_app_6.Customer.photosFragment;
import com.example.salon_app_6.Customer.reviewsFragment;
import com.example.salon_app_6.Models.Service;
import com.example.salon_app_6.Customer.CustServiceAdapter;
import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class salonDetails extends AppCompatActivity {
    TabLayout tabLayout;
    ViewPager viewPager;
    UserDetails userDetails;
    ImageView salonimg;
    TextView salonname, averageRatingTextView;
    ImageButton btncontact, btnlocation;
    Button btnBook;
    DatabaseReference ratingsRef;
    DatabaseReference servicesRef;
    ImageView btnWeb, btnLocation, btnCall, btnShare;
    TextView txtKm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_salon_details);

        userDetails = (UserDetails) getIntent().getSerializableExtra("Modal");
        txtKm = findViewById(R.id.txtKm);


        btnBook = findViewById(R.id.btnBook);
        averageRatingTextView = findViewById(R.id.avgr);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        salonimg = findViewById(R.id.salonimg);
        salonname = findViewById(R.id.txtSalonName);
        btnWeb = findViewById(R.id.btnweb);


        btnLocation = findViewById(R.id.btnlocation);
        btnLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(salonDetails.this, LocationOfCursaloon.class);
                i.putExtra("salonId", userDetails.getOid());
                startActivity(i);
            }
        });


        btnCall = findViewById(R.id.btncall);
        btnCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle contact button click
                if (userDetails != null && userDetails.getUsercontact() != null) {
                    Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + userDetails.getUsercontact()));
                    startActivity(intent);
                } else {
                    Toast.makeText(salonDetails.this, "Contact information not available", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnShare = findViewById(R.id.btnshare);

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                String shareContent = "Check out this awesome content!";
                shareIntent.putExtra(Intent.EXTRA_TEXT, shareContent);
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Subject of the content");
                String chooserTitle = "Share via";
                Intent chooserIntent = Intent.createChooser(shareIntent, chooserTitle);

                if (shareIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(chooserIntent);
                } else {
                    Toast.makeText(salonDetails.this, "No apps can handle this action", Toast.LENGTH_SHORT).show();
                }

            }
        });


        FirebaseDatabase database = FirebaseDatabase.getInstance();
        ratingsRef = database.getReference("users").child(userDetails.getOid()).child("rating");
        servicesRef = database.getReference("Service").child(userDetails.getOid());

        btnBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(salonDetails.this, ViewServiceBook.class);
                i.putExtra("SaloonId", userDetails.getOid());
                SharedPreferences sharedPreferences = getSharedPreferences("bill", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("SaloonId", userDetails.getOid());
                editor.putString("beutician", userDetails.getBeutician());
                editor.apply();
                startActivity(i);
            }
        });


        if (userDetails != null) {
            salonname.setText(userDetails.getShopname());
            txtKm.setText(String.format("%.1f", userDetails.getDistance()));
            if (userDetails.getOneImg() != null) {
                Glide.with(salonDetails.this).load(userDetails.getOneImg()).into(salonimg);
            } else {
                salonimg.setImageResource(R.drawable.noimage);
            }
        }

        // Add tabs to TabLayout
        tabLayout.addTab(tabLayout.newTab().setText("About"));
        tabLayout.addTab(tabLayout.newTab().setText("Service"));
        tabLayout.addTab(tabLayout.newTab().setText("Review"));
        tabLayout.addTab(tabLayout.newTab().setText("Photos"));
        tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);

        // Set up ViewPager and FragmentPagerAdapter
        final FragmentPagerAdapter adapter = new FragmentPagerAdapter(getSupportFragmentManager(), tabLayout.getTabCount());
        viewPager.setAdapter(adapter);
        viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewPager.setCurrentItem(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        // Fetch and display average rating
        fetchAndDisplayAverageRating();

    }

    // Method to fetch and display average rating
    private void fetchAndDisplayAverageRating() {
        ratingsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                updateAverageRating(dataSnapshot);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle database error
                Toast.makeText(salonDetails.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Method to update average rating
    private void updateAverageRating(DataSnapshot dataSnapshot) {
        float totalRating = 0;
        int ratingCount = 0;

        // Loop through each child of dataSnapshot
        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
            // Get the rating value (1 to 5) and its count
            int ratingValue = Integer.parseInt(snapshot.getKey());
            int count = snapshot.getValue(Integer.class);

            // Add to totalRating based on the count and value
            totalRating += ratingValue * count;

            // Increment ratingCount based on the count
            ratingCount += count;
        }

        // Calculate the average rating if there are ratings available
        if (ratingCount > 0) {
            float averageRating = totalRating / ratingCount;

            // Update the TextView with the fetched average rating
            TextView textView = findViewById(R.id.avgr);
            textView.setText(String.format(Locale.US, "%.1f", averageRating));

            // Update the RatingBar with the fetched average rating
            RatingBar ratingBar = findViewById(R.id.rat);
            ratingBar.setRating(averageRating);

        }
    }


    // Inner FragmentPagerAdapter class
    private class FragmentPagerAdapter extends androidx.fragment.app.FragmentPagerAdapter {
        int tabCount;

        public FragmentPagerAdapter(FragmentManager fm, int tabCount) {
            super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
            this.tabCount = tabCount;
        }

        @Override
        public Fragment getItem(int position) {
            switch (position) {
                case 0:
                    aboutFragment aboutFragment = new aboutFragment();
                    Bundle argsAbout = new Bundle();
                    argsAbout.putSerializable("Modal", userDetails);
                    aboutFragment.setArguments(argsAbout);
                    return aboutFragment;
                case 1:
                    ViewService ViewService = new ViewService();
                    Bundle service = new Bundle();
                    service.putString("SalonId", userDetails.getOid());
                    ViewService.setArguments(service);
                    return ViewService;
                case 2:
                    reviewsFragment reviewsFragment = new reviewsFragment();
                    Bundle argsReview = new Bundle();
                    argsReview.putString("SalonId", userDetails.getOid());
                    reviewsFragment.setArguments(argsReview);
                    return reviewsFragment;
                case 3:
                    photosFragment photosFragment = new photosFragment();
                    Bundle argsPhoto = new Bundle();
                    argsPhoto.putSerializable("Modal", userDetails);
                    photosFragment.setArguments(argsPhoto);
                    return photosFragment;
                default:
                    return null;
            }
        }

        @Override
        public int getCount() {
            return tabCount;
        }
    }
}