package com.example.salon_app_6;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.icu.text.SimpleDateFormat;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.example.salon_app_6.Models.GetToken;
import com.example.salon_app_6.Models.UserDetails;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.Objects;

public class OwnerSignupPage extends AppCompatActivity {

    LinearLayout btnsignin;
    TextInputEditText edtname, edtemail, edtpassword, edtconfirmpass;
    Button btnsignup;

    @SuppressLint({"WrongViewCast", "MissingInflatedId"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_signup_page);

        btnsignin = findViewById(R.id.custsignin);
        edtname = findViewById(R.id.edtownername);
        edtemail = findViewById(R.id.edtowneremail);
        edtpassword = findViewById(R.id.edtownerpassword);
        edtconfirmpass = findViewById(R.id.edtownerconpassword);
        btnsignup = findViewById(R.id.btnownersignup);

        edtname.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No implementation needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // No implementation needed
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!TextUtils.isEmpty(s)) {
                    String name = s.toString();
                    String capitalized = name.substring(0, 1).toUpperCase() + name.substring(1);
                    edtname.removeTextChangedListener(this); // Remove the listener to avoid infinite loop
                    edtname.setText(capitalized); // Set the capitalized text
                    edtname.setSelection(capitalized.length()); // Move the cursor to the end of the text
                    edtname.addTextChangedListener(this); // Add the listener back
                }
            }
        });
        btnsignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = edtname.getText().toString();
                String email = edtemail.getText().toString();
                String password = edtpassword.getText().toString();
                String confirmpass = edtconfirmpass.getText().toString();
                name = name.substring(0, 1).toUpperCase() + name.substring(1);
                if (TextUtils.isEmpty(name)) {
                    Toast.makeText(OwnerSignupPage.this, "Please Enter your Name", Toast.LENGTH_SHORT).show();
                    edtname.setError("Name is required");
                    edtname.requestFocus();
                } else if (TextUtils.isEmpty(email)) {
                    Toast.makeText(OwnerSignupPage.this, "Please Enter your email", Toast.LENGTH_SHORT).show();
                    edtemail.setError("Email is required");
                    edtemail.requestFocus();
                } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(OwnerSignupPage.this, "Please re-enter your email", Toast.LENGTH_SHORT).show();
                    edtemail.setError("Valid email is required");
                    edtemail.requestFocus();
                } else if (TextUtils.isEmpty(password)) {
                    Toast.makeText(OwnerSignupPage.this, "Please Enter your password", Toast.LENGTH_SHORT).show();
                    edtpassword.setError("Password is required");
                    edtpassword.requestFocus();
                } else if (!isValidPassword(password)) {
                    Toast.makeText(OwnerSignupPage.this, "Password should contain at least one uppercase letter, one lowercase letter, one digit, one special character, and be at least 6 characters long", Toast.LENGTH_SHORT).show();
                    edtpassword.setError("Invalid password format");
                    edtpassword.requestFocus();
                } else if (TextUtils.isEmpty(confirmpass)) {
                    Toast.makeText(OwnerSignupPage.this, "Please Enter your confirm password", Toast.LENGTH_SHORT).show();
                    edtconfirmpass.setError("Confirm password is required");
                    edtconfirmpass.requestFocus();
                } else if (!password.equals(confirmpass)) {
                    Toast.makeText(OwnerSignupPage.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                    edtconfirmpass.setError("Password does not match");
                    edtconfirmpass.requestFocus();
                } else {
                    registerUser(name, email, password);
                }
            }
        });

        btnsignin = findViewById(R.id.ownrSignin);
        btnsignin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(OwnerSignupPage.this, SigninPage.class);
                startActivity(i);
            }
        });
    }

    private boolean isValidPassword(String password) {
        String passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{6,}$";
        return password.matches(passwordPattern);
    }

    private void registerUser(String name, String email, String password) {
        String hashedPassword = hashPassword(password);
        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.createUserWithEmailAndPassword(email, hashedPassword).addOnCompleteListener(OwnerSignupPage.this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    Toast.makeText(OwnerSignupPage.this, "User registered successfully", Toast.LENGTH_SHORT).show();
                    FirebaseUser firebaseUser = auth.getCurrentUser();
                    String uid = firebaseUser.getUid();
                    int usertype = 1;
                    Date currentDate = new Date();
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                    String registrationDate = dateFormat.format(currentDate);
                    UserDetails writeUserDetails = new UserDetails(uid, name, email, hashedPassword, usertype);
                    writeUserDetails.setRegisterDate(registrationDate);
                    // Retrieve FCM token and set it in UserDetails
                    GetToken.retrieveFCMToken(new GetToken.TokenCallback() {
                        @Override
                        public void onTokenReceived(String token) {
                            writeUserDetails.setToken(token);

                            // Store user details in Firebase Realtime Database
                            DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users");
                            databaseReference.child(uid).setValue(writeUserDetails).addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    if (task.isSuccessful()) {
                                        firebaseUser.sendEmailVerification();
                                        Toast.makeText(OwnerSignupPage.this, "User Registered Successfully. Please verify your email", Toast.LENGTH_SHORT).show();
                                        Intent i = new Intent(OwnerSignupPage.this, ShopDetails.class);
                                        startActivity(i);
                                    } else {
                                        Toast.makeText(OwnerSignupPage.this, "User registration failed. Please try again", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                        }
                    });
                } else {
                    // Handle registration failures
                    try {
                        throw task.getException();
                    } catch (FirebaseAuthWeakPasswordException e) {
                        edtpassword.setError("Your password is too weak");
                        edtpassword.requestFocus();
                    } catch (FirebaseAuthInvalidCredentialsException e) {
                        edtemail.setError("Your email is invalid or already in use. Kindly re-enter.");
                        edtemail.requestFocus();
                    } catch (FirebaseAuthUserCollisionException e) {
                        edtemail.setError("User is already registered with this email. Use another email.");
                        edtemail.requestFocus();
                    } catch (Exception e) {
                        Log.e("register", e.getMessage());
                        Toast.makeText(OwnerSignupPage.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder stringBuilder = new StringBuilder();
            for (byte b : hashedBytes) {
                stringBuilder.append(String.format("%02x", b));
            }
            return stringBuilder.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

}
