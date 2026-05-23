package com.example.salon_app_6.Customer;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.salon_app_6.R;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LocationOfCursaloon extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private String salonId;
    private ImageView backButton;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_location_of_cursaloon);

        backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        salonId = getIntent().getStringExtra("salonId");

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.google_map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Retrieve salon location from Firebase and add marker
        DatabaseReference salonRef = FirebaseDatabase.getInstance().getReference("users").child(salonId);
        salonRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String latitude = snapshot.child("latitude").getValue(String.class);
                    String longitude = snapshot.child("longitude").getValue(String.class);

                    if (latitude != null && longitude != null) {
                        double lat = Double.parseDouble(latitude);
                        double lng = Double.parseDouble(longitude);

                        LatLng salonLocation = new LatLng(lat, lng);
                        mMap.addMarker(new MarkerOptions().position(salonLocation).title("Salon Location"));
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(salonLocation, 15));
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }
}
