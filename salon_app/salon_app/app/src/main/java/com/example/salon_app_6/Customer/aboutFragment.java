package com.example.salon_app_6.Customer;

import android.annotation.SuppressLint;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class aboutFragment extends Fragment {

    private TextView address, contact, about;
    private TextView[] dayOpenTextViews = new TextView[7];
    private TextView[] dayCloseTextViews = new TextView[7];
    private UserDetails userDetails;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_about, container, false);

        address = view.findViewById(R.id.aboutAddress);
        contact = view.findViewById(R.id.aboutcontact);
        about = view.findViewById(R.id.edtabout);

        dayOpenTextViews[0] = view.findViewById(R.id.timeMO);
        dayCloseTextViews[0] = view.findViewById(R.id.timeMoff);
        dayOpenTextViews[1] = view.findViewById(R.id.timetO);
        dayCloseTextViews[1] = view.findViewById(R.id.timetoff);
        dayOpenTextViews[2] = view.findViewById(R.id.timewO);
        dayCloseTextViews[2] = view.findViewById(R.id.timewoff);
        dayOpenTextViews[3] = view.findViewById(R.id.timethO);
        dayCloseTextViews[3] = view.findViewById(R.id.timethoff);
        dayOpenTextViews[4] = view.findViewById(R.id.timefO);
        dayCloseTextViews[4] = view.findViewById(R.id.timefoff);
        dayOpenTextViews[5] = view.findViewById(R.id.satOpen);
        dayCloseTextViews[5] = view.findViewById(R.id.satClose);
        dayOpenTextViews[6] = view.findViewById(R.id.sunOpen);
        dayCloseTextViews[6] = view.findViewById(R.id.sunClose);

        Bundle args = getArguments();
        if (args != null) {
            userDetails = (UserDetails) args.getSerializable("Modal");
            if (userDetails != null) {
                address.setText(userDetails.getShopaddress());
                contact.setText(userDetails.getUsercontact());
                about.setText(userDetails.getShopabout());

                new FetchUserDataTask().execute(userDetails.getOid());
            } else {
                Toast.makeText(getActivity(), "User details not found", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(getActivity(), "Arguments not passed", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    @SuppressLint("StaticFieldLeak")
    private class FetchUserDataTask extends AsyncTask<String, Void, Void> {

        @Override
        protected Void doInBackground(String... userIds) {
            if (userIds.length > 0) {
                String userId = userIds[0];
                fetchUserData(userId);
            }
            return null;
        }
    }

    private void fetchUserData(String userId) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users").child(userId).child("Time");
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (int i = 0; i < 7; i++) {
                        String openTime = dataSnapshot.child(getDayOfWeek(i)).child("open").getValue(String.class);
                        String closeTime = dataSnapshot.child(getDayOfWeek(i)).child("close").getValue(String.class);

                        if (openTime != null && closeTime != null) {
                            setAMPMText(dayOpenTextViews[i], openTime);
                            setAMPMText(dayCloseTextViews[i], closeTime);
                        } else {
                            Toast.makeText(getActivity(), "Opening or closing time not found for " + getDayOfWeek(i), Toast.LENGTH_SHORT).show();
                        }
                    }
                } else {
                    Toast.makeText(getActivity(), "Time data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(getActivity(), "Error fetching time data: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setAMPMText(TextView textView, String timeValue) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());

            Date time = inputFormat.parse(timeValue);
            if (time != null) {
                textView.setText(outputFormat.format(time));
            }
        } catch (ParseException e) {
            e.printStackTrace();
            Toast.makeText(getActivity(), "Error parsing time: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String getDayOfWeek(int dayIndex) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY); // Reset to Sunday
        calendar.add(Calendar.DAY_OF_WEEK, dayIndex); // Set to the required day of the week

        SimpleDateFormat sdf = new SimpleDateFormat("EEEE", Locale.getDefault());
        return sdf.format(calendar.getTime());
    }
}
