package com.example.salon_app_6.Customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import com.example.salon_app_6.Payment;
import com.example.salon_app_6.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class BillOfService extends AppCompatActivity implements PaymentResultListener {
    TextView dateTxt, timeTxt, paymentDate;
    Button btn;
    FirebaseAuth auth = FirebaseAuth.getInstance();
    ImageView imgBack;
    TextView totalPay;
    String notificationMessage = "ok message is sent";
    String FCM_MESSAGE_URL = "https://fcm.googleapis.com/fcm/send";
    String SERVER_KEY = "AAAAygkvnzw:APA91bGIGRQ-VODCDSmP1PAiG8ASyEbJXnGCJklohfiEJ_W_arcd2waVQixc-bRaQbqlrMarSxYYIK_ig4DRYnic2jmpJRZ5lfaArgvLHvFqF8hTZcjrZeF_LdVwFKuzTg3-NvK66q_G";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    FirebaseUser firebaseUser;
    String uid;
    DatabaseReference userRef;
    String bookingDate, startTimeString;
    private DatabaseReference mDatabase;
    String allname;
    private final OkHttpClient mClient = new OkHttpClient();
    String bid, finalTimeString;
    String totalprice, timeall = null;
    String saloonId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_of_service);


        Checkout.preload(getApplicationContext());
        Intent intent = getIntent();

        paymentDate = findViewById(R.id.paymentDate);
        Date currentDate = new Date();

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String formattedDate = sdf.format(currentDate);

        paymentDate.setText(formattedDate);

        totalPay = findViewById(R.id.totalPay);
        dateTxt = findViewById(R.id.date);
        timeTxt = findViewById(R.id.time);
        btn = findViewById(R.id.btnBook);
        TableLayout tabLayout = findViewById(R.id.tableBill);
        imgBack = findViewById(R.id.backButton);

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        SharedPreferences sharedPreferences = getSharedPreferences("bill", MODE_PRIVATE);
        timeTxt.setText(intent.getStringExtra("showableTime"));
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("sloatTime", intent.getStringExtra("showableTime"));

        dateTxt.setText(sharedPreferences.getString("bookDate", null));
        String nameall = sharedPreferences.getString("name", null);
        saloonId = sharedPreferences.getString("SaloonId", null);
        timeall = sharedPreferences.getString("price", null);
        String priceall = sharedPreferences.getString("time", null);
        totalprice = sharedPreferences.getString("totalprice", null);
        String totaltime = sharedPreferences.getString("totaltime", null);
        if (nameall != null && priceall != null && timeall != null) {
            String[] name = nameall.split("/");
            String[] price = priceall.split("/");
            String[] time = timeall.split("/");
            for (int i = 0; i < name.length; i++) {
                TableRow tableRow = new TableRow(this);
                tableRow.setLayoutParams(new TableLayout.LayoutParams(
                        TableLayout.LayoutParams.MATCH_PARENT,
                        TableLayout.LayoutParams.WRAP_CONTENT));

                TextView serviceTextView = new TextView(this);
                TableRow.LayoutParams serviceParams = new TableRow.LayoutParams(
                        0,
                        TableRow.LayoutParams.WRAP_CONTENT,
                        1);
                serviceParams.setMarginStart(dpToPx(5));
                serviceTextView.setLayoutParams(serviceParams);
                serviceTextView.setText(name[i]);

                TextView priceTextView = new TextView(this);
                TableRow.LayoutParams priceParams = new TableRow.LayoutParams(
                        0,
                        TableRow.LayoutParams.WRAP_CONTENT,
                        1);
                priceParams.setMarginStart(dpToPx(5));
                priceTextView.setLayoutParams(priceParams);
                priceTextView.setText(price[i]);

                TextView timeTextView = new TextView(this);
                TableRow.LayoutParams timeParams = new TableRow.LayoutParams(
                        0,
                        TableRow.LayoutParams.WRAP_CONTENT,
                        1);
                timeParams.setMarginStart(dpToPx(5));
                timeTextView.setLayoutParams(timeParams);
                timeTextView.setText("₹" + time[i]);
                tableRow.addView(serviceTextView);
                tableRow.addView(priceTextView);
                tableRow.addView(timeTextView);
                tabLayout.addView(tableRow);
            }


            totalPay.setText("₹" + totalprice);
            firebaseUser = auth.getCurrentUser();
            if (firebaseUser != null) {
                uid = firebaseUser.getUid();
                userRef = FirebaseDatabase.getInstance().getReference().child("users");
            }
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    startTimeString = intent.getStringExtra("databaseTime");
                    String slotTimeString = sharedPreferences.getString("sloat", null);
                    allname = sharedPreferences.getString("name", null);
                    String allprice = sharedPreferences.getString("name", null);
                    SimpleDateFormat simpleTimeFormat = new SimpleDateFormat("HH:mm");
                    try {
                        Date startTime = simpleTimeFormat.parse(startTimeString);
                        int slotTimeMinutes = Integer.parseInt(slotTimeString);
                        Calendar calendar = Calendar.getInstance();
                        calendar.setTime(startTime);
                        calendar.add(Calendar.MINUTE, slotTimeMinutes - 1);
                        Date finalTime = calendar.getTime();
                        finalTimeString = simpleTimeFormat.format(finalTime);
                        bookingDate = sharedPreferences.getString("bookingDate", null);
                        bid = UUID.randomUUID().toString();
                        startpayment();

                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }
            });
        } else {
            Toast.makeText(BillOfService.this, "No data found", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendNotificationToSaloon(String saloonId) {
        if (firebaseUser != null && userRef != null) {
            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        String userId = userSnapshot.getKey();
                        if (userSnapshot.child("usertype").exists()) {
                            int userType = userSnapshot.child("usertype").getValue(Integer.class);
                            if (userType == 1 && saloonId.equalsIgnoreCase(userId)) {
                                String token = userSnapshot.child("token").getValue(String.class);
                                try {
                                    DateFormat targetFormat = new SimpleDateFormat("dd-MM-yyyy");
                                    DateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd");
                                    Date date = originalFormat.parse(bookingDate);
                                    String formattedDate = targetFormat.format(date);
                                    String replacedName = allname.replaceAll("/", ", ");

                                    SimpleDateFormat sdf24 = new SimpleDateFormat("HH:mm");
                                    Date d = sdf24.parse(startTimeString);
                                    SimpleDateFormat sdf12 = new SimpleDateFormat("hh:mm a");
                                    String time12Hour = sdf12.format(d);
                                    String icon = getResources().getResourceName(R.drawable.applogo);

                                    notificationMessage = "Thank you for booking your appointment. Your appointment is scheduled for " + formattedDate + " at " + time12Hour + ".\nServices booked: " + replacedName;
                                    sendMessage("Style Craft", token, icon, notificationMessage);
                                    Log.d("NotificationSaloon", notificationMessage);
                                } catch (Exception e) {
                                    Log.e("ErrorNotification", e.getMessage());
                                }
                            }
                        }
                    }
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Log.e("DatabaseError", databaseError.getMessage());
                }
            });
        } else {
            Toast.makeText(BillOfService.this, "User is not logged in", Toast.LENGTH_SHORT).show();
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    public void sendMessage(final String title, final String token, final String icon, final String message) {
        AsyncTask<String, Void, String> sendMessageTask = new AsyncTask<String, Void, String>() {
            @Override
            protected String doInBackground(String... strings) {
                try {
                    String message = strings[0];
                    JSONObject root = new JSONObject();
                    JSONObject notification = new JSONObject();
                    notification.put("body", message); // Use the message parameter
                    notification.put("title", title);  // Use the title parameter
                    notification.put("icon", icon);    // Set the icon
                    root.put("notification", notification);
                    root.put("to", token);
                    return postToFCM(root.toString());
                } catch (JSONException | IOException ex) {
                    ex.printStackTrace();
                    return null;
                }
            }

            @Override
            protected void onPostExecute(String result) {
                if (result != null) {
                    try {
                        JSONObject resultJson = new JSONObject(result);
                        int success = resultJson.getInt("success");
                        int failure = resultJson.getInt("failure");
                        Toast.makeText(BillOfService.this, "Message Success: " + success + ", Message Failed: " + failure, Toast.LENGTH_LONG).show();
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.e("ErrorSendingMessage", "JSONException: " + e.getMessage());
                        Toast.makeText(BillOfService.this, "Message Failed, Unknown error occurred.", Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(BillOfService.this, "Message Failed, Null response.", Toast.LENGTH_LONG).show();
                }
            }
        };

        sendMessageTask.execute(message);
    }


    private String postToFCM(String bodyString) throws IOException {
        RequestBody body = RequestBody.create(JSON, bodyString);
        Request request = new Request.Builder()
                .url(FCM_MESSAGE_URL)
                .post(body)
                .addHeader("Authorization", "key=" + SERVER_KEY)
                .build();
        try (Response response = mClient.newCall(request).execute()) {
            return response.body().string();
        }
    }

    private void bookService(String uid, String bid, String startTimeString, String finalTimeString, String bookingDate, String allname, String timeall, String saloonId, String paymentId, String paymentAmount) {
        Booking writeUserDetails = new Booking(uid, bid, startTimeString, finalTimeString, bookingDate, allname, timeall, saloonId, "0", paymentId, paymentAmount);
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Booking");
        databaseReference.child(bid).setValue(writeUserDetails).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    sendNotificationToSaloon(saloonId);
                } else {
                    Toast.makeText(BillOfService.this, "User booking failed.", Toast.LENGTH_SHORT).show();
                }
            }
        });
        DatabaseReference databaseReference1 = FirebaseDatabase.getInstance().getReference("Payment");
        Double ownerAmount = Double.parseDouble(totalprice) * 80 / 100;
        Double adminAmount = Double.parseDouble(totalprice) * 20 / 100;
        paymentId = databaseReference1.push().getKey();
        Date currentDate = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String formattedDate = dateFormat.format(currentDate);

        Payment payment = new Payment(paymentId, bid, uid, saloonId, String.valueOf(ownerAmount), String.valueOf(adminAmount), formattedDate);

        databaseReference1.child(paymentId).setValue(payment)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(BillOfService.this, "Payment added successfully!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(BillOfService.this, "Failed to add payment: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void startpayment() {
        Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_test_P1IGgqahdIII89");
        checkout.setImage(R.drawable.applogo);
        final Activity activity = this;
        try {
            JSONObject options = new JSONObject();
            options.put("name", "StyleCraft");
//            options.put("description", "Reference No. #123456");
            options.put("image", "");
//            options.put("order_id", "order_DBJOWzybf0sJbb");
            options.put("theme.color", "#3399cc");
            options.put("currency", "INR");
            options.put("amount", Integer.parseInt(totalprice) * 100);
            options.put("prefill.email", "amishabenramani@gmail.com");
            options.put("prefill.contact", "9988776655");
            JSONObject retryObj = new JSONObject();
            retryObj.put("enabled", true);
            retryObj.put("max_count", 4);
            options.put("retry", retryObj);
            checkout.open(activity, options);
        } catch (Exception e) {
            Log.e("TAG", "Error in starting Razorpay Checkout", e);
        }
    }

    @Override
    public void onPaymentSuccess(String s) {
        bookService(uid, bid, startTimeString, finalTimeString, bookingDate, allname, timeall, saloonId, s, totalprice);
        Log.d("ONSUCCESS", "onPaymentSuccess: " + s);
        Intent i = new Intent(BillOfService.this, customerMainscreen.class);
        startActivity(i);
//        Toast.makeText(this, "onPaymentSuccess: " + s, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onPaymentError(int i, String s) {
        Log.d("ONERROR", "onPaymentError: " + s);
    }


    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a =
                Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                        Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                                Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = R * c;
        return distance;
    }



//    public static void getAddressFromLocation(Context context, String addressString) {
//        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
//        try {
//            List<Address> addresses = geocoder.getFromLocationName(addressString, 1);
//            if (addresses != null && addresses.size() > 0) {
//                Address address = addresses.get(0);
//                double latitude = address.getLatitude();
//                double longitude = address.getLongitude();
//
//                Toast.makeText(context, ""+"Latitude: " + latitude + ", Longitude: " + longitude, Toast.LENGTH_SHORT).show();
//                System.out.println();
//            } else {
//                // Address not found
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
}