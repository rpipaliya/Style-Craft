package com.example.salon_app_6.Customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.salon_app_6.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class BookingDetailsActivity extends AppCompatActivity {

    ImageView serviceImage, imgBack;
    TextView saloonName, serviceAll, address, dateText, timeText, servicePrice, total;
    FirebaseDatabase firebaseDatabase;
    Button btnCancel;
    String sname, serviceName, saddress, date, time, price, totalprice, bookingId, image;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_details);
        imgBack = findViewById(R.id.backButton);
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        firebaseDatabase = FirebaseDatabase.getInstance();
        saloonName = findViewById(R.id.saloonName);
        serviceAll = findViewById(R.id.serviceAll);
        address = findViewById(R.id.address);
        dateText = findViewById(R.id.dateText);
        timeText = findViewById(R.id.timeText);
        servicePrice = findViewById(R.id.servicePrice);
        total = findViewById(R.id.total);
        btnCancel = findViewById(R.id.deleteAppoinment);
        serviceImage = findViewById(R.id.serviceImage);

        // Retrieve data from Intent
        Intent i = getIntent();
        sname = i.getStringExtra("saloonName");
        serviceName = i.getStringExtra("serviceNameAll");
        saddress = i.getStringExtra("address");
        date = i.getStringExtra("bookingDate");
        time = i.getStringExtra("bookingSloat");
        price = i.getStringExtra("servicePriceAll");
        totalprice = price;
        image = i.getStringExtra("saloonImage");
        bookingId = i.getStringExtra("bookingId");

        saloonName.setText(sname);
        serviceAll.setText(serviceName);
        address.setText(saddress);
        dateText.setText(date);
        timeText.setText(time);
        servicePrice.setText("₹" + price);
        total.setText("₹" + totalprice);

        Glide.with(this)
                .load(image)
                .into(serviceImage);


        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                        cancelBooking();

//                AlertDialog.Builder builder = new AlertDialog.Builder(BookingDetailsActivity.this);
//                builder.setMessage("Are you sure you want to cancel this booking?");
//                builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
//                    @Override
//                    public void onClick(DialogInterface dialogInterface, int i) {
//                        cancelBooking();
//                    }
//                });
//                builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
//                    @Override
//                    public void onClick(DialogInterface dialogInterface, int i) {
//                    }
//                });
//                AlertDialog dialog = builder.create();
//                dialog.show();
            }
        });

    }


    private void cancelBooking() {
        AlertDialog.Builder builder = new AlertDialog.Builder(BookingDetailsActivity.this);
        View view = getLayoutInflater().inflate(R.layout.dialog_cancel_booking, null);
        builder.setView(view);

        EditText editTextReason = view.findViewById(R.id.edit_reason);

        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String reason = editTextReason.getText().toString().trim();
                if (!reason.isEmpty()) {
                    DatabaseReference bookingsRef = firebaseDatabase.getReference("Booking").child(bookingId);
                    DatabaseReference deleteBookingsRef = firebaseDatabase.getReference("deleteBooking");

                    bookingsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            if (dataSnapshot.exists()) {
                                Booking bookingToDelete = dataSnapshot.getValue(Booking.class);
                                if (bookingToDelete != null) {
                                    // Include the reason in the booking data
                                    bookingToDelete.setReason(reason);
                                    deleteBookingsRef.push().setValue(bookingToDelete)
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void aVoid) {
                                                    bookingsRef.removeValue()
                                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                                @Override
                                                                public void onSuccess(Void aVoid) {
                                                                    Toast.makeText(BookingDetailsActivity.this, "Booking canceled successfully", Toast.LENGTH_SHORT).show();
                                                                }
                                                            })
                                                            .addOnFailureListener(new OnFailureListener() {
                                                                @Override
                                                                public void onFailure(@NonNull Exception e) {
                                                                    Toast.makeText(BookingDetailsActivity.this, "Failed to delete booking: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                                }
                                                            });
                                                }
                                            })
                                            .addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    Toast.makeText(BookingDetailsActivity.this, "Failed to store canceled booking: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                }
                                            });
                                } else {
                                    Toast.makeText(BookingDetailsActivity.this, "Booking details are null", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(BookingDetailsActivity.this, "Booking not found", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                            Toast.makeText(BookingDetailsActivity.this, "Failed to fetch booking: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    Toast.makeText(BookingDetailsActivity.this, "Please provide a reason for canceling the booking", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();
    }}
