package com.example.salon_app_6.Customer;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.models.SlideModel;
import com.example.salon_app_6.Models.Category;
import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.example.salon_app_6.View.SalonAdapter;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.model.LatLng;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Text;

public class customerHomepage extends Fragment {
    TextView categorySeeAll, saloonSeeAll, topSeeAll;
    private int ratingCount = 0;
    private int totalRating = 0;
    // TODO: Add your Mapbox access token from https://account.mapbox.com/
    static String MAPBOX_ACCESS_TOKEN = "";
    ImageSlider imageSlider;
    List<SlideModel> slideModels = new ArrayList<>();
    List<UserDetails> userList = new ArrayList<>();
    List<UserDetails> userList1 = new ArrayList<>();
    RecyclerView recyclerview, recyclerviewCategory, topsalonRecyclerView;
    List<Category> categoryList = new ArrayList<>();
    AdView mAdView;
    FusedLocationProviderClient fusedLocationProviderClient;
    TextView addressString;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_customer_homepage, container, false);
        requireActivity().getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        initializeViews(view);
        setupSlider();
        setListeners();
        loadCategoriesFromFirebase();
        loadSalonDetailsFromFirebase();
        loadTop();
        MobileAds.initialize(getActivity(), new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {
            }
        });
        addressString = view.findViewById(R.id.addressString);
        mAdView = view.findViewById(R.id.adview);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireContext());
        return view;
    }

    private void initializeViews(View view) {
        topSeeAll = view.findViewById(R.id.topSeeAll);
        topsalonRecyclerView = view.findViewById(R.id.topsalonRecyclerView);
        recyclerview = view.findViewById(R.id.salondetilsRecyclerView);
        recyclerviewCategory = view.findViewById(R.id.recyclerviewCategory);
        categorySeeAll = view.findViewById(R.id.categorySeeAll);
        saloonSeeAll = view.findViewById(R.id.viewsalon);
        imageSlider = view.findViewById(R.id.slider);
    }

    private void setListeners() {
        categorySeeAll.setOnClickListener(v -> startActivity(new Intent(getActivity(), ShowCategory.class)));
        saloonSeeAll.setOnClickListener(v -> startActivity(new Intent(getActivity(), SeeAllSaloon.class)));
        topSeeAll.setOnClickListener(v -> startActivity(new Intent(getActivity(), SeeAllSaloon.class)));
    }

    private void loadCategoriesFromFirebase() {
        DatabaseReference categoryRef = FirebaseDatabase.getInstance().getReference("Category");
        categoryRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                categoryList.clear();
                for (DataSnapshot categorySnapshot : dataSnapshot.getChildren()) {
                    Category category = categorySnapshot.getValue(Category.class);
                    if (category != null) {
                        category.setImage(categorySnapshot.child("image").getValue(String.class));
                        category.setName(categorySnapshot.child("name").getValue(String.class));
                        categoryList.add(category);
                    }
                }
                setupCategoryRecyclerView();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getActivity(), "Failed to load categories: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupCategoryRecyclerView() {
        HomePageCategoryAdapter categoryAdapter = new HomePageCategoryAdapter(getActivity(), categoryList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);
        recyclerviewCategory.setLayoutManager(layoutManager);
        recyclerviewCategory.setAdapter(categoryAdapter);
    }

    private void loadSalonDetailsFromFirebase() {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users");
        userRef.orderByChild("usertype").equalTo(1).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userList.clear();
                int totalSalons = (int) snapshot.getChildrenCount();

                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    UserDetails user = userSnapshot.getValue(UserDetails.class);
                    if (user != null) {
                        String imageUrl = userSnapshot.child("shopimage").child("0").getValue(String.class);
                        String contact = userSnapshot.child("shopcontact").getValue(String.class);
                        String shopAddress = userSnapshot.child("shopaddress").getValue(String.class);
                        String oid = userSnapshot.child("oid").getValue(String.class);

                        Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());
                        try {
                            List<Address> addresses = geocoder.getFromLocationName(shopAddress, 1);
                            if (addresses != null && !addresses.isEmpty()) {
                                Address loc = addresses.get(0);
                                double salonLatitude = loc.getLatitude();
                                double salonLongitude = loc.getLongitude();
                                getCurrentLocation(oid,user, imageUrl, contact, salonLatitude, salonLongitude, snapshot, totalSalons);
                            } else {
                                Toast.makeText(requireContext(), "No location found for the given address", Toast.LENGTH_SHORT).show();
                            }
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (getActivity() != null) {
                    Toast.makeText(getActivity(), "Failed to load user data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void getCurrentLocation(String oid,UserDetails user, String imageUrl, String contact, double salonLatitude, double salonLongitude, DataSnapshot snapshot, int totalSalons) {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationProviderClient.getLastLocation()
                .addOnSuccessListener(requireActivity(), location -> {
                    if (location != null) {
                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();

                        String address=getAddressFromLocation(getActivity(),latitude,longitude);

                        addressString.setText(address            );
                        double distance = calculateDistance(latitude, longitude, salonLatitude, salonLongitude);
                        user.setOneImage(imageUrl);
                        user.setUsercontact(contact);
                        user.setDistance(distance);


                        DatabaseReference ratingRef = FirebaseDatabase.getInstance().getReference("users")
                                .child(oid).child("rating");
                        ratingRef.addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                // Reset ratingCount to 0 before processing ratings for this salon
                                int totalRating = 0;
                                int ratingCount = 0;
                                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                                    int ratingValue = Integer.parseInt(snapshot.getKey());
                                    int count = snapshot.getValue(Integer.class);
                                    totalRating += ratingValue * count;
                                    ratingCount += count;
                                }
                                if (ratingCount > 0) {
                                    float averageRating = (float) totalRating / ratingCount;
                                    user.setAverageRating(averageRating);
                                }
                                userList.add(user);
                                if (userList.size() == totalSalons) {
                                    Collections.sort(userList, (salon1, salon2) -> Double.compare(salon1.getDistance(), salon2.getDistance()));
                                    setupSalonRecyclerView();
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                Toast.makeText(requireContext(), "Failed to load ratings data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });


                    } else {
                        Toast.makeText(requireContext(), "Unable to retrieve location", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("LocationFragment", "Error getting location: " + e.getMessage());
                    Toast.makeText(requireContext(), "Error getting location: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
    private void setupSalonRecyclerView() {
        SalonAdapter salonAdapter = new SalonAdapter(getActivity(), userList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);
        recyclerview.setLayoutManager(layoutManager);
        recyclerview.setAdapter(salonAdapter);
    }


    private double calculateDistance(double sourceLatitude, double sourceLongitude, double destinationLatitude, double destinationLongitude) {
        double earthRadius = 6371; // Radius of the earth in kilometers
        double dLat = Math.toRadians(destinationLatitude - sourceLatitude);
        double dLon = Math.toRadians(destinationLongitude - sourceLongitude);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(sourceLatitude)) * Math.cos(Math.toRadians(destinationLatitude)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c; // Distance in kilometers
    }

    private void setupSlider() {
        slideModels.add(new SlideModel(R.drawable.s1, ScaleTypes.CENTER_INSIDE));
        slideModels.add(new SlideModel(R.drawable.s2, ScaleTypes.CENTER_INSIDE));
        slideModels.add(new SlideModel(R.drawable.s3, ScaleTypes.CENTER_INSIDE));
        slideModels.add(new SlideModel(R.drawable.s4, ScaleTypes.CENTER_INSIDE));
        imageSlider.setImageList(slideModels, ScaleTypes.CENTER_CROP);
    }



    public static String getAddressFromLocation(Context context, double latitude, double longitude) {

        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        List<Address> addresses;

        try {
            // Getting a list of Address objects from the provided latitude and longitude
            addresses = geocoder.getFromLocation(latitude, longitude, 1);

            if (addresses == null || addresses.size() == 0) {
                // If no address found, return null
                return null;
            }

            // Getting the first Address object from the list
            Address address = addresses.get(0);

            StringBuilder addressStringBuilder = new StringBuilder();
            for (int i = 0; i <= address.getMaxAddressLineIndex(); i++) {
                addressStringBuilder.append(address.getAddressLine(i));
                if (i < address.getMaxAddressLineIndex()) {
                    addressStringBuilder.append(", ");
                }
            }

            return addressStringBuilder.toString();

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }


    private void loadTop() {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users");
        userRef.orderByChild("usertype").equalTo(1).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userList1.clear();
                int totalSalons = (int) snapshot.getChildrenCount();
                int processedSalons = 0; // Variable to track processed salons
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    UserDetails user = userSnapshot.getValue(UserDetails.class);
                    if (user != null) {
                        String imageUrl = userSnapshot.child("shopimage").child("0").getValue(String.class);
                        String contact = userSnapshot.child("shopcontact").getValue(String.class);
                        String shopAddress = userSnapshot.child("shopaddress").getValue(String.class);
                        String oid = userSnapshot.child("oid").getValue(String.class);

                        Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());
                        try {
                            List<Address> addresses = geocoder.getFromLocationName(shopAddress, 1);
                            if (addresses != null && !addresses.isEmpty()) {
                                Address loc = addresses.get(0);
                                double salonLatitude = loc.getLatitude();
                                double salonLongitude = loc.getLongitude();
                                float averageRating = calculateAverageRating(userSnapshot.child("rating"));
                                getCurTop(oid, user, imageUrl, contact, salonLatitude, salonLongitude, totalSalons);
                            } else {
                                processedSalons++; // Increment processedSalons if no location found
                                if (processedSalons == totalSalons) { // Check if all salons are processed
                                    sortSalonListByAverageRating();
                                }
                                Toast.makeText(requireContext(), "No location found for the given address", Toast.LENGTH_SHORT).show();
                            }
                        } catch (IOException e) {
                            e.printStackTrace();
                            processedSalons++; // Increment processedSalons if an exception occurs
                            if (processedSalons == totalSalons) { // Check if all salons are processed
                                sortSalonListByAverageRating();
                            }
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getActivity(), "Failed to load salon data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getCurTop(String oid, UserDetails user, String imageUrl, String contact, double salonLatitude, double salonLongitude, int totalSalons) {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationProviderClient.getLastLocation()
                .addOnSuccessListener(requireActivity(), location -> {
                    if (location != null) {
                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();

                        String address = getAddressFromLocation(getActivity(), latitude, longitude);

                        addressString.setText(address);
                        double distance = calculateDistance(latitude, longitude, salonLatitude, salonLongitude);
                        user.setOneImage(imageUrl);
                        user.setUsercontact(contact);
//                        user.setAverageRating(avg);
                        user.setDistance(distance);

                        DatabaseReference ratingRef = FirebaseDatabase.getInstance().getReference("users")
                                .child(oid).child("rating");
                        ratingRef.addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                // Reset ratingCount to 0 before processing ratings for this salon
                                int totalRating = 0;
                                int ratingCount = 0;
                                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                                    int ratingValue = Integer.parseInt(snapshot.getKey());
                                    int count = snapshot.getValue(Integer.class);
                                    totalRating += ratingValue * count;
                                    ratingCount += count;
                                }
                                if (ratingCount > 0) {
                                    float averageRating = (float) totalRating / ratingCount;
                                    user.setAverageRating(averageRating);
                                }
                                userList1.add(user);
                                if (userList1.size() == totalSalons) {
                                    sortSalonListByAverageRating();
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                Toast.makeText(requireContext(), "Failed to load ratings data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        Toast.makeText(requireContext(), "Unable to retrieve location", Toast.LENGTH_SHORT).show();
                        // Don't increment totalSalons on failure
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("LocationFragment", "Error getting location: " + e.getMessage());
                    Toast.makeText(requireContext(), "Error getting location: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    // Don't increment totalSalons on failure
                });
    }

    private void sortSalonListByAverageRating() {
        Collections.sort(userList1, (salon1, salon2) -> Float.compare(salon2.getAverageRating(), salon1.getAverageRating()));
        setTop();
    }

    private float calculateAverageRating(DataSnapshot ratingsSnapshot) {
        int totalRating = 0;
        int ratingCount = 0;
        for (DataSnapshot ratingSnapshot : ratingsSnapshot.getChildren()) {
            Integer rating = ratingSnapshot.child("rating").getValue(Integer.class);
            if (rating != null) {
                totalRating += rating;
                ratingCount++;
            }
        }
        if (ratingCount > 0) {
            return (float) totalRating / ratingCount;
        } else {
            return 0f; // No ratings available
        }
    }
    private void setTop() {
        SalonAdapter salonAdapter = new SalonAdapter(getActivity(), userList1);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);
        topsalonRecyclerView.setLayoutManager(layoutManager);
        topsalonRecyclerView.setAdapter(salonAdapter);
    }



}
