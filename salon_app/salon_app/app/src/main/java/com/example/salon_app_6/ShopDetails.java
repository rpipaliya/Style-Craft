package com.example.salon_app_6;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.example.salon_app_6.Models.UserDetails;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ShopDetails extends AppCompatActivity {

    TextInputEditText shopname, shopaddress, shopnumber, shopabout, beutician;
    Button btnsalondetils;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_details);

        shopname = findViewById(R.id.edtshopname);
        shopaddress = findViewById(R.id.edtowneraddress);
        shopnumber = findViewById(R.id.edtownercontact);
        shopabout = findViewById(R.id.edtsalonabout);
        beutician = findViewById(R.id.edtownernumbemp);

        btnsalondetils = findViewById(R.id.btnsalondetils);

        shopname.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No implementation needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // No implementation needed
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!TextUtils.isEmpty(s)) {
                    String name = s.toString();
                    String capitalized = name.substring(0, 1).toUpperCase() + name.substring(1);
                    shopname.removeTextChangedListener(this); // Remove the listener to avoid infinite loop
                    shopname.setText(capitalized); // Set the capitalized text
                    shopname.setSelection(capitalized.length()); // Move the cursor to the end of the text
                    shopname.addTextChangedListener(this); // Add the listener back
                }
            }
        });

        btnsalondetils.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = shopname.getText().toString();
                String address = shopaddress.getText().toString();
                String number = shopnumber.getText().toString();
                String about = shopabout.getText().toString();
                String emp = beutician.getText().toString();

                if (TextUtils.isEmpty(name)) {
                    Toast.makeText(ShopDetails.this, "Please Enter your Shop Name", Toast.LENGTH_SHORT).show();
                    shopname.setError("Shop name is required");
                    shopname.requestFocus();
                } else if (TextUtils.isEmpty(address)) {
                    Toast.makeText(ShopDetails.this, "Please Enter your Shop Address", Toast.LENGTH_SHORT).show();
                    shopaddress.setError("Shop address is required");
                    shopaddress.requestFocus();
                } else if (TextUtils.isEmpty(number)) {
                    Toast.makeText(ShopDetails.this, "Please Enter your Shop Number", Toast.LENGTH_SHORT).show();
                    shopnumber.setError("Shop number is required");
                    shopnumber.requestFocus();
                } else if (TextUtils.isEmpty(about)) {
                    Toast.makeText(ShopDetails.this, "Please Enter about your Shop", Toast.LENGTH_SHORT).show();
                    shopabout.setError("Shop about is required");
                    shopabout.requestFocus();
                } else if (TextUtils.isEmpty(emp)) {
                    Toast.makeText(ShopDetails.this, "Please Enter your Beautician", Toast.LENGTH_SHORT).show();
                    beutician.setError("Beautician is required");
                    beutician.requestFocus();
                } else {
                    addShopDetailsToDatabase(name, address, number, about, emp);
                }
            }
        });
    }

    private void addShopDetailsToDatabase(String name, String address, String number, String about, String emp) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users").child(userId);

            UserDetails shopDetailsModel = new UserDetails(name, address, number, about, emp);

            // Call getAddressFromLocation method to retrieve latitude and longitude
            getAddressFromLocation(ShopDetails.this, address, shopDetailsModel, databaseReference);
        } else {
            Toast.makeText(ShopDetails.this, "User not authenticated", Toast.LENGTH_SHORT).show();
        }
    }

    public static void getAddressFromLocation(Context context, String addressString, UserDetails userDetails, DatabaseReference databaseReference) {
        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocationName(addressString, 1);
            if (addresses != null && addresses.size() > 0) {
                Address address = addresses.get(0);
                double latitude = address.getLatitude();
                double longitude = address.getLongitude();

                // Set latitude and longitude in UserDetails object
//                userDetails.setLatitude(String.valueOf(latitude)); // Convert to String
//                userDetails.setLongitude(String.valueOf(longitude)); // Convert to String

                // Add shop details to the database
                Map<String, Object> updateData = new HashMap<>();
                updateData.put("shopname", userDetails.getShopname());
                updateData.put("shopaddress", userDetails.getShopaddress());
                updateData.put("shopcontact", userDetails.getUsercontact());
                updateData.put("shopabout", userDetails.getShopabout());
                updateData.put("beutician", userDetails.getBeutician());
                updateData.put("latitude", String.valueOf(latitude)); // Store latitude as String
                updateData.put("longitude", String.valueOf(longitude)); // Store longitude as String

                databaseReference.updateChildren(updateData);
                Toast.makeText(context, "Shop details added successfully", Toast.LENGTH_SHORT).show();
                Intent i = new Intent(context, shopimage.class);
                context.startActivity(i);
            } else {
                // Address not found
                Toast.makeText(context, "Address not found", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
