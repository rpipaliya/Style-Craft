package com.example.salon_app_6.View;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.salon_app_6.Customer.salonDetails;
import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;

import java.util.List;

public class SeeAllSaloonAdapter extends RecyclerView.Adapter<SeeAllSaloonAdapter.SalonViewHolder> {

    private final Activity context;
    private final List<UserDetails> salonList;

    public SeeAllSaloonAdapter(Activity context, List<UserDetails> salonList) {
        this.context = context;
        this.salonList = salonList;
    }

    @NonNull
    @Override
    public SalonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.see_all_saloon_layout, parent, false);
        return new SalonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SalonViewHolder holder, @SuppressLint("RecyclerView") int position) {
        UserDetails salon = salonList.get(position);

        if (salon != null) {
            holder.salonNameTextView.setText(salon.getShopname());
            holder.salonAddressTextView.setText(salon.getShopaddress());

            // Load image using Glide
            if (salon.getOneImg() != null) {
                Glide.with(context)
                        .load(salon.getOneImg())
                        .into(holder.salonImageView);
            }

            holder.itemView.setOnClickListener(v -> {
                // Open salon details page on card view click
                Intent intent = new Intent(context, salonDetails.class);
                Bundle bundle = new Bundle();
                bundle.putSerializable("Modal", salon);
                intent.putExtras(bundle);
                context.startActivity(intent);
            });
        }
    }

    @Override
    public int getItemCount() {
        return salonList.size();
    }

    public static class SalonViewHolder extends RecyclerView.ViewHolder {
        ImageView salonImageView;
        TextView salonNameTextView;
        TextView salonAddressTextView;

        public SalonViewHolder(@NonNull View itemView) {
            super(itemView);
            salonImageView = itemView.findViewById(R.id.salonimage);
            salonNameTextView = itemView.findViewById(R.id.salonname);
            salonAddressTextView = itemView.findViewById(R.id.salonaddress);
        }
    }
}
