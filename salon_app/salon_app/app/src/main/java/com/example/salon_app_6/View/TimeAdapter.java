package com.example.salon_app_6.View;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.salon_app_6.Customer.BillOfService;
import com.example.salon_app_6.Customer.BookingTImeSloat;
import com.example.salon_app_6.Models.Time;
import com.example.salon_app_6.R;

import java.util.List;

public class TimeAdapter extends RecyclerView.Adapter<TimeAdapter.ViewHolder> {
    private Activity activity;
    private List<Time> timeList;
    private OnItemClickListener onItemClickListener;

    public TimeAdapter(Activity activity, List<Time> timeList) {
        this.activity = activity;
        this.timeList = timeList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(activity).inflate(R.layout.time_sloats, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Time time = timeList.get(position);
        holder.txtTime.setText(time.getHours() + ":" + time.getMinutes()+" "+time.getAmPm());


        holder.txtTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(time.getAmPm().equals("PM"))
                {
                    int timeHours = time.getHours()+12;
                    Intent i = new Intent(activity,BillOfService.class);
                    i.putExtra("databaseTime",timeHours+":"+time.getMinutes());
                    i.putExtra("showableTime",time.getHours() + ":" + time.getMinutes()+" "+time.getAmPm());
                    activity.startActivity(i);
                }
                else
                {
                    int timeHours = time.getHours();
                    Intent i = new Intent(activity,BillOfService.class);
                    i.putExtra("databaseTime",timeHours+":"+time.getMinutes());
                    i.putExtra("showableTime",time.getHours() + ":" + time.getMinutes()+" "+time.getAmPm());
                    activity.startActivity(i);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return timeList.size();
    }

    public void setOnItemClickListener(OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    public List<Time> getTimeList() {
        return timeList;
    }

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView txtTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTime = itemView.findViewById(R.id.txtTime);
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            int adapterPosition = getAdapterPosition();
            if (adapterPosition != RecyclerView.NO_POSITION && onItemClickListener != null) {
                onItemClickListener.onItemClick(adapterPosition);
            }
        }
    }
}
