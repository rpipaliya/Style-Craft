package com.example.salon_app_6.Customer;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.salon_app_6.Models.Service;
import com.example.salon_app_6.Models.Time;
import com.example.salon_app_6.R;
import com.example.salon_app_6.View.TimeAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SelectTimeSloat extends AppCompatActivity {
    private RecyclerView recyclerView;
    private EditText edtSelectedDate;
    private String dayOfWeek;
    private int noofemp;
    private String apx, pri, allname;
    private int approximent, totalprice;
    private Service bookService;
    private List<Date> startTimeList = new ArrayList<>();
    private List<Date> endTimeList = new ArrayList<>();

    ImageView imgBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_time_sloat);

        recyclerView = findViewById(R.id.recyclerview);
        edtSelectedDate = findViewById(R.id.edtSelectedDate);
        imgBack = findViewById(R.id.imgBack);

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        Intent i = getIntent();
        allname = i.getStringExtra("name");
        apx = i.getStringExtra("time");
        pri = i.getStringExtra("price");
        approximent = Integer.parseInt(apx);
        totalprice = Integer.parseInt(pri);
        ArrayList<Service> serviceList = (ArrayList<Service>) getIntent().getSerializableExtra("Modal");
        if (serviceList != null && !serviceList.isEmpty()) {
            bookService = serviceList.get(0);
        }

        SharedPreferences sharedPreferences = getSharedPreferences("bill", MODE_PRIVATE);
        String empString = sharedPreferences.getString("beutician", null);
        noofemp = Integer.parseInt(empString);

        SimpleDateFormat simpleTimeFormat = new SimpleDateFormat("HH:mm");
        DatabaseReference bookingsRef = FirebaseDatabase.getInstance().getReference("Booking");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        // Fetching data from Firebase using AsyncTask
        new FetchBookingDataAsyncTask().execute(bookingsRef, simpleTimeFormat, sdf);

        // Date picker dialog
        edtSelectedDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDatePicker();
            }
        });
    }


    private class FetchBookingDataAsyncTask extends AsyncTask<Object, Void, Void> {
        @Override
        protected Void doInBackground(Object... objects) {
            DatabaseReference bookingsRef = (DatabaseReference) objects[0];
            SimpleDateFormat simpleTimeFormat = (SimpleDateFormat) objects[1];
            SimpleDateFormat sdf = (SimpleDateFormat) objects[2];

            bookingsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    HashMap<Date, Integer> startTimeCountMap = new HashMap<>();
                    HashMap<Date, Integer> endTimeCountMap = new HashMap<>();

                    // Iterate through the database snapshot
                    for (DataSnapshot bookingSnapshot : snapshot.getChildren()) {
                        String startTimeDataString = bookingSnapshot.child("startTime").getValue(String.class);
                        String endTimeDataString = bookingSnapshot.child("endTime").getValue(String.class);
                        String bookDateDataString = bookingSnapshot.child("bookDate").getValue(String.class);
                        if (startTimeDataString != null && endTimeDataString != null && bookDateDataString != null) {

                            try {
                                Date startTimeData = simpleTimeFormat.parse(startTimeDataString);
                                Date endTimeData = simpleTimeFormat.parse(endTimeDataString);
                                Date bookDateData = sdf.parse(bookDateDataString);

                                Date mergedDataStartTime = mergeDateTime(bookDateData, startTimeData);
                                Date mergedDataEndTime = mergeDateTime(bookDateData, endTimeData);

                                startTimeCountMap.put(mergedDataStartTime, startTimeCountMap.getOrDefault(mergedDataStartTime, 0) + 1);
                                endTimeCountMap.put(mergedDataEndTime, endTimeCountMap.getOrDefault(mergedDataEndTime, 0) + 1);

                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }
                    }

                    for (Map.Entry<Date, Integer> entry : startTimeCountMap.entrySet()) {
                        Date startTime = entry.getKey();
                        int count = entry.getValue();
                        if (count == noofemp) {
                            startTimeList.add(startTime);
                        }
                    }

                    for (Map.Entry<Date, Integer> entry : endTimeCountMap.entrySet()) {
                        Date endTime = entry.getKey();
                        int count = entry.getValue();
                        if (count == noofemp) {
                            endTimeList.add(endTime);
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(SelectTimeSloat.this, "Failed to fetch data from Firebase", Toast.LENGTH_SHORT).show();
                }
            });
            return null;
        }
    }


    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        int day = c.get(Calendar.DAY_OF_MONTH);
        int mon = c.get(Calendar.MONTH);
        int year = c.get(Calendar.YEAR);
        DatePickerDialog dialog = new DatePickerDialog(SelectTimeSloat.this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int i, int i1, int i2) {
                Calendar selectedDate = new GregorianCalendar(i, i1, i2);
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat show = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                String formattedDate = sdf.format(selectedDate.getTime());
                String showDate = show.format(selectedDate.getTime());
                SimpleDateFormat sdfDayOfWeek = new SimpleDateFormat("EEEE", Locale.getDefault());
                try {
                    Date date = sdf.parse(formattedDate);
                    dayOfWeek = sdfDayOfWeek.format(date);
                    edtSelectedDate.setText(formattedDate + " (" + dayOfWeek + ")");
                    SharedPreferences sharedPreferences = getSharedPreferences("bill", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("bookDate", showDate + " (" + dayOfWeek + ")");
                    editor.putString("bookingDate", formattedDate);
                    editor.apply();
                    dateOfSloat(bookService, dayOfWeek, formattedDate);
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
        }, year, mon, day);
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    public void dateOfSloat(@NonNull Service bookService, String fullDayName, String selectedDate) {
        DatabaseReference userDay = FirebaseDatabase.getInstance().getReference("users").child(bookService.getUid()).child("Time").child(fullDayName);

        userDay.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String openTimeString = snapshot.child("open").getValue(String.class);
                String closeTimeString = snapshot.child("close").getValue(String.class);
                SharedPreferences sharedPreferences = getSharedPreferences("bill", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();

                try {
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm");
                    int slottime = approximent + 10;
                    Date openTime = simpleDateFormat.parse(openTimeString);
                    Date closeTime = simpleDateFormat.parse(closeTimeString);

                    Calendar openCalendar = Calendar.getInstance();
                    openCalendar.setTime(openTime);
                    openCalendar.add(Calendar.MINUTE, -slottime);
                    openTime = openCalendar.getTime();

                    Calendar closeCalendar = Calendar.getInstance();
                    closeCalendar.setTime(closeTime);
                    closeCalendar.add(Calendar.MINUTE, -approximent);
                    closeTime = closeCalendar.getTime();

                    Date ot = openTime;

                    long intervalMillis = closeTime.getTime() - openTime.getTime();
                    long intervalMinutes = intervalMillis / (60 * 1000);

                    int noofsloat = (int) (intervalMinutes / slottime);

                    List<Time> timeList = new ArrayList<>();
                    boolean slotAvailable = false;

                    for (int i = 0; i < noofsloat; i++) {
                        int totalMinutes = ot.getHours() * 60 + ot.getMinutes() + slottime;
                        int newHours = totalMinutes / 60;
                        int newMinutes = totalMinutes % 60;
                        if (newHours >= 24) {
                            newHours %= 24;
                        }
                        String amPm;
                        int pmhour;
                        if (newHours > 12) {
                            amPm = "PM";
                            pmhour = newHours - 12;
                            ot.setHours(newHours);
                            ot.setMinutes(newMinutes);
                        } else {
                            pmhour = newHours;
                            amPm = "AM";
                            ot.setHours(newHours);
                            ot.setMinutes(newMinutes);
                        }

                        slotAvailable = isSlotAvailable(selectedDate, newHours, newMinutes, slottime);

                        if (slotAvailable) {
                            timeList.add(new Time(pmhour, newMinutes, amPm));
                        }

                        editor.putString("realTime", newHours + ":" + newMinutes);
                        editor.putString("sloat", String.valueOf(slottime));
                        editor.apply();
                    }

                    if (!slotAvailable) {
                        Toast.makeText(SelectTimeSloat.this, "No slots available for selected date and time range.", Toast.LENGTH_SHORT).show();
                    } else {
                        TimeAdapter timeAdapter = new TimeAdapter(SelectTimeSloat.this, timeList);
                        GridLayoutManager layoutManager = new GridLayoutManager(SelectTimeSloat.this, 3);
                        recyclerView.setLayoutManager(layoutManager);
                        recyclerView.setAdapter(timeAdapter);
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("TAG", "Error fetching data: " + error.getMessage());
            }
        });
    }


    private boolean isSlotAvailable(String selectedDate, int newHours, int newMinutes, int slottime) {
        try {
            SimpleDateFormat simpleTimeFormat = new SimpleDateFormat("HH:mm");
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date bookDate = sdf.parse(selectedDate);

            String realTime = newHours + ":" + newMinutes;
            Date time = simpleTimeFormat.parse(realTime);
            Date mergedStartTime = mergeDateTime(bookDate, time);
            Calendar calendar1 = Calendar.getInstance();
            calendar1.setTime(mergedStartTime);
            calendar1.add(Calendar.MINUTE, slottime);
            Date updatedTime = calendar1.getTime();
            Date mergedEndTime = mergeDateTime(bookDate, updatedTime);

            Calendar calendar = Calendar.getInstance();
            Date current = calendar.getTime();

            for (int j = 0; j < startTimeList.size(); j++) {
                Date pickupDate = startTimeList.get(j);
                Date dropDate = endTimeList.get(j);

                boolean condition1 = (pickupDate.compareTo(mergedStartTime) <= 0 && dropDate.compareTo(mergedStartTime) >= 0);
                boolean condition2 = (pickupDate.compareTo(mergedEndTime) <= 0 && dropDate.compareTo(mergedEndTime) >= 0);
                boolean condition3 = (pickupDate.compareTo(mergedStartTime) >= 0 && dropDate.compareTo(mergedEndTime) <= 0);
                boolean condition4 = (pickupDate.compareTo(mergedStartTime) >= 0 && dropDate.compareTo(mergedEndTime) <= 0);
                boolean condition5 = (pickupDate.compareTo(mergedStartTime) <= 0 && dropDate.compareTo(mergedEndTime) >= 0);

                if (condition1 || condition2 || condition3 || condition4 || condition5) {
                    return false;
                }

            }

            if (mergedStartTime.before(current)) {
                return false;
            }

            return true;
        } catch (ParseException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static Date mergeDateTime(Date date, Date time) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        Calendar timeCalendar = Calendar.getInstance();
        timeCalendar.setTime(time);
        int hour = timeCalendar.get(Calendar.HOUR_OF_DAY);
        int minute = timeCalendar.get(Calendar.MINUTE);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        return calendar.getTime();
    }
}
