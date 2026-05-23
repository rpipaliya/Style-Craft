package com.example.salon_app_6.Customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.salon_app_6.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class CompletedAndCancelledBookingDetails extends AppCompatActivity {

    ImageView serviceImage, imgBack;
    TextView saloonName, serviceAll, address, dateText, timeText, servicePrice, total;
    FirebaseDatabase firebaseDatabase;
    String sname, serviceName, saddress, date, time, price, totalprice, bookingId, image;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_completed_and_cancelled_booking_details);

        firebaseDatabase = FirebaseDatabase.getInstance();
        saloonName = findViewById(R.id.saloonName);
        imgBack = findViewById(R.id.backButton);
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        serviceAll = findViewById(R.id.serviceAll);
        address = findViewById(R.id.address);
        dateText = findViewById(R.id.dateText);
        timeText = findViewById(R.id.timeText);
        servicePrice = findViewById(R.id.servicePrice);
        total = findViewById(R.id.total);
        serviceImage = findViewById(R.id.serviceImage);

        // Retrieve data from Intent
        Intent i = getIntent();
        if (i != null) {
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

            // Load image using Glide
            if (image != null && !image.isEmpty()) {
                Glide.with(this)
                        .load(image)
                        .into(serviceImage);
            }
        } else {
            Toast.makeText(this, "Intent is null", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
