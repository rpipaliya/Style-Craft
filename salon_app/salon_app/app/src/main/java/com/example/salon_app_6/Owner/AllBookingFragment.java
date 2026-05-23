package com.example.salon_app_6.Owner;

import android.content.Intent;
import android.icu.text.SimpleDateFormat;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.salon_app_6.Owner.AllBooking;
import com.example.salon_app_6.Owner.AllBookingAdapter;
import com.example.salon_app_6.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

public class AllBookingFragment extends Fragment {
    private List<AllBooking> historyList = new ArrayList<>();
    private RecyclerView recyclerView;
    private FirebaseDatabase fbd = FirebaseDatabase.getInstance();
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    Date mergedCurrentDateTime;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_all_booking, container, false);
        Date currentDate = Calendar.getInstance().getTime();

        Date currentTime = new Date();
        mergedCurrentDateTime = mergeDateTime(currentDate, currentTime);

        recyclerView = view.findViewById(R.id.recyclerview);

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            String uid = currentUser.getUid();
            DatabaseReference bookingRef = fbd.getReference("Booking");

            bookingRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    historyList.clear();
                    for (DataSnapshot serviceSnapshot : snapshot.getChildren()) {
                        String bookkey = serviceSnapshot.getKey();
                        String datauid = serviceSnapshot.child("saloonId").getValue(String.class);

                        String startTime = serviceSnapshot.child("startTime").getValue(String.class);
                        String convertedTime = convertTime(startTime);
                        String dateofdatabase = serviceSnapshot.child("bookDate").getValue(String.class);
                        String timeofdatabase = serviceSnapshot.child("endTime").getValue(String.class);

                        if (dateofdatabase != null && timeofdatabase != null) {
                            Date dateofdata = stringToDate(dateofdatabase);
                            Date timeofdata = stringToTime(timeofdatabase);
                            if (dateofdata != null && timeofdata != null) {
                                Date mergedDatabaseTimeandDate = mergeDateTime(dateofdata, timeofdata);

                                if (uid.equals(datauid) && mergedDatabaseTimeandDate.after(mergedCurrentDateTime)) {

                                    AllBooking bookingHistory = new AllBooking(serviceSnapshot.child("bid").getValue(String.class), serviceSnapshot.child("bookDate").getValue(String.class), convertedTime, serviceSnapshot.child("nameAll").getValue(String.class), serviceSnapshot.child("priceAll").getValue(String.class), serviceSnapshot.child("uid").getValue(String.class));
                                    historyList.add(bookingHistory);
                                }
                            }
                        }
                    }
                    Collections.sort(historyList, new Comparator<AllBooking>() {
                        @Override
                        public int compare(AllBooking o1, AllBooking o2) {
                            Date date1 = mergeDateTime(stringToDate(o1.getBookDate()), stringToTime(o1.getStartTime()));
                            Date date2 = mergeDateTime(stringToDate(o2.getBookDate()), stringToTime(o2.getStartTime()));
                            return date1.compareTo(date2);
                        }
                    });

                    AllBookingAdapter allBookingAdapter = new AllBookingAdapter(getActivity(), historyList);
                    recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
                    recyclerView.setAdapter(allBookingAdapter);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
        } else {
            Toast.makeText(getActivity(), "No user logged in", Toast.LENGTH_SHORT).show();
        }

        return view;
    }


    public static String convertTime(String timeString) {
        SimpleDateFormat inputFormat = new SimpleDateFormat("HH:mm");
        SimpleDateFormat outputFormat = new SimpleDateFormat("hh:mm a");

        try {
            Date date = inputFormat.parse(timeString);
            return outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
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

    private static Date stringToDate(String dateString) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        try {
            return dateFormat.parse(dateString);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static Date stringToTime(String timeString) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm");
        try {
            return dateFormat.parse(timeString);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }
}
