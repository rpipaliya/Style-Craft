package com.example.salon_app_6.View;

import android.annotation.SuppressLint;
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
import com.example.salon_app_6.Customer.salonDetails;
import com.example.salon_app_6.Models.Service;
import com.example.salon_app_6.R;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BookSelectedItemAdapter extends RecyclerView.Adapter<BookSelectedItemAdapter.ViewHolder> {
    private Activity activity;
    private List<Service> serviceList;
    private Set<Integer> selectedPositions = new HashSet<>();

    public BookSelectedItemAdapter(Activity activity, List<Service> serviceList) {
        this.activity = activity;
        this.serviceList = serviceList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(activity).inflate(R.layout.show_bookitem_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        Service service = serviceList.get(position);
        if (service != null) {
            holder.textName.setText(service.getName());
            holder.txtPrice.setText("₹" + service.getPrice());
            Glide.with(activity)
                    .load(service.getImage())
                    .into(holder.imageView);


        }


    }

    @Override
    public int getItemCount() {
        return serviceList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView imageView;
        public TextView textName, txtPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imgService);
            textName = itemView.findViewById(R.id.name);
            txtPrice = itemView.findViewById(R.id.price);
        }
    }
}
