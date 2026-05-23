package com.example.salon_app_6.Owner;

import android.app.Activity;
import android.os.AsyncTask;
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

public class MonthlyBookingAdapter extends RecyclerView.Adapter<MonthlyBookingAdapter.ViewHolder> {

    private Activity activity;
    private List<AllBooking> historyList;

    public MonthlyBookingAdapter(Activity activity, List<AllBooking> historyList) {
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

        new FetchSalonDetailsTask(holder, bookingHistory).execute();
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView srno, saloonName, dateOfService, timeOfService, serviceNameAll, servicePriceAll, mno, salonName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            srno = itemView.findViewById(R.id.srno);
            saloonName = itemView.findViewById(R.id.saloonName);
            dateOfService = itemView.findViewById(R.id.dateOfService);
            timeOfService = itemView.findViewById(R.id.timeOfService);
            serviceNameAll = itemView.findViewById(R.id.serviceNameAll);
            servicePriceAll = itemView.findViewById(R.id.servicePriceAll);
            mno = itemView.findViewById(R.id.contactNumber);
            salonName = itemView.findViewById(R.id.saloonName);
        }
    }

    private class FetchSalonDetailsTask extends AsyncTask<Void, Void, Void> {
        ViewHolder holder;
        AllBooking bookingHistory;
        String salonName, contactNumber;

        public FetchSalonDetailsTask(ViewHolder holder, AllBooking bookingHistory) {
            this.holder = holder;
            this.bookingHistory = bookingHistory;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            DatabaseReference salonRef = FirebaseDatabase.getInstance().getReference("users").child(bookingHistory.getCustName());
            salonRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        salonName = dataSnapshot.child("name").getValue(String.class);
                        contactNumber = dataSnapshot.child("contact").getValue(String.class);

                        // Update the TextViews with the retrieved values
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                holder.mno.setText(contactNumber);
                                holder.salonName.setText(salonName);
                            }
                        });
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
            return null;
        }
    }
}
