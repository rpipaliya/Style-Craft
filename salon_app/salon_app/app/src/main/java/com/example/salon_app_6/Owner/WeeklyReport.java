package com.example.salon_app_6.Owner;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import com.example.salon_app_6.R;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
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
import java.util.concurrent.atomic.AtomicInteger;

public class WeeklyReport extends Fragment {

    private BarChart barChart;
    private PieChart pieChart;
    private FirebaseDatabase fbd = FirebaseDatabase.getInstance();
    private DatabaseReference database;
    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
    String sid = currentUser.getUid();
    LineChart splineChart;

    public static WeeklyReport newInstance() {
        return new WeeklyReport();
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_weekly_report, container, false);
        barChart = view.findViewById(R.id.barChart);
        splineChart = view.findViewById(R.id.splineChart);
        database = fbd.getReference();
        fetchDataForBarChart();
        fetchDataForSplineChart();
        return view;
    }

    private void fetchDataForBarChart() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String salonId = currentUser.getUid();
            Query bookingRef = fbd.getReference("Booking").orderByChild("saloonId").equalTo(sid);;
            bookingRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    int[] bookingCounts = new int[7];
                    String[] daysOfWeek = new String[]{"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
                    for (DataSnapshot serviceSnapshot : snapshot.getChildren()) {
                        String date = serviceSnapshot.child("bookDate").getValue(String.class);
                        String saloonIdData = serviceSnapshot.child("saloonId").getValue(String.class);
                        if (date != null && saloonIdData != null && saloonIdData.equals(salonId)) {
                            Calendar calendar = Calendar.getInstance();
                            Date parsedDate = stringToDate(date);
                            if (parsedDate != null) {
                                calendar.setTime(parsedDate);
                                int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1;
                                bookingCounts[dayOfWeek]++;
                            }
                        }
                    }
                    List<BarEntry> entries = new ArrayList<>();
                    for (int i = 0; i < bookingCounts.length; i++) {
                        entries.add(new BarEntry(i, bookingCounts[i]));
                    }
                    ArrayList<Integer> colors = new ArrayList<>();
                    for (int i = 0; i < entries.size(); i++) {
                        colors.add(Color.rgb((int) (Math.random() * 255), (int) (Math.random() * 255), (int) (Math.random() * 255)));
                    }
                    BarDataSet barDataSet = new BarDataSet(entries, "Current Weekly Bookings");
                    barDataSet.setColors(colors);
                    barDataSet.setValueFormatter(new ValueFormatter() {
                        @Override
                        public String getFormattedValue(float value) {
                            return String.format(Locale.getDefault(), "%.1f", value);
                        }
                    });
                    BarData barData = new BarData(barDataSet);
                    barChart.setData(barData);
                    barChart.invalidate();
                    XAxis xAxis = barChart.getXAxis();
                    xAxis.setValueFormatter(new IndexAxisValueFormatter(daysOfWeek));
                    xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    // Handle onCancelled event
                }
            });
        }
    }

    private Date stringToDate(String dateString) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            return dateFormat.parse(dateString);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void fetchDataForSplineChart() {
        Query paymentRef = fbd.getReference("Payment").orderByChild("saloonId").equalTo(sid);
        paymentRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Initialize a map to hold monthly payments for the current year
                Map<Integer, Float> monthlyPayments = new HashMap<>();
                for (int i = 0; i < 12; i++) {
                    monthlyPayments.put(i, 0f);
                }

                // Get the current year
                Calendar calendar = Calendar.getInstance();
                int currentYear = calendar.get(Calendar.YEAR);

                // Iterate through payment data to aggregate payments month-wise
                for (DataSnapshot paymentSnapshot : snapshot.getChildren()) {
                    String paymentDate = paymentSnapshot.child("paymentDate").getValue(String.class);
                    String saloonAmountStr = paymentSnapshot.child("saloonAmount").getValue(String.class);
                    if (paymentDate != null && saloonAmountStr != null) {
                        try {
                            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(paymentDate);
                            calendar.setTime(date);
                            int paymentYear = calendar.get(Calendar.YEAR);
                            if (paymentYear == currentYear) {
                                int paymentMonth = calendar.get(Calendar.MONTH); // Months are zero-based
                                float saloonAmount = Float.parseFloat(saloonAmountStr); // Convert string to float
                                float currentAmount = monthlyPayments.get(paymentMonth);
                                monthlyPayments.put(paymentMonth, currentAmount + saloonAmount);
                            }
                        } catch (ParseException e) {
                            e.printStackTrace();
                        } catch (NumberFormatException e) {
                            // Handle conversion error
                            e.printStackTrace();
                            // Log or display an error message
                            // For example:
                            // Toast.makeText(getContext(), "Error converting amount to float", Toast.LENGTH_SHORT).show();
                        }
                    }
                }

                // Prepare data for the line chart
                List<Entry> entries = new ArrayList<>();
                for (int i = 0; i < 12; i++) {
                    entries.add(new Entry(i, monthlyPayments.get(i)));
                }

                // Create a dataset for the line chart
                LineDataSet lineDataSet = new LineDataSet(entries, "Monthly Payments");
                lineDataSet.setColor(Color.BLUE);
                lineDataSet.setCircleColor(Color.BLUE);
                lineDataSet.setCircleRadius(4f);
                lineDataSet.setDrawValues(false); // Disable drawing values on data points

                // Customize the appearance of the line chart
                lineDataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
                lineDataSet.setCubicIntensity(0.2f);

                // Create and customize the data object for the line chart
                LineData lineData = new LineData(lineDataSet);
                lineData.setValueTextSize(12f);
                lineData.setValueTextColor(Color.BLUE);

                // Set data to the chart
                splineChart.setData(lineData);

                // Refresh chart
                splineChart.invalidate();

                // Customize X-axis labels to show month names
                XAxis xAxis = splineChart.getXAxis();
                xAxis.setValueFormatter(new IndexAxisValueFormatter(new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"}));
                xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);

                // Customize Y-axis
                YAxis yAxisRight = splineChart.getAxisRight();
                yAxisRight.setEnabled(false); // Disable right Y-axis

                // Customize chart appearance
                splineChart.getDescription().setEnabled(false); // Disable chart description
                splineChart.setDrawGridBackground(false); // Disable drawing behind chart
                splineChart.setDrawBorders(false); // Disable drawing chart borders
                splineChart.getLegend().setEnabled(false); // Disable chart legend

                // Add animation
                splineChart.animateX(1000);
                splineChart.animateY(1000); // Animate vertical axis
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


}