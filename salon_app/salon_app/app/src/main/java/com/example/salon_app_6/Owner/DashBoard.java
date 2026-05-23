package com.example.salon_app_6.Owner;

import android.graphics.Color;
import android.icu.text.SimpleDateFormat;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.salon_app_6.R;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashBoard extends Fragment {
    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
    String userId = currentUser.getUid();
    private TextView noBooking, noCancelbooking, txtPayment;
    private LineChart splineChart;
    private List<Entry> bookingEntries;
    private List<Entry> deleteBookingEntries;
    SimpleDateFormat dateFormat;
    String currentDate;

    TextView bookingPercentageTextView, cancelBookingPercentageTextView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_dash_board, container, false);
        dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        currentDate = dateFormat.format(new Date());
        noBooking = rootView.findViewById(R.id.noBooking);
        noCancelbooking = rootView.findViewById(R.id.noCancelbooking);
        txtPayment = rootView.findViewById(R.id.txtPayment);
        splineChart = rootView.findViewById(R.id.chart);
        cancelBookingPercentageTextView = rootView.findViewById(R.id.cancelBookingPercentageTextView);
        bookingPercentageTextView = rootView.findViewById(R.id.bookingPercentageTextView);


        bookingEntries = new ArrayList<>();
        deleteBookingEntries = new ArrayList<>();
        fetchBookingData();
        fetchCancelledBookingData();
        fetchPayment();
        fetchDataForSplineChart();
        fetchTotalBookingsAndCancelledBookings();
        return rootView;
    }


    private void fetchPayment() {
        dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        currentDate = dateFormat.format(new Date());
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            DatabaseReference bookingsRef = FirebaseDatabase.getInstance().getReference("Booking");

            bookingsRef.orderByChild("saloonId").equalTo(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    double totalPayment = 0;
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        String priceAll = snapshot.child("priceAll").getValue(String.class);
                        if (priceAll != null) {
                            // Split the priceAll string by '/' and sum up the prices
                            String[] prices = priceAll.split("/");
                            for (String price : prices) {
                                try {

                                    String bookDate = snapshot.child("bookDate").getValue(String.class);
                                    if (bookDate != null && bookDate.equals(currentDate)) {
                                        totalPayment += Double.parseDouble(price);
                                    }
                                } catch (NumberFormatException e) {
                                }
                            }
                        }
                    }
                    txtPayment.setText("₹" + String.valueOf(totalPayment));
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    // Handle error
                }
            });
        }
    }


    private void fetchBookingData() {
        dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        currentDate = dateFormat.format(new Date());
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            DatabaseReference bookingsRef = FirebaseDatabase.getInstance().getReference("Booking");

            bookingsRef.orderByChild("saloonId").equalTo(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    int count = 0;
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        String bookDate = snapshot.child("bookDate").getValue(String.class);
                        if (bookDate != null && bookDate.equals(currentDate)) {
                            count++;
                        }
                    }
                    noBooking.setText(String.valueOf(count));
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    // Handle error
                }
            });
        }
    }


    private void fetchCancelledBookingData() {
        dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        currentDate = dateFormat.format(new Date());
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            DatabaseReference bookingsRef = FirebaseDatabase.getInstance().getReference("deleteBooking");

            bookingsRef.orderByChild("saloonId").equalTo(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    int count = 0;
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        String bookDate = snapshot.child("bookDate").getValue(String.class);
                        if (bookDate != null && bookDate.equals(currentDate)) {
                            count++;
                        }
                    }
                    noCancelbooking.setText(String.valueOf(count));
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    // Handle error
                }
            });
        }
    }


    private void fetchDataForSplineChart() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String uid = currentUser.getUid();
        Query bookingRef = FirebaseDatabase.getInstance().getReference("Booking").orderByChild("saloonId").equalTo(uid);
        ;
        ;
        Query cancelBookingRef = FirebaseDatabase.getInstance().getReference("deleteBooking").orderByChild("saloonId").equalTo(uid);

        bookingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot bookingSnapshot) {
                cancelBookingRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot cancelSnapshot) {
                        Map<Integer, Integer> dailyBookingCounts = new HashMap<>();
                        Map<Integer, Integer> dailyCancelBookingCounts = new HashMap<>();

                        Calendar calendar = Calendar.getInstance();
                        int currentMonth = calendar.get(Calendar.MONTH) + 1; // Months are zero-based, so add 1
                        int currentYear = calendar.get(Calendar.YEAR);

                        // Fetch data for booking counts
                        for (DataSnapshot serviceSnapshot : bookingSnapshot.getChildren()) {
                            String date = serviceSnapshot.child("bookDate").getValue(String.class);
                            if (date != null) {
                                try {
                                    Date bookingDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(date);
                                    calendar.setTime(bookingDate);
                                    int bookingMonth = calendar.get(Calendar.MONTH) + 1; // Months are zero-based, so add 1
                                    int bookingYear = calendar.get(Calendar.YEAR);
                                    if (bookingMonth == currentMonth && bookingYear == currentYear) {
                                        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
                                        int count = dailyBookingCounts.getOrDefault(dayOfMonth, 0);
                                        dailyBookingCounts.put(dayOfMonth, count + 1);
                                    }
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }
                            }
                        }

                        // Fetch data for cancel booking counts
                        for (DataSnapshot serviceSnapshot : cancelSnapshot.getChildren()) {
                            String date = serviceSnapshot.child("bookDate").getValue(String.class);
                            if (date != null) {
                                try {
                                    Date cancelDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(date);
                                    calendar.setTime(cancelDate);
                                    int cancelMonth = calendar.get(Calendar.MONTH) + 1; // Months are zero-based, so add 1
                                    int cancelYear = calendar.get(Calendar.YEAR);
                                    if (cancelMonth == currentMonth && cancelYear == currentYear) {
                                        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
                                        int count = dailyCancelBookingCounts.getOrDefault(dayOfMonth, 0);
                                        dailyCancelBookingCounts.put(dayOfMonth, count + 1);
                                    }
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }
                            }
                        }

                        // Populate data into spline chart
                        List<Entry> bookingEntries = new ArrayList<>();
                        List<Entry> cancelBookingEntries = new ArrayList<>();
                        for (int i = 1; i <= calendar.getActualMaximum(Calendar.DAY_OF_MONTH); i++) {
                            bookingEntries.add(new Entry(i, dailyBookingCounts.getOrDefault(i, 0)));
                            cancelBookingEntries.add(new Entry(i, dailyCancelBookingCounts.getOrDefault(i, 0)));
                        }
// Create datasets
                        LineDataSet bookingDataSet = new LineDataSet(bookingEntries, "Daily Bookings");
                        bookingDataSet.setColor(Color.GREEN);
                        bookingDataSet.setCircleColor(Color.GREEN);
                        bookingDataSet.setCircleRadius(4f);
                        bookingDataSet.setDrawValues(false); // Disable drawing values on data points
                        LineDataSet cancelBookingDataSet = new LineDataSet(cancelBookingEntries, "Daily Cancelled Bookings");
                        cancelBookingDataSet.setColor(Color.parseColor("#FFA500")); // Set cancel booking line color to orange
                        cancelBookingDataSet.setCircleColor(Color.parseColor("#FFA500"));
                        cancelBookingDataSet.setCircleRadius(4f);
                        cancelBookingDataSet.setDrawValues(false); // Disable drawing values on data points
                        bookingDataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
                        bookingDataSet.setCubicIntensity(0.2f);
                        cancelBookingDataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
                        cancelBookingDataSet.setCubicIntensity(0.2f);
                        LineData lineData = new LineData(bookingDataSet, cancelBookingDataSet);
                        lineData.setValueTextSize(12f);
                        lineData.setValueTextColor(Color.BLACK);
                        splineChart.setData(lineData);
                        splineChart.invalidate();
                        XAxis xAxis = splineChart.getXAxis();
                        xAxis.setValueFormatter(new IndexAxisValueFormatter(getDayLabels(calendar.getActualMaximum(Calendar.DAY_OF_MONTH))));
                        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
                        YAxis yAxisRight = splineChart.getAxisRight();
                        yAxisRight.setEnabled(false);
                        splineChart.getDescription().setEnabled(false); // Disable chart description
                        splineChart.setDrawGridBackground(false); // Disable drawing behind chart
                        splineChart.setDrawBorders(false); // Disable drawing chart borders
                        splineChart.getLegend().setEnabled(false); // Disable chart legend

                        // Add animation
                        splineChart.animateX(1000); // Animate horizontal axis
                        splineChart.animateY(1000); // Animate vertical axis
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Handle onCancelled event
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle onCancelled event
            }
        });
    }

    private String[] getDayLabels(int daysInMonth) {
        String[] labels = new String[daysInMonth];
        for (int i = 0; i < daysInMonth; i++) {
            labels[i] = String.valueOf(i + 1);
        }
        return labels;
    }

    private void fetchTotalBookingsAndCancelledBookings() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            DatabaseReference bookingRef = FirebaseDatabase.getInstance().getReference("Booking");
            Query userBookingsQuery = bookingRef.orderByChild("saloonId").equalTo(userId);
            userBookingsQuery.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    int totalBookings = (int) dataSnapshot.getChildrenCount();
                    fetchTotalCancelledBookings(totalBookings);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    // Handle error
                }
            });
        }
    }

    private void fetchTotalCancelledBookings(final int totalBookings) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            DatabaseReference bookingRef = FirebaseDatabase.getInstance().getReference("deleteBooking");
            Query userCancelledBookingsQuery = bookingRef.orderByChild("saloonId").equalTo(userId);
            userCancelledBookingsQuery.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    int totalCancelledBookings = (int) dataSnapshot.getChildrenCount();
                    calculateAndLogPercentages(totalBookings, totalCancelledBookings);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                }
            });
        }
    }

    private void calculateAndLogPercentages(int totalBookings, int totalCancelledBookings) {
        int total = totalBookings + totalCancelledBookings;
        float bookingPercentage = ((float) totalBookings / total) * 100;
        float cancelBookingPercentage = ((float) totalCancelledBookings / total) * 100;
        String formattedBookingPercentage = String.format("%.2f", bookingPercentage);
        String formattedCancelBookingPercentage = String.format("%.2f", cancelBookingPercentage);
        cancelBookingPercentageTextView.setText(formattedCancelBookingPercentage);
        bookingPercentageTextView.setText(formattedBookingPercentage);
    }
}
