package com.example.salon_app_6.Customer;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class LocationFragment extends Fragment implements OnMapReadyCallback {
    private SupportMapFragment supportMapFragment;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private GoogleMap googleMap;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_location, container, false);

        requireActivity().getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        supportMapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.google_map);
        supportMapFragment.getMapAsync(this);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireContext());

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        // Check if permissions are granted before trying to get the current location
        if (ActivityCompat.checkSelfPermission(requireContext(), android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation();
        } else {
            // Request permissions if not granted
            requestLocationPermission();
        }
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(requireActivity(), new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, 1);
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationProviderClient.getLastLocation()
                .addOnSuccessListener(requireActivity(), location -> {
                    if (location != null) {
                        LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
                        MarkerOptions markerOptions = new MarkerOptions().position(latLng).title("Current Location");
                        markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)); // Set marker color to blue
                        googleMap.addMarker(markerOptions);
                        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 17)); // Adjust zoom level (higher value for closer view)
                        loadAllLocation();
                    } else {
                        Toast.makeText(requireContext(), "Unable to retrieve location", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("LocationFragment", "Error getting location: " + e.getMessage());
                    Toast.makeText(requireContext(), "Error getting location: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void loadAllLocation() {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users");
        Query query = userRef.orderByChild("usertype").equalTo(1);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    UserDetails userDetails = userSnapshot.getValue(UserDetails.class);
                    if (userDetails != null) {
                        String salonName = userDetails.getShopname();
                        String saloonId = userDetails.getOid();
                        String latitude = userDetails.getLatitude();
                        String longitude = userDetails.getLongitude();

                        if (latitude != null && longitude != null && salonName != null) {
                            LatLng location = new LatLng(Double.parseDouble(latitude), Double.parseDouble(longitude));
                            MarkerOptions markerOptions = new MarkerOptions().position(location).title(salonName);
                            Marker marker = googleMap.addMarker(markerOptions);
                            marker.setTag(userDetails); // Store UserDetails object as tag to retrieve it later
                        } else {
                            Log.e("SalonLocation", "Latitude, longitude, or salon name is null for user: " + saloonId);
                        }
                    } else {
                        Log.e("SalonLocation", "UserDetails object is null for user: " + userSnapshot.getKey());
                    }
                }

                // Set an OnMarkerClickListener to handle marker click events
                googleMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
                    @Override
                    public boolean onMarkerClick(Marker marker) {
                        // Retrieve UserDetails object stored as tag
                        UserDetails userDetails = (UserDetails) marker.getTag();
                        if (userDetails != null) {
                            String salonName = userDetails.getShopname();
                            // Show an alert dialog asking the user if they want to view salon details
                            new AlertDialog.Builder(requireContext())
                                    .setTitle("View " + salonName + " Details")
                                    .setMessage("Are you sure you want to view salon details?")
                                    .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int which) {
                                            // If the user clicks "Yes," redirect to the salon details page
                                            Intent intent = new Intent(requireContext(), salonDetails.class);
                                            intent.putExtra("Modal", userDetails);
                                            startActivity(intent);
                                        }
                                    })
                                    .setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int which) {
                                            // If the user clicks "No," show salon name in the flag title
                                            marker.setTitle(userDetails.getShopname());
                                            marker.showInfoWindow();
                                        }
                                    })
                                    .show();
                            // Return true to consume the event
                            return true;
                        } else {
                            Log.e("SalonLocation", "UserDetails object attached to marker is null");
                            return false;
                        }
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("SalonLocation", "Failed to load salon locations: " + error.getMessage());
                Toast.makeText(requireContext(), "Failed to load salon locations: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


//    userDetails = (UserDetails) getIntent().getSerializableExtra("Modal");

}
