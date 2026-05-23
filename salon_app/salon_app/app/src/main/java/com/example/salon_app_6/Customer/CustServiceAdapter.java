package com.example.salon_app_6.Customer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.salon_app_6.Models.Service;
import com.example.salon_app_6.R;

import java.util.List;

public class CustServiceAdapter extends RecyclerView.Adapter<CustServiceAdapter.ServiceViewHolder> {

    private List<Service> serviceList;

    public CustServiceAdapter(List<Service> serviceList) {
        this.serviceList = serviceList;
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.service_list, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        Service service = serviceList.get(position);
        holder.bind(service);
    }

    @Override
    public int getItemCount() {
        return serviceList.size();
    }

    public static class ServiceViewHolder extends RecyclerView.ViewHolder {

        private ImageView serviceImageView;
        private TextView serviceNameTextView;
        private TextView serviceDescriptionTextView;

        public ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            serviceImageView = itemView.findViewById(R.id.servimg);
            serviceNameTextView = itemView.findViewById(R.id.servname);
        }

        public void bind(Service service) {
            // Load and set the service image
            Glide.with(itemView.getContext())
                    .load(service.getImage())
                    .placeholder(R.drawable.home)
                    .into(serviceImageView);

            serviceNameTextView.setText(service.getName());
        }
    }
}