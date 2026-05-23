package com.example.salon_app_6.Customer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.salon_app_6.Models.Review;
import com.example.salon_app_6.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class reviewsFragment extends Fragment {

    private FirebaseUser auth;
    private DatabaseReference ratingsRef;
    private DatabaseReference reviewsRef;
    private ProgressBar[] progressBars = new ProgressBar[5];
    private TextView averageRatingTextView;
    private String salonId;
    private EditText reviewEditText;
    private RecyclerView reviewsRecyclerView;
    private ReviewsAdapter reviewsAdapter;
    private List<Review> reviewList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reviews, container, false);

        Bundle args = getArguments();
        if (args != null) {
            salonId = args.getString("SalonId");
        }

        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        auth = mAuth.getCurrentUser();

        if (auth == null) {
            return view;
        }

        FirebaseDatabase database = FirebaseDatabase.getInstance();
        ratingsRef = database.getReference("users").child(salonId).child("rating");
        reviewsRef = database.getReference("SalonReviews").child(salonId);

        RatingBar ratingBar = view.findViewById(R.id.addratting);
        reviewEditText = view.findViewById(R.id.reviewEditText);

        averageRatingTextView = view.findViewById(R.id.avg);

        progressBars[0] = view.findViewById(R.id.star1);
        progressBars[1] = view.findViewById(R.id.star2);
        progressBars[2] = view.findViewById(R.id.star3);
        progressBars[3] = view.findViewById(R.id.star4);
        progressBars[4] = view.findViewById(R.id.star5);

        ratingBar.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                float roundedRating = Math.round(rating * 2) / 2.0f;
                storeRating(roundedRating);
            }
        });

        view.findViewById(R.id.sendButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String review = reviewEditText.getText().toString().trim();
                if (!review.isEmpty()) {
                    storeReview(review);
                } else {
                    Toast.makeText(getContext(), "Please write a review", Toast.LENGTH_SHORT).show();
                }
            }
        });

        reviewsRecyclerView = view.findViewById(R.id.reviewsRecyclerView);
        reviewList = new ArrayList<>();
        reviewsAdapter = new ReviewsAdapter(reviewList);
        reviewsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        reviewsRecyclerView.setAdapter(reviewsAdapter);

        loadRatingsAndCalculateAverage();
        loadReviews();

        return view;
    }

    private void loadRatingsAndCalculateAverage() {
        ratingsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    float totalSum = 0;
                    int totalCount = 0;

                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        float rating = Float.parseFloat(snapshot.getKey());
                        int count = snapshot.getValue(Integer.class);
                        totalSum += rating * count;
                        totalCount += count;
                    }

                    float averageRating = totalCount > 0 ? totalSum / totalCount : 0;

                    updateProgressBars(totalSum, totalCount);
                    averageRatingTextView.setText(String.format("%.1f", averageRating));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(getContext(), "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateProgressBars(float totalSum, int totalCount) {
        float averageRating = totalCount > 0 ? totalSum / totalCount : 0;
        float averagePercentage = averageRating * 20;

        for (int i = 0; i < progressBars.length; i++) {
            final int ratingIndex = i + 1;
            DatabaseReference ratingNodeRef = ratingsRef.child(String.valueOf(ratingIndex));
            ratingNodeRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        int ratingCount = dataSnapshot.getValue(Integer.class);
                        int progress = (int) ((ratingCount / (float) totalCount) * averagePercentage);
                        progressBars[ratingIndex - 1].setProgress(progress);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Toast.makeText(getContext(), "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void storeRating(float rating) {
        if (auth == null) {
            return;
        }

        String userId = auth.getUid();

        // Convert the float rating to an integer representation
        int ratingInt = (int) rating;

        ratingsRef.child(String.valueOf(ratingInt)).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                int count = dataSnapshot.exists() ? dataSnapshot.getValue(Integer.class) : 0;
                ratingsRef.child(String.valueOf(ratingInt)).setValue(count + 1)
                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void aVoid) {
                                Toast.makeText(getContext(), "Rating submitted successfully", Toast.LENGTH_SHORT).show();
                                loadRatingsAndCalculateAverage();
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Toast.makeText(getContext(), "Failed to submit rating", Toast.LENGTH_SHORT).show();
                            }
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(getContext(), "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void storeReview(String review) {
        if (auth == null) {
            return;
        }

        String userId = auth.getUid();

        DatabaseReference userReviewsRef = reviewsRef.child(userId).push();

        Map<String, Object> reviewMap = new HashMap<>();
        reviewMap.put("userId", userId);
        reviewMap.put("review", review);

        userReviewsRef.setValue(reviewMap)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(getContext(), "Review submitted successfully", Toast.LENGTH_SHORT).show();
                        reviewEditText.setText("");
                        loadReviews();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(getContext(), "Failed to submit review", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadReviews() {
        reviewsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                reviewList.clear();
                for (DataSnapshot salonSnapshot : dataSnapshot.getChildren()) {
                    for (DataSnapshot reviewSnapshot : salonSnapshot.getChildren()) {
                        String userId = reviewSnapshot.child("userId").getValue(String.class);
                        String review = reviewSnapshot.child("review").getValue(String.class);
                        reviewList.add(new Review(userId, review));
                    }
                }
                reviewsAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(getContext(), "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}