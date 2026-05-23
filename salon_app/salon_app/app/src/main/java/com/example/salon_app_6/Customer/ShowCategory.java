package com.example.salon_app_6.Customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.SearchView;
import android.widget.Toast;

import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ShowCategory extends AppCompatActivity {

    RecyclerView recyclerView;
    List<UserDetails> allUserDetailsList = new ArrayList<>();
    ImageView imgBack;

    private RecyclerView recview;
    private SearchingAdapter adapter;
    private SearchView searchView;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_category);

        recview = findViewById(R.id.recyclerview);
        recview.setLayoutManager(new LinearLayoutManager(this));

        // Initialize the database reference
        databaseReference = FirebaseDatabase.getInstance().getReference().child("users");

        // Log the database reference to verify initialization
        Log.d("ShowCategory", "Database reference: " + databaseReference);

        imgBack = findViewById(R.id.imgBack);
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Initialize SearchView
        searchView = findViewById(R.id.searchCategory);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                loadDataFromFirebase(newText);
                return true;
            }
        });

        // Load all salons initially
        loadDataFromFirebase("");
    }

    // Inside loadDataFromFirebase() method
    private void loadDataFromFirebase(String query) {
        Query userTypeQuery = databaseReference.orderByChild("usertype").equalTo(1);

        userTypeQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                allUserDetailsList.clear(); // Clear the list before adding new data

                for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                    if (userSnapshot.hasChild("Service")) {
                        DataSnapshot serviceSnapshot = userSnapshot.child("Service");

                        // Iterate over services
                        for (DataSnapshot service : serviceSnapshot.getChildren()) {
                            String serviceCategory = service.child("category").getValue(String.class);
                            Log.d("ShowCategory", "Service category: " + serviceCategory);
                            Log.d("ShowCategory", "Searching for query: " + query);
                            if (serviceCategory != null && serviceCategory.toLowerCase().contains(query.toLowerCase())) {
                                // This service matches the search query
                                UserDetails userDetails = userSnapshot.getValue(UserDetails.class);

                                // Set salon image URL
                                userDetails.setOneImage(userSnapshot.child("shopimage").child("0").getValue(String.class));

                                allUserDetailsList.add(userDetails);
                                break; // Exit loop after adding one service per user
                            }
                        }
                    }
                }
                initializeRecyclerView();

                // Move notifyDataSetChanged inside the if condition to avoid null adapter reference
                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle errors
                Log.e("ShowCategory", "Database Error: " + databaseError.getMessage());
            }
        });
    }

    private void initializeRecyclerView() {
        adapter = new SearchingAdapter(ShowCategory.this, allUserDetailsList);
        recview.setAdapter(adapter);
    }
}
