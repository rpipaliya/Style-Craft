package com.example.salon_app_6.Customer;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

public class LikedSaloonAdapter extends RecyclerView.Adapter<LikedSaloonAdapter.SalonViewHolder> {

    private Activity context;
    private List<UserDetails> salonList;
    private DatabaseReference userRef;

    public LikedSaloonAdapter(Activity context, List<UserDetails> salonList) {
        this.context = context;
        this.salonList = salonList;
        this.userRef = FirebaseDatabase.getInstance().getReference("users")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .child("LikedSaloon");
    }

    @NonNull
    @Override
    public SalonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.liked_saloon_layout, parent, false);
        return new SalonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SalonViewHolder holder, int position) {
        UserDetails salon = salonList.get(position);

        if (salon != null) {
            holder.salonNameTextView.setText(salon.getShopname());
            holder.salonAddressTextView.setText(salon.getShopaddress());

            // Load salon image
            Glide.with(context)
                    .load(salon.getOneImg())
                    .diskCacheStrategy(DiskCacheStrategy.ALL) // Cache image on disk
                    .into(holder.salonImageView);

            // Set heart icon based on like status
            setHeartIcon(holder, salon.getOid());

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent i = new Intent(context, salonDetails.class);
                    i.putExtra("Modal", salon);
                    context.startActivity(i);
                }
            });

            final String saloonId = salon.getOid();

            holder.heartIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    toggleLikeStatus(holder, saloonId);
                }
            });
        }
    }

    private void setHeartIcon(SalonViewHolder holder, String saloonId) {
        userRef.orderByChild("sid").equalTo(saloonId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    holder.heartIcon.setImageResource(R.drawable.heart_filled);
                } else {
                    holder.heartIcon.setImageResource(R.drawable.heart_blank);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(context, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleLikeStatus(SalonViewHolder holder, String saloonId) {
        userRef.orderByChild("sid").equalTo(saloonId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    snapshot.getRef().removeValue()
                            .addOnSuccessListener(aVoid -> holder.heartIcon.setImageResource(R.drawable.heart_blank))
                            .addOnFailureListener(e -> Toast.makeText(context, "Failed to remove liked salon: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                } else {
                    userRef.push().child("sid").setValue(saloonId)
                            .addOnSuccessListener(aVoid -> holder.heartIcon.setImageResource(R.drawable.heart_filled))
                            .addOnFailureListener(e -> Toast.makeText(context, "Failed to add liked salon: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(context, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return salonList.size();
    }

    public static class SalonViewHolder extends RecyclerView.ViewHolder {
        ImageView salonImageView, heartIcon;
        TextView salonNameTextView, salonAddressTextView;

        public SalonViewHolder(@NonNull View itemView) {
            super(itemView);
            salonImageView = itemView.findViewById(R.id.salonimage);
            salonNameTextView = itemView.findViewById(R.id.salonname);
            salonAddressTextView = itemView.findViewById(R.id.salonaddress);
            heartIcon = itemView.findViewById(R.id.heartIcon);
        }
    }
}
