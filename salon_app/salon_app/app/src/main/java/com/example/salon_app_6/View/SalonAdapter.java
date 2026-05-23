package com.example.salon_app_6.View;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.salon_app_6.Customer.advertaize;
import com.example.salon_app_6.Customer.salonDetails;
import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SalonAdapter extends RecyclerView.Adapter<SalonAdapter.SalonViewHolder> {

    private Activity context;
    private List<UserDetails> salonList;
    private InterstitialAd mInterstitialAd;
    public SalonAdapter(Activity context, List<UserDetails> salonList) {
        this.context = context;
        this.salonList = salonList;
    }

    @NonNull
    @Override
    public SalonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.salonrecyclerview, parent, false);
        return new SalonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SalonViewHolder holder, @SuppressLint("RecyclerView") int position) {
        UserDetails salon = salonList.get(position);
        if (salon != null) {
            holder.salonNameTextView.setText(salon.getShopname());
            holder.salonAddressTextView.setText(salon.getShopaddress());
            holder.salonRatingTextView.setText(String.format("%.1f", salon.getAverageRating()));
//            fetchAndDisplayAverageRating(salon.getOid(), holder.salonRatingTextView);
            String formattedDistance = String.format(Locale.getDefault(), "%.1f", salon.getDistance());

            holder.salonKm.setText(formattedDistance+"KM");

            if (salon.getOneImg() != null && !salon.getOneImg().isEmpty()) {
                Glide.with(context)
                        .load(salon.getOneImg())
                        .into(holder.salonImageView);
            } else {
                holder.salonImageView.setImageResource(R.drawable.noimage);
            }

            holder.itemCard.setOnClickListener(view -> {

                AdRequest adRequest = new AdRequest.Builder().build();
                InterstitialAd.load(context, "ca-app-pub-3940256099942544/1033173712", adRequest,
                        new InterstitialAdLoadCallback() {
                            @Override
                            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                                // The mInterstitialAd reference will be null until
                                // an ad is loaded.
                                mInterstitialAd = interstitialAd;
                                Log.i(TAG, "onAdLoaded");
                            }

                            @Override
                            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                                // Handle the error
                                Log.d(TAG, loadAdError.toString());
                                mInterstitialAd = null;
                            }
                        });
                if (mInterstitialAd != null) {
                    mInterstitialAd.show(context);

                    Intent i = new Intent(context, salonDetails.class);
                    i.putExtra("Modal", salon);
                    context.startActivity(i);
                } else {
                    Log.d("TAG", "The interstitial ad wasn't ready yet.");
                }

            });

            DatabaseReference likeRef = FirebaseDatabase.getInstance().getReference("users")
                    .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                    .child("LikedSaloon");

            likeRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    List<String> sidList = new ArrayList<>();
                    for (DataSnapshot childSnapshot : dataSnapshot.getChildren()) {
                        String sid = childSnapshot.child("sid").getValue(String.class);
                        sidList.add(sid);
                        if (sidList.contains(salon.getOid())) {
                            holder.heartIcon.setImageResource(R.drawable.heart_filled);
                            holder.heartIcon.setColorFilter(ContextCompat.getColor(context, R.color.heart), PorterDuff.Mode.SRC_IN);
                        } else {
                            holder.heartIcon.setImageResource(R.drawable.heart_blank);
                            holder.heartIcon.setColorFilter(ContextCompat.getColor(context, android.R.color.white), PorterDuff.Mode.SRC_IN);
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    // Handle onCancelled event
                }
            });

            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users")
                    .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                    .child("LikedSaloon");

            holder.heartIcon.setOnClickListener(view -> {
                final String saloonId = salon.getOid();

                userRef.orderByChild("sid").equalTo(saloonId).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if (!dataSnapshot.exists()) {
                            Map<String, Object> likedSaloonData = new HashMap<>();
                            likedSaloonData.put("sid", saloonId);
                            userRef.push().setValue(likedSaloonData)
                                    .addOnSuccessListener(aVoid -> {
                                        holder.heartIcon.setImageResource(R.drawable.heart_filled);
                                        holder.heartIcon.setColorFilter(ContextCompat.getColor(context, R.color.heart), PorterDuff.Mode.SRC_IN);
                                    })
                                    .addOnFailureListener(e -> {
                                        // Handle failure
                                    });
                        } else {
                            for (DataSnapshot childSnapshot : dataSnapshot.getChildren()) {
                                childSnapshot.getRef().removeValue()
                                        .addOnSuccessListener(aVoid -> {
                                            holder.heartIcon.setImageResource(R.drawable.heart_blank);
                                            holder.heartIcon.setColorFilter(ContextCompat.getColor(context, android.R.color.white), PorterDuff.Mode.SRC_IN);
                                        })
                                        .addOnFailureListener(e -> {
                                            // Handle failure
                                        });
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        // Handle onCancelled event
                    }
                });
            });
        }
    }
    @Override
    public int getItemCount() {
        return salonList.size();
    }

    public static class SalonViewHolder extends RecyclerView.ViewHolder {
        ImageView salonImageView, heartIcon;
        TextView salonNameTextView;
        TextView salonAddressTextView,salonkm;
        TextView salonRatingTextView;
        TextView salonKm;
        public CardView itemCard;

        public SalonViewHolder(@NonNull View itemView) {
            super(itemView);
            salonImageView = itemView.findViewById(R.id.salonimage);
            salonNameTextView = itemView.findViewById(R.id.salonname);
            salonAddressTextView = itemView.findViewById(R.id.salonaddress);
            salonRatingTextView = itemView.findViewById(R.id.salonrating);
            salonKm = itemView.findViewById(R.id.salonkm);
            itemCard = itemView.findViewById(R.id.cardSaloon);
            heartIcon = itemView.findViewById(R.id.heartIcon);
        }
    }


//    private void fetchAndDisplayAverageRating(String salonId, TextView salonRatingTextView) {
//        DatabaseReference ratingRef = FirebaseDatabase.getInstance().getReference("users")
//                .child(salonId).child("rating");
//
//        ratingRef.addValueEventListener(new ValueEventListener() {
//            @Override
//            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
//                float totalRating = 0;
//                int ratingCount = 0;
//                if (dataSnapshot.exists()) {
//                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
//                        int ratingValue = Integer.parseInt(snapshot.getKey());
//                        int count = snapshot.getValue(Integer.class);
//
//                        // Add to totalRating based on the count and value
//                        totalRating += ratingValue * count;
//
//                        // Increment ratingCount based on the count
//                        ratingCount += count;
//                    }
//                    if (ratingCount > 0) {
//                        float averageRating = totalRating / ratingCount;
//                        salonRatingTextView.setText(String.format("%.1f", averageRating));
//                    }
//                }
//            }
//
//            @Override
//            public void onCancelled(@NonNull DatabaseError databaseError) {
//                // Handle database error
//            }
//        });
//    }

}