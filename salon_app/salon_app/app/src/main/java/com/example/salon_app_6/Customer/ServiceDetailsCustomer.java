package com.example.salon_app_6.Customer;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;

import com.example.salon_app_6.Models.Service;
import com.example.salon_app_6.R;

//public class ServiceDetailsCustomer extends AppCompatActivity {
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_service_details_customer);
//    }
//}


import android.net.Uri;
import android.widget.EditText;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class ServiceDetailsCustomer extends AppCompatActivity {
    EditText txtDescription, txtTime, txtPrice, txtService, txtCategory;
    Service service;
    String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

    FirebaseStorage storage = FirebaseStorage.getInstance();

    // Create a StorageReference pointing to the root of your storage bucket
    StorageReference storageRef = storage.getReference();
    ImageView backButton;
    ShapeableImageView image;
    private static final int REQUEST_IMAGE_CAPTURE = 1;

    ImageView mainImage;
    FirebaseDatabase database = FirebaseDatabase.getInstance();
    DatabaseReference ref = database.getReference();
    String key;
    Uri imageuri;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_details_customer);


        backButton = findViewById(R.id.backButton);
        txtService = findViewById(R.id.txtService);
        txtDescription = findViewById(R.id.txtDescription);
        txtTime = findViewById(R.id.txtTime);
        txtPrice = findViewById(R.id.txtPrice);
        txtCategory = findViewById(R.id.txtCategory);
        mainImage = findViewById(R.id.mainImage);
        image = findViewById(R.id.image);
        service = (Service) getIntent().getSerializableExtra("Modal");


        if (service != null) {
            txtCategory.setText(service.getCategory());
            txtService.setText(service.getName());
            txtDescription.setText(service.getDescription());
            txtTime.setText(service.getTime());
            txtPrice.setText(service.getPrice());

            key = service.getServiceKey();
            Glide.with(ServiceDetailsCustomer.this).load(service.getImage()).into(image);
            Glide.with(ServiceDetailsCustomer.this).load(service.getImage()).into(mainImage);

        }
        backButton.setOnClickListener(view -> {
            finish();
        });
    }
}