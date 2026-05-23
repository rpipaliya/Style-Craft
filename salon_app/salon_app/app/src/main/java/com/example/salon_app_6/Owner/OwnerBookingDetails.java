package com.example.salon_app_6.Owner;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.salon_app_6.R;

public class OwnerBookingDetails extends AppCompatActivity {

    private TextView customerName, customerContact, date, time, bookingAmount, serviceNameAll, servicePriceAll;
    ImageView backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_booking_details);

        // Initialize TextViews
        backButton = findViewById(R.id.backButton);
        customerName = findViewById(R.id.customerName);
        customerContact = findViewById(R.id.customerContact);
        date = findViewById(R.id.date);
        time = findViewById(R.id.time);
        bookingAmount = findViewById(R.id.bookingAmount);
        serviceNameAll = findViewById(R.id.serviceNameAll);
        servicePriceAll = findViewById(R.id.servicePriceAll);

        // Get data from Intent
        Intent intent = getIntent();
        String custName = intent.getStringExtra("name");
        String custCon = intent.getStringExtra("contact");
        String bookDate = intent.getStringExtra("date");
        String bookTime = intent.getStringExtra("time");
        String bookAmount = intent.getStringExtra("amount");
        String allService = intent.getStringExtra("allServiceName");
        String allPrice = intent.getStringExtra("allPrice");

        // Set data to TextViews
        customerName.setText(custName);
        customerContact.setText(custCon);
        date.setText(bookDate);
        time.setText(bookTime);
        bookingAmount.setText(bookAmount);
        serviceNameAll.setText(allService);
        servicePriceAll.setText(allPrice);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        customerContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!TextUtils.isEmpty(custCon)) {
                    // Call the customer
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + custCon));
                    startActivity(intent);
                } else {
                    // Show toast if contact number is empty
                    Toast.makeText(OwnerBookingDetails.this, "No contact number available", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
