package com.example.salon_app_6.Owner;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.example.salon_app_6.Models.DayTime;
import com.example.salon_app_6.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;

public class TimeSchedule extends AppCompatActivity {
    private DatabaseReference databaseReference;
    private FirebaseAuth mAuth;
    private EditText[] openTimeEditTexts;
    private EditText[] closeTimeEditTexts;

    private AppCompatButton btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_time_shedule);
        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("times");

        // Initialize EditText arrays for open and close times
        openTimeEditTexts = new EditText[]{
                findViewById(R.id.mondayOpenTime),
                findViewById(R.id.tuesdayOpenTime),
                findViewById(R.id.wednesdayOpenTime),
                findViewById(R.id.thursdayOpenTime),
                findViewById(R.id.fridayOpenTime),
                findViewById(R.id.saturdayOpenTime),
                findViewById(R.id.sundayOpenTime)
        };

        closeTimeEditTexts = new EditText[]{
                findViewById(R.id.mondayCloseTime),
                findViewById(R.id.tuesdayCloseTime),
                findViewById(R.id.wednesdayCloseTime),
                findViewById(R.id.thursdayCloseTime),
                findViewById(R.id.fridayCloseTime),
                findViewById(R.id.saturdayCloseTime),
                findViewById(R.id.sundayCloseTime)
        };

        // Retrieve and set data for each day
        retrieveAndSetData("Monday", 0);
        retrieveAndSetData("Tuesday", 1);
        retrieveAndSetData("Wednesday", 2);
        retrieveAndSetData("Thursday", 3);
        retrieveAndSetData("Friday", 4);
        retrieveAndSetData("Saturday", 5);
        retrieveAndSetData("Sunday", 6);

        // Set click listeners for each day's open and close time EditText fields
        setClickListeners();

        // Set click listener for save button
        btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveTimeData();
                startActivity(new Intent(TimeSchedule.this, ownerMainscreen.class));
            }
        });
    }

    private void setClickListeners() {
        for (int i = 0; i < openTimeEditTexts.length; i++) {
            final int index = i;
            openTimeEditTexts[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    setTime(openTimeEditTexts[index]);
                }
            });

            closeTimeEditTexts[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    setTime(closeTimeEditTexts[index]);
                }
            });
        }
    }

    private void saveTimeData() {
        for (int i = 0; i < openTimeEditTexts.length; i++) {
            String dayName = getDayName(i);
            String openTime = openTimeEditTexts[i].getText().toString();
            String closeTime = closeTimeEditTexts[i].getText().toString();
            addTime(dayName, openTime, closeTime);
        }
    }

    private String getDayName(int index) {
        switch (index) {
            case 0:
                return "Monday";
            case 1:
                return "Tuesday";
            case 2:
                return "Wednesday";
            case 3:
                return "Thursday";
            case 4:
                return "Friday";
            case 5:
                return "Saturday";
            case 6:
                return "Sunday";
            default:
                return "";
        }
    }

    private void addTime(String dayName, String open, String close) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users").child(userId).child("Time").child(dayName);

            // Convert 12-hour format with AM/PM indication to 24-hour format
            open = convertTo24HourFormat(open);
            close = convertTo24HourFormat(close);

            DayTime dayTime = new DayTime();
            dayTime.setOpen(open);
            dayTime.setClose(close);
            databaseReference.setValue(dayTime)
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void aVoid) {
                            showToast("Time added successfully for " + dayName);
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            showToast("Error adding time for " + dayName);
                        }
                    });
        }
    }

    private String convertTo24HourFormat(String time) {
        try {
            Calendar calendar = Calendar.getInstance();
            int hour = Integer.parseInt(time.substring(0, 2));
            int minute = Integer.parseInt(time.substring(3, 5));
            String amPm = time.substring(6);

            if (amPm.equalsIgnoreCase("PM") && hour != 12) {
                hour += 12;
            } else if (amPm.equalsIgnoreCase("AM") && hour == 12) {
                hour = 0;
            }

            return String.format("%02d:%02d", hour, minute);
        } catch (Exception e) {
            e.printStackTrace();
            return time; // Return original time if conversion fails
        }
    }

    private void setTime(final EditText editText) {
        final Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, new TimePickerDialog.OnTimeSetListener() {
            @Override
            public void onTimeSet(TimePicker timePicker, int hourOfDay, int minute) {
                String amPm;
                if (hourOfDay < 12) {
                    amPm = "AM";
                } else {
                    amPm = "PM";
                    if (hourOfDay > 12) {
                        hourOfDay -= 12;
                    }
                }
                String formattedTime = String.format("%02d:%02d %s", hourOfDay, minute, amPm);
                editText.setText(formattedTime);
            }
        }, hour, minute, false);
        timePickerDialog.show();
    }

    private void retrieveAndSetData(String dayName, final int index) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users").child(userId).child("Time").child(dayName);

            databaseReference.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        DayTime dayTime = dataSnapshot.getValue(DayTime.class);
                        if (dayTime != null) {
                            String formattedOpenTime = formatTime(dayTime.getOpen());
                            String formattedCloseTime = formatTime(dayTime.getClose());

                            openTimeEditTexts[index].setText(formattedOpenTime);
                            closeTimeEditTexts[index].setText(formattedCloseTime);
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                }
            });
        }
    }

    private String formatTime(String time) {
        try {
            String[] splitTime = time.split(":");
            int hour = Integer.parseInt(splitTime[0]);
            int minute = Integer.parseInt(splitTime[1]);
            String amPm;

            if (hour >= 12) {
                amPm = "PM";
                if (hour > 12) {
                    hour -= 12;
                }
            } else {
                amPm = "AM";
                if (hour == 0) {
                    hour = 12;
                }
            }

            return String.format("%02d:%02d %s", hour, minute, amPm);
        } catch (Exception e) {
            e.printStackTrace();
            return time;
        }
    }


    private void showToast(String message) {
        if (message != null && !message.isEmpty()) {
            Toast.makeText(TimeSchedule.this, message, Toast.LENGTH_SHORT).show();
        }
    }
}
