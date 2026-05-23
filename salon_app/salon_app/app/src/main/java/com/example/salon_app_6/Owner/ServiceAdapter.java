package com.example.salon_app_6.Owner;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.bumptech.glide.Glide;
import com.example.salon_app_6.Models.Service;
import com.example.salon_app_6.R;
import java.io.Serializable;
import java.util.List;
public class ServiceAdapter extends  RecyclerView.Adapter<ServiceAdapter.ViewHolder>
{
    private static Activity activity;
    private static List<Service> serviceList;
    public ServiceAdapter(Activity activity, List<Service> serviceList)
    {
        this.activity=activity;
        this.serviceList=serviceList;
    }

    public ServiceAdapter(List<Service> serviceList) {
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType)
    {
        View view=LayoutInflater.from(activity).inflate(R.layout.view_service_ui,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, @SuppressLint("RecyclerView") int position)
    {
        holder.textName.setText(serviceList.get(position).getName());
        holder.textPrice.setText("₹ "+serviceList.get(position).getPrice());
        holder.textTime.setText(serviceList.get(position).getTime());
        if (activity != null) {
            Glide.with(activity)
                    .load(serviceList.get(position).getImage())
                    .into(holder.imageView);
        }

        holder.txtviewservice.setOnClickListener(view -> {

            Intent i = new Intent(activity,serviceDetails.class);
            i.putExtra("Modal", (Serializable) serviceList.get(position));
            activity.startActivity(i);
        });
        holder.itemView.setOnClickListener(view -> {
            Intent i = new Intent(activity,serviceDetails.class);
            i.putExtra("Modal", (Serializable) serviceList.get(position));
            activity.startActivity(i);
        });
    }

    @Override
    public int getItemCount()
    {
        return serviceList.size();
    }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView imageView;
        public TextView textName,textTime,textPrice,txtviewservice;
        public ViewHolder(View itemView)
        {
            super(itemView);
            imageView = itemView.findViewById(R.id.serviceImage);
            textName = itemView.findViewById(R.id.textName);
            textTime = itemView.findViewById(R.id.textTime);
            textPrice = itemView.findViewById(R.id.textPrice);
            txtviewservice = itemView.findViewById(R.id.txtviewservice);
        }
    }
}