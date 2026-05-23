package com.example.salon_app_6.Customer;

import android.app.Activity;
import android.content.Intent;
import android.icu.text.SimpleDateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.salon_app_6.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DeletedBookingAdapter extends RecyclerView.Adapter<DeletedBookingAdapter.ViewHolder> {

    private Activity activity;
    private List<BookingHistory> historyList;

    public DeletedBookingAdapter(Activity activity, List<BookingHistory> historyList) {
        this.activity = activity;
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.completer_booking_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingHistory bookingHistory = historyList.get(position);
        Intent intent = new Intent(activity, CompletedAndCancelledBookingDetails.class);

        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
        DatabaseReference salonRef = firebaseDatabase.getReference("users").child(bookingHistory.getSaloonId());
        salonRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String saloonName = dataSnapshot.child("shopname").getValue(String.class);
                    String image = dataSnapshot.child("shopimage").child("0").getValue(String.class);
                    String address = dataSnapshot.child("shopaddress").getValue(String.class);

                    if (saloonName != null && image != null && address != null) {
                        holder.saloonName.setText(saloonName);
                        Glide.with(activity).load(image).into(holder.serviceImage);
                        intent.putExtra("saloonName", saloonName);
                        intent.putExtra("saloonImage", image);
                        intent.putExtra("address", address);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
            }
        });

        String[] name = bookingHistory.getNameAll().split("/");
        String[] price = bookingHistory.getPriceAll().split("/");

        StringBuilder builder = new StringBuilder();
        int total = 0;
        for (int i = 0; i < name.length; i++) {
            builder.append(name[i]).append("\n");
            try {
                total += Integer.parseInt(price[i]);
                intent.putExtra("servicePriceAll", String.valueOf(total));
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        String originalDate = bookingHistory.getBookDate();
        String newDateFormat = "";

        SimpleDateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            Date date = originalFormat.parse(originalDate);
            SimpleDateFormat newFormat = new SimpleDateFormat("dd, MMM yyyy", Locale.getDefault());
            newDateFormat = newFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        holder.dateOfService.setText(newDateFormat);
        intent.putExtra("bookingDate", newDateFormat);
        holder.timeOfService.setText(bookingHistory.getStartTime());
        intent.putExtra("bookingSloat", bookingHistory.getStartTime());
        intent.putExtra("bookingId", bookingHistory.getBid());
        intent.putExtra("serviceNameAll", builder.toString().replaceAll("/", ","));

        holder.txtviewservice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int position = holder.getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    activity.startActivity(intent);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView saloonName, dateOfService, timeOfService, txtviewservice;
        ImageView serviceImage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            saloonName = itemView.findViewById(R.id.saloonName);
            dateOfService = itemView.findViewById(R.id.dateOfService);
            timeOfService = itemView.findViewById(R.id.timeOfService);
            serviceImage = itemView.findViewById(R.id.serviceImage);
            txtviewservice = itemView.findViewById(R.id.txtviewservice);
        }
    }
}
