package com.example.salon_app_6.Owner;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.salon_app_6.R;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class MonthlyReport extends Fragment {

    private BarChart barChart;
    private FirebaseDatabase fbd = FirebaseDatabase.getInstance();
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    PieChart pieChart, pieChart1;
    private DatabaseReference database;
    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
    String sid = currentUser.getUid();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_monthly_report, container, false);
        pieChart = view.findViewById(R.id.pieChart);
        pieChart1 = view.findViewById(R.id.pieChart1);

        // Initialize the database reference
        database = fbd.getReference(); // Add this line to initialize the database reference

        displayPercentageInPieChart();
        calculateTopBookingTimeSlots();
        return view;
    }


    public static MonthlyReport newInstance() {
        return new MonthlyReport();
    }

    private void displayPercentageInPieChart() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String saloonId = currentUser.getUid();
            Query bookingRef = FirebaseDatabase.getInstance().getReference("Booking").orderByChild("saloonId").equalTo(saloonId);
            bookingRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    int totalBookings = 0;
                    final HashMap<String, Integer> serviceCountMap = new HashMap<>();

                    // Count bookings for each service
                    for (DataSnapshot serviceSnapshot : snapshot.getChildren()) {
                        String serviceName = serviceSnapshot.child("nameAll").getValue(String.class);
                        String saloonIdData = serviceSnapshot.child("saloonId").getValue(String.class);
                        if (serviceName != null && saloonIdData != null && saloonIdData.equals(saloonId)) {
                            String[] services = serviceName.split("/");
                            for (String service : services) {
                                serviceCountMap.put(service.trim(), serviceCountMap.getOrDefault(service.trim(), 0) + 1);
                                totalBookings++;
                            }
                        }
                    }

                    // Create entries for pie chart
                    List<PieEntry> entries = new ArrayList<>();
                    for (Map.Entry<String, Integer> entry : serviceCountMap.entrySet()) {
                        double percentage = (entry.getValue() / (double) totalBookings) * 100; // Cast totalBookings to double
                        String label = entry.getKey() + " (" + entry.getValue() + " times, " + String.format(Locale.getDefault(), "%.2f%%", percentage) + ")"; // Include percentage symbol
                        entries.add(new PieEntry((float) percentage, label));
                    }

                    // Create dataset
                    PieDataSet dataSet = new PieDataSet(entries, "Service Percentage");
                    dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
                    dataSet.setValueTextSize(12f);
                    dataSet.setValueFormatter(new PercentFormatter(pieChart)); // Use PercentFormatter

                    // Create pie data
                    PieData pieData = new PieData(dataSet);

                    // Set data to PieChart
                    pieChart.setData(pieData);
                    pieChart.getDescription().setEnabled(false);
                    pieChart.setDrawEntryLabels(false);
                    pieChart.invalidate();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    // Handle onCancelled event
                }
            });
        }
    }


    private void calculateTopBookingTimeSlots() {
        Query bookingsReference = database.child("Booking").orderByChild("saloonId").equalTo(sid);

        bookingsReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Map<Integer, Integer> bookingCounts = new HashMap<>();

                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    String startTime = dataSnapshot.child("startTime").getValue(String.class);
                    String endTime = dataSnapshot.child("endTime").getValue(String.class);

                    int startHour = Integer.parseInt(startTime.split(":")[0]);
                    int endHour = Integer.parseInt(endTime.split(":")[0]);

                    for (int hour = startHour; hour <= endHour; hour++) {
                        bookingCounts.put(hour, bookingCounts.getOrDefault(hour, 0) + 1);
                    }
                }

                List<Map.Entry<Integer, Integer>> sortedBookingCounts = new ArrayList<>(bookingCounts.entrySet());
                Collections.sort(sortedBookingCounts, (o1, o2) -> o2.getValue().compareTo(o1.getValue()));

                List<Map.Entry<Integer, Integer>> top3BookingSlots = sortedBookingCounts.subList(0, Math.min(sortedBookingCounts.size(), 3));

                displayBookingSlots(top3BookingSlots);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void displayBookingSlots(List<Map.Entry<Integer, Integer>> bookingSlots) {
        List<PieEntry> pieEntries = new ArrayList<>();
        int totalSlots = getTotalBookingsCount(); // Assuming this method returns total number of time slots
        for (Map.Entry<Integer, Integer> entry : bookingSlots) {
            int hour = entry.getKey();
            int count = entry.getValue();
            float percentage = ((float) count / totalSlots) * 100;

            // Format hour in AM/PM if greater than 12
            String hourText = (hour > 12) ? (hour - 12) + " PM" : hour + " AM";

            // Create a label for the pie chart entry
            String label = "Hour " + hourText + " (" + count + " bookings, " + String.format(Locale.getDefault(), "%.2f", percentage) + "%)";

            pieEntries.add(new PieEntry(percentage, label)); // Append the hour notation with percentage
        }

        PieDataSet pieDataSet = new PieDataSet(pieEntries, "");
        pieDataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        pieDataSet.setValueTextColor(Color.BLACK);
        pieDataSet.setValueTextSize(12f);
        pieDataSet.setSliceSpace(3f);
        pieDataSet.setAutomaticallyDisableSliceSpacing(true);

        PieData pieData = new PieData(pieDataSet);
        pieData.setValueFormatter(new PercentFormatter(pieChart1)); // Format values as percentage

        pieChart1.setData(pieData);
        pieChart1.setUsePercentValues(true);
        pieChart1.setDrawEntryLabels(false); // Disable entry labels
        pieChart1.setCenterTextSize(16f); // Set the center text size
        pieChart1.setCenterText(""); // Set center text to indicate percentage
        pieChart1.invalidate();
    }


    private int getTotalBookingsCount() {
        // You can also fetch total bookings count if needed
        // For now, return a sample value
        return 100;
    }

}
