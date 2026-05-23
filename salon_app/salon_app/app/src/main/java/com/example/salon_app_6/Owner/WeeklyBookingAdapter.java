package com.example.salon_app_6.Owner;

import android.app.Activity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.salon_app_6.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

public class WeeklyBookingAdapter extends RecyclerView.Adapter<WeeklyBookingAdapter.ViewHolder> {

    private Activity activity;
    private List<AllBooking> historyList;

    public WeeklyBookingAdapter(Activity activity, List<AllBooking> historyList) {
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

        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
        DatabaseReference salonRef = firebaseDatabase.getReference("users").child(bookingHistory.getCustName());
        salonRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String namecust = dataSnapshot.child("name").getValue(String.class);
                    String contactcust = dataSnapshot.child("contact").getValue(String.class);

                    // Update the TextViews with the retrieved values
                    if (namecust != null) {
                        holder.saloonName.setText(namecust);
                    }
                    if (contactcust != null) {
                        holder.mno.setText(contactcust);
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
            builderprice.append(price[i]).append("\n");
            total += Integer.parseInt(price[i]);
        }
        builderprice.append(total);
        builder.append("Total");

        holder.srno.setText(String.valueOf(position + 1));
        holder.dateOfService.setText(bookingHistory.getBookDate());
        holder.timeOfService.setText(bookingHistory.getStartTime());
        holder.serviceNameAll.setText(builder.toString());
        holder.servicePriceAll.setText(builderprice.toString());
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView srno, saloonName, dateOfService, timeOfService, serviceNameAll, servicePriceAll, mno;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            srno = itemView.findViewById(R.id.srno);
            saloonName = itemView.findViewById(R.id.saloonName);
            dateOfService = itemView.findViewById(R.id.dateOfService);
            timeOfService = itemView.findViewById(R.id.timeOfService);
            serviceNameAll = itemView.findViewById(R.id.serviceNameAll);
            servicePriceAll = itemView.findViewById(R.id.servicePriceAll);
            mno = itemView.findViewById(R.id.contactNumber);
        }
    }
}
