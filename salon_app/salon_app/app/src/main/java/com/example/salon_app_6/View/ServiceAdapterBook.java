package com.example.salon_app_6.View;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.salon_app_6.Customer.ServiceDetailsCustomer;
import com.example.salon_app_6.Models.Service;
import com.example.salon_app_6.R;
import com.google.android.material.card.MaterialCardView;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ServiceAdapterBook extends RecyclerView.Adapter<ServiceAdapterBook.ViewHolder> {
    private final Activity activity;
    private final List<Service> serviceList;
    private final Set<Integer> selectedPositions = new HashSet<>();
    private final OnItemClickListener onItemClickListener;

    public ServiceAdapterBook(Activity activity, List<Service> serviceList, OnItemClickListener onItemClickListener) {
        this.activity = activity;
        this.serviceList = serviceList;
        this.onItemClickListener = onItemClickListener;
    }

    public interface OnItemClickListener {
        void onItemClicked(Service service);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(activity).inflate(R.layout.view_book_service, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Service service = serviceList.get(position);

        holder.textName.setText(service.getName());
        holder.textPrice.setText("₹ " + service.getPrice());
        holder.textTime.setText(service.getTime());

        // Load image using Glide
        Glide.with(activity)
                .load(service.getImage())
                .into(holder.imageView);

        // Open service details activity
        holder.txtviewservice.setOnClickListener(view -> {
            Intent intent = new Intent(activity, ServiceDetailsCustomer.class);
            intent.putExtra("Modal", (Serializable) service);
            activity.startActivity(intent);
        });

        // Toggle selection on card click
        holder.itemCard.setChecked(selectedPositions.contains(position));
        holder.itemCard.setOnClickListener(view -> {
            if (selectedPositions.contains(position)) {
                selectedPositions.remove(position);
            } else {
                selectedPositions.add(position);
            }
            notifyItemChanged(position);
        });
    }

    public List<Service> getSelectedItems() {
        List<Service> selectedServices = new ArrayList<>();
        for (int position : selectedPositions) {
            selectedServices.add(serviceList.get(position));
        }
        return selectedServices;
    }

    @Override
    public int getItemCount() {
        return serviceList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView imageView;
        public TextView textName, textTime, textPrice, txtviewservice;
        public MaterialCardView itemCard;

        public ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.serviceImage);
            textName = itemView.findViewById(R.id.textName);
            textTime = itemView.findViewById(R.id.textTime);
            textPrice = itemView.findViewById(R.id.textPrice);
            txtviewservice = itemView.findViewById(R.id.txtviewservice);
            itemCard = itemView.findViewById(R.id.itemCard);
        }
    }

}
