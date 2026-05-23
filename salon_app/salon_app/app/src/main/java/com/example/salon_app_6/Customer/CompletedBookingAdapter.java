package com.example.salon_app_6.Customer;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.icu.text.SimpleDateFormat;
import android.os.AsyncTask;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.salon_app_6.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CompletedBookingAdapter extends RecyclerView.Adapter<CompletedBookingAdapter.ViewHolder> {

    private Activity activity;
    private List<BookingHistory> historyList;

    public CompletedBookingAdapter(Activity activity, List<BookingHistory> historyList) {
        this.activity = activity;
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.remaining_booking_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingHistory bookingHistory = historyList.get(position);
        Intent intent = new Intent(activity, CompletedAndCancelledBookingDetails.class);

        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
        DatabaseReference salonRef = firebaseDatabase.getReference("users").child(bookingHistory.getSaloonId());
        salonRef.child("shopname").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String saloonName = dataSnapshot.getValue(String.class);
                    if (saloonName != null) {
                        holder.saloonName.setText(saloonName);
                        intent.putExtra("saloonName", saloonName);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
            }
        });

        DatabaseReference sRef = firebaseDatabase.getReference("users").child(bookingHistory.getSaloonId());
        sRef.child("shopimage").child("0").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String image = dataSnapshot.getValue(String.class);
                    if (image != null) {
                        Glide.with(activity)
                                .load(image)
                                .into(holder.serviceImage);
                        intent.putExtra("saloonImage", image);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
            }
        });

        DatabaseReference sAdd = firebaseDatabase.getReference("users").child(bookingHistory.getSaloonId());
        sAdd.child("shopaddress").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String address = dataSnapshot.getValue(String.class);
                    if (address != null) {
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
        StringBuilder builderprice = new StringBuilder();
        int total = 0;
        for (int i = 0; i < name.length; i++) {
            builder.append(name[i]).append("\n");
            builderprice.append(price[i]).append("\n");
            try {
                total += Integer.parseInt(price[i]);
                intent.putExtra("servicePriceAll",String.valueOf(total));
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


        String bid = bookingHistory.getBid();

        holder.btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder builder = new AlertDialog.Builder(activity);
                builder.setMessage("Are you sure you want to remove this booking from history?");
                builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        new RemoveBookingTask().execute(bid);
                    }
                });
                builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                    }
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            }
        });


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
        ImageView serviceImage, btnCancel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            saloonName = itemView.findViewById(R.id.saloonName);
            dateOfService = itemView.findViewById(R.id.dateOfService);
            timeOfService = itemView.findViewById(R.id.timeOfService);
            serviceImage = itemView.findViewById(R.id.serviceImage);
            txtviewservice = itemView.findViewById(R.id.txtviewservice);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }

    private class RemoveBookingTask extends AsyncTask<String, Void, Void> {

        @Override
        protected Void doInBackground(String... bids) {
            String bid = bids[0];
            DatabaseReference removeBookingRef = FirebaseDatabase.getInstance().getReference("Booking");
            DatabaseReference specificBookingRef = removeBookingRef.child(bid);
            specificBookingRef.child("read").setValue("1")
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void aVoid) {
                            Toast.makeText(activity, "Booking is removed from history", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(activity, "Failed to remove booking from history", Toast.LENGTH_SHORT).show();
                        }
                    });
            return null;
        }
    }
}
