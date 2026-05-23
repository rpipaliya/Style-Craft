package com.example.salon_app_6.Owner;

import android.app.Activity;
import android.content.Intent;
import android.icu.text.SimpleDateFormat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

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

public class AllBookingAdapter extends RecyclerView.Adapter<AllBookingAdapter.ViewHolder> {

    private final Activity activity;
    private final List<AllBooking> historyList;

    public AllBookingAdapter(Activity activity, List<AllBooking> historyList) {
        this.activity = activity;
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.all_booking_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AllBooking bookingHistory = historyList.get(position);
        Intent intent = new Intent(activity, OwnerBookingDetails.class);

        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
        DatabaseReference salonRef = firebaseDatabase.getReference("users").child(bookingHistory.getCustName());
        salonRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String namecust = dataSnapshot.child("name").getValue(String.class);
                    String contactcust = dataSnapshot.child("contact").getValue(String.class);

                    if (namecust != null && contactcust != null) {
                        holder.salonName.setText(namecust);
                        holder.mno.setText(contactcust);
                        intent.putExtra("contact", contactcust);
                        intent.putExtra("name", namecust);
                    }
                } else {
                    Log.d("Firebase", "No such user exists");
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle errors here
                Log.d("Firebase", "Database Error: " + databaseError.getMessage());
            }
        });

        String[] name = bookingHistory.getNameAll().split("/");
        String[] price = bookingHistory.getPriceAll().split("/");

        StringBuilder builder = new StringBuilder();
        StringBuilder builderprice = new StringBuilder();
        int total = 0;
        for (int i = 0; i < name.length; i++) {
            builder.append(name[i]).append("\n");
            builderprice.append("₹").append(price[i]).append("\n");
            total += Integer.parseInt(price[i]);
        }
        builderprice.append("₹").append(total);
        builder.append("Total");

        holder.srno.setText(String.valueOf(position + 1));
        SimpleDateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat newFormat = new SimpleDateFormat("d MMM, yyyy", Locale.getDefault());
        try {
            Date date = originalFormat.parse(bookingHistory.getBookDate());
            if (date != null) {
                String formattedDate = newFormat.format(date);
                holder.dateOfService.setText(formattedDate);
                intent.putExtra("date", formattedDate);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        holder.timeOfService.setText(bookingHistory.getStartTime());

        intent.putExtra("time", bookingHistory.getStartTime());
        intent.putExtra("amount", String.valueOf("₹" + total));
        intent.putExtra("allServiceName", builder.toString());
        intent.putExtra("allPrice", builderprice.toString());

        holder.viewBooking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                activity.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView srno, salonName, dateOfService, timeOfService, mno;
        ImageView viewBooking, contactIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            srno = itemView.findViewById(R.id.srno);
            salonName = itemView.findViewById(R.id.saloonName);
            dateOfService = itemView.findViewById(R.id.dateOfService);
            timeOfService = itemView.findViewById(R.id.timeOfService);
            mno = itemView.findViewById(R.id.contactNumber);
            viewBooking = itemView.findViewById(R.id.viewBooking);
            contactIcon = itemView.findViewById(R.id.contactIcon);
        }
    }
}
