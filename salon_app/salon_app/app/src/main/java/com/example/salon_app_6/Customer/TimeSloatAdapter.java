package com.example.salon_app_6.Customer;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.salon_app_6.R;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class TimeSloatAdapter extends RecyclerView.Adapter<TimeSloatAdapter.ViewHolder> {
    private Activity activity;
    private List<TimeSloat> timeList;
    private int selectedPosition = RecyclerView.NO_POSITION;

    public TimeSloatAdapter(Activity activity, List<TimeSloat> timeList) {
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
        TimeSloat timeSloat = timeList.get(position);
        holder.txtTime.setText(timeSloat.getTime());

    }

    @Override
    public int getItemCount() {
        return timeList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public TextView txtTime;
        public MaterialCardView card;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTime = itemView.findViewById(R.id.txtTime);
            card = itemView.findViewById(R.id.card);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    notifyItemChanged(selectedPosition);
                    selectedPosition = position;
                    notifyItemChanged(selectedPosition);

                    if (selectedPosition != RecyclerView.NO_POSITION) {
                        TimeSloat selectedTimeSloat = timeList.get(selectedPosition);
                    }
                }
            });
        }
    }
}
