package com.example.salon_app_6.Customer;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.SearchView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.salon_app_6.Models.Category;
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

public class searching extends AppCompatActivity {
    RecyclerView recyclerView;
    List<Category> categoryList = new ArrayList<>();
    ImageView imgBack;
    private RecyclerView recview;
    private SearchingAdapter adapter;
    private SearchView searchView;
    private List<UserDetails> allUserDetailsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_searching);

        recview = findViewById(R.id.searchrecyclerView);
        recview.setLayoutManager(new LinearLayoutManager(this));

        searchView = findViewById(R.id.searching);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // Handle search when the user presses "Search" button on the keyboard
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Handle live search as the user types
                adapter.getFilter().filter(newText);
                return true;
            }
        });


        allUserDetailsList = new ArrayList<>();

        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference().child("users");
        Query initialQuery = databaseReference.orderByChild("usertype").equalTo(1);

        initialQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allUserDetailsList.clear(); // Clear the list before adding data
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    UserDetails userDetails = dataSnapshot.getValue(UserDetails.class);
                    if (userDetails != null) {
                        userDetails.setOneImage(dataSnapshot.child("shopimage").child("0").getValue(String.class));
                        allUserDetailsList.add(userDetails);
                    }
                }
                initializeRecyclerView();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    private void initializeRecyclerView() {
        adapter = new SearchingAdapter(searching.this,allUserDetailsList);
        recview.setAdapter(adapter);
    }
}