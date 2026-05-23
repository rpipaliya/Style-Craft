package com.example.salon_app_6.Customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.salon_app_6.Models.Service;
import com.example.salon_app_6.Models.Time;
import com.example.salon_app_6.R;
import com.example.salon_app_6.View.BookSelectedItemAdapter;
import com.example.salon_app_6.View.TimeAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class BookingTImeSloat extends AppCompatActivity {

    ImageView imgBack;
    Button selectTime;
    List<Time> timeList = new ArrayList<>();
    List<Service> oneService = new ArrayList<>();
    RecyclerView recyclerView;
    String selectedTimeValue = null;
    TimeAdapter timeAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_time_sloat);

        imgBack = findViewById(R.id.imgBack);
        selectTime = findViewById(R.id.selectTime);

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        recyclerView = findViewById(R.id.recyclerview1);
        oneService = (List<Service>) getIntent().getSerializableExtra("Modal");
        BookSelectedItemAdapter serviceAdapter = new BookSelectedItemAdapter(BookingTImeSloat.this, oneService);
        recyclerView.setLayoutManager(new LinearLayoutManager(BookingTImeSloat.this));
        recyclerView.setAdapter(serviceAdapter);

        performAsyncTasks(oneService, new OnTaskCompletedListener() {
            @Override
            public void onTaskCompleted(int totalTime, int totalPrice, String name, String stringTime, String stringprice) {
                selectTime.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (totalTime != 0 && totalPrice != 0) {
                            Intent i = new Intent(BookingTImeSloat.this, SelectTimeSloat.class);
                            i.putExtra("time", String.valueOf(totalTime));
                            i.putExtra("price", String.valueOf(totalPrice));
                            i.putExtra("name", String.valueOf(name));
                            SharedPreferences sharedPreferences = getSharedPreferences("bill", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("totaltime", String.valueOf(totalTime));
                            editor.putString("totalprice", String.valueOf(totalPrice));
                            editor.putString("name", name);
                            editor.putString("time", stringprice);
                            editor.putString("price", stringTime);
                            editor.apply();
                            i.putExtra("Modal", (Serializable) oneService);
                            startActivity(i);
                        }
                    }
                });
            }
        });
    }

    interface OnTaskCompletedListener {
        void onTaskCompleted(int totalTime, int totalPrice, String name, String stringTime, String stringprice);
    }

    public void performAsyncTasks(List<Service> oneService, OnTaskCompletedListener listener) {
        AsyncTask<List<Service>, Void, List<Service>> asyncTask = new AsyncTask<List<Service>, Void, List<Service>>() {
            @Override
            protected List<Service> doInBackground(List<Service>... lists) {
                return lists[0];
            }

            @Override
            protected void onPostExecute(List<Service> services) {
                super.onPostExecute(services);

                int totalTasks = services.size();
                AtomicInteger completedTasks = new AtomicInteger(0);
                AtomicInteger totalTimeAtomic = new AtomicInteger(0);
                AtomicInteger totalPriceAtomic = new AtomicInteger(0);
                StringBuilder allNamesBuilder = new StringBuilder();
                StringBuilder allPricesBuilder = new StringBuilder();
                StringBuilder allTimesBuilder = new StringBuilder();

                for (Service service : services) {
                    DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users")
                            .child(service.getUid())
                            .child("Service")
                            .child(service.getServiceKey());

                    userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            String approxTime = snapshot.child("time").getValue(String.class);
                            String price = snapshot.child("price").getValue(String.class);
                            String name = snapshot.child("name").getValue(String.class);

                            if (approxTime != null && price != null && name != null) {
                                int approxTimeInt = Integer.parseInt(approxTime);
                                int priceInt = Integer.parseInt(price);

                                totalTimeAtomic.addAndGet(approxTimeInt);
                                totalPriceAtomic.addAndGet(priceInt);

                                if (allNamesBuilder.length() > 0) {
                                    allNamesBuilder.append("/");
                                    allPricesBuilder.append("/");
                                    allTimesBuilder.append("/");
                                }
                                allNamesBuilder.append(name);
                                allPricesBuilder.append(price);
                                allTimesBuilder.append(approxTime);
                            }

                            int completedCount = completedTasks.incrementAndGet();
                            if (completedCount == totalTasks) {
                                listener.onTaskCompleted(totalTimeAtomic.get(), totalPriceAtomic.get(), allNamesBuilder.toString(), allPricesBuilder.toString(), allTimesBuilder.toString());
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(BookingTImeSloat.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        };

        asyncTask.execute(oneService);
    }
}
