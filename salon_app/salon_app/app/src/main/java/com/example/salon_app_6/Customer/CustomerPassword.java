package com.example.salon_app_6.Customer;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.salon_app_6.Models.UserDetails;
import com.example.salon_app_6.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;


public class CustomerPassword extends Fragment {
    String tpass;
    FirebaseAuth auth;
    private Button updatepassword;

    private EditText oldpassword, newpassword, confirmpassword;

    public static CustomerPassword newInstance() {
        return new CustomerPassword();
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_customer_pasword, container, false);

        oldpassword = view.findViewById(R.id.edtProfileCustOldPassword);
        newpassword = view.findViewById(R.id.edtProfileCustNewPassword);
        confirmpassword = view.findViewById(R.id.edtProfileCustConfirmPassword);
        updatepassword = view.findViewById(R.id.btnUdtcustpassword);
        auth = FirebaseAuth.getInstance();
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            Toast.makeText(getActivity(), " 3 Something wrong: User details not available", Toast.LENGTH_SHORT).show();
        } else {
            showUserProfile(firebaseUser);
        }
        updatepassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String oldpass = oldpassword.getText().toString();
                String newpass = newpassword.getText().toString();
                String confirmpass = confirmpassword.getText().toString();

                // Check if passwords are not empty
                if (!oldpass.isEmpty() && !newpass.isEmpty() && !confirmpass.isEmpty()) {
                    // Hash the new password
                    String hashNewPassword = hashPassword(newpass);

                    // Check if hashing was successful
                    if (hashNewPassword != null) {
                        // Check if tpass is not null
                        if (tpass != null) {
                            // Retrieve the hashed old password from the database
                            String hashedOldPasswordFromDB = tpass;
                            // Hash the old password entered by the user
                            String hashedOldPasswordEntered = hashPassword(oldpass);

                            // Check if both hashed old passwords match
                            if (hashedOldPasswordFromDB.equals(hashedOldPasswordEntered)) {
                                // Check if the new password is different from the old one
                                if (!hashedOldPasswordFromDB.equals(hashNewPassword)) {
                                    // Check if the new password matches the confirm password
                                    if (newpass.equals(confirmpass)) {
                                        // Call the method to update the password
                                        updateFieldValue("password", hashNewPassword);

                                        // Clear the input fields
                                        oldpassword.setText("");
                                        newpassword.setText("");
                                        confirmpassword.setText("");

                                        Toast.makeText(getActivity(), "Password Updated Successfully!", Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(getActivity(), "New Password and Confirm Password do not match", Toast.LENGTH_SHORT).show();
                                    }
                                } else {
                                    Toast.makeText(getActivity(), "Old Password and New Password are the same", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(getActivity(), "Old Password is incorrect", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(getActivity(), "Error: User password not retrieved", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(getActivity(), "Error: Unable to hash new password", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getActivity(), "Please fill in all the fields", Toast.LENGTH_SHORT).show();
                }
            }
        });
        return view;
    }

    private void showUserProfile(FirebaseUser firebaseUser) {
        String userid = firebaseUser.getUid();
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users").child(userid);

        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (snapshot.exists()) {
                    // Get the UserDetails object from the snapshot
                    UserDetails userDetails = snapshot.getValue(UserDetails.class);

                    if (userDetails != null) {
                        // Retrieve the hashed password from UserDetails
                        tpass = userDetails.getPassword();

                    } else {
                        Log.d("UserProfile", "UserDetails is null");
                        Toast.makeText(getActivity(), "Something wrong: User details not found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.d("UserProfile", "Snapshot does not exist");
                    Toast.makeText(getActivity(), "Something wrong: User details not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getActivity(), "Something wrong: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("UserProfile", "Database Error: " + error.getMessage());
            }
        });
    }

    private void updateFieldValue(final String fieldName, final String newValue) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);
        userRef.child(fieldName.toLowerCase()).setValue(newValue);
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }
}
