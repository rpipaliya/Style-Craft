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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CustomerSignupPage extends AppCompatActivity {

    TextInputEditText edtname, edtemail, edtpassword, edtconfirmpass, edtcontact;

    Button btnsignup;
    LinearLayout btnsignin;

    @SuppressLint({"WrongViewCast", "MissingInflatedId"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_signup_page);

        btnsignin = findViewById(R.id.custsignin);
        edtname = findViewById(R.id.edtcustname);
        edtemail = findViewById(R.id.edtcustemil);
        edtpassword = findViewById(R.id.edtcustpassword);
        edtconfirmpass = findViewById(R.id.edtcustconfirmpassword);
        btnsignup = findViewById(R.id.btncustsignup);
        edtcontact = findViewById(R.id.edtcustcontact);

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
                String name = edtname.getText().toString().trim();
                String email = edtemail.getText().toString().trim();
                String password = edtpassword.getText().toString().trim();
                String confirmpass = edtconfirmpass.getText().toString().trim();
                String contact = edtcontact.getText().toString().trim();

                // Validate mobile pattern
                String mobileRegex = "^[6-9]\\d{9}$";
                Matcher mobileMatcher = Pattern.compile(mobileRegex).matcher(contact);

                // Validate password pattern
                String passwordRegex = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}$";
                Matcher passwordMatcher = Pattern.compile(passwordRegex).matcher(password);

                if (TextUtils.isEmpty(name)) {
                    edtname.setError("Name is required");
                    edtname.requestFocus();
                } else if (name.length() < 3 || name.length() > 50) {
                    edtname.setError("Name should be between 3 and 50 characters");
                    edtname.requestFocus();
                } else if (TextUtils.isEmpty(email)) {
                    edtemail.setError("Email is required");
                    edtemail.requestFocus();
                } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    edtemail.setError("Enter a valid email address");
                    edtemail.requestFocus();
                } else if (TextUtils.isEmpty(password)) {
                    edtpassword.setError("Password is required");
                    edtpassword.requestFocus();
                } else if (!passwordMatcher.matches()) {
                    edtpassword.setError("Password should contain at least 8 characters, including one letter, one number, and one special character (@$!%*#?&)");
                    edtpassword.requestFocus();
                } else if (!password.equals(confirmpass)) {
                    edtconfirmpass.setError("Passwords do not match");
                    edtconfirmpass.requestFocus();
                } else if (TextUtils.isEmpty(contact)) {
                    edtcontact.setError("Contact is required");
                    edtcontact.requestFocus();
                } else if (!mobileMatcher.matches()) {
                    edtcontact.setError("Enter a valid 10-digit mobile number");
                    edtcontact.requestFocus();
                } else {
                    registerUser(name, email, password, contact);
                }
            }
        });


        btnsignin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(CustomerSignupPage.this, SigninPage.class);
                startActivity(i);
            }
        });

    }

    private void registerUser(String name, String email, String password, String contact) {
        String hashedPassword = hashPassword(password);
        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.createUserWithEmailAndPassword(email, hashedPassword).addOnCompleteListener(CustomerSignupPage.this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    Toast.makeText(CustomerSignupPage.this, "User registered successfully", Toast.LENGTH_SHORT).show();
                    FirebaseUser firebaseUser = auth.getCurrentUser();
                    String uid = firebaseUser.getUid();
                    int userType = 0;

                    // Retrieve FCM token and insert user details
                    GetToken.retrieveFCMToken(new GetToken.TokenCallback() {
                        @Override
                        public void onTokenReceived(final String token) {

                            Date currentDate = new Date();
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                            String registrationDate = dateFormat.format(currentDate);

                            UserDetails writeUserDetails = new UserDetails(uid, name, email, contact, hashedPassword, userType);
                            writeUserDetails.setRegisterDate(registrationDate);
                            writeUserDetails.setToken(token); // Set token here
                            DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users");
                            databaseReference.child(uid).setValue(writeUserDetails).addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    if (task.isSuccessful()) {
                                        firebaseUser.sendEmailVerification();
                                        Toast.makeText(CustomerSignupPage.this, "User registered successfully. Please verify your email", Toast.LENGTH_SHORT).show();
                                        Intent i = new Intent(CustomerSignupPage.this, SigninPage.class);
                                        startActivity(i);
                                    } else {
                                        Toast.makeText(CustomerSignupPage.this, "User registration failed. Please try again", Toast.LENGTH_SHORT).show();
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
                        edtemail.setError("Your email is invalid or already in use. Please re-enter.");
                        edtemail.requestFocus();
                    } catch (FirebaseAuthUserCollisionException e) {
                        edtemail.setError("User is already registered with this email. Please use another email");
                        edtemail.requestFocus();
                    } catch (Exception e) {
                        Log.e("register", e.getMessage());
                        Toast.makeText(CustomerSignupPage.this, e.getMessage(), Toast.LENGTH_SHORT).show();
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


//
//    private void registeruser(String name, String email, String password,String contact) {
//        FirebaseAuth auth = FirebaseAuth.getInstance();
//        auth.createUserWithEmailAndPassword(email,password).addOnCompleteListener(CustomerSignupPage.this, new OnCompleteListener<AuthResult>() {
//            @Override
//            public void onComplete(@NonNull Task<AuthResult> task) {
//                if(task.isSuccessful()){
//                    Toast.makeText(CustomerSignupPage.this, "User register successfully", Toast.LENGTH_SHORT).show();
//                    FirebaseUser firebaseUser = auth.getCurrentUser();
//                    String uid = Objects.requireNonNull(task.getResult().getUser()).getUid();
//                    int usertype=0;
//                    // Enter user data  into the firebase real time databases
//                    UserDetails writeUserDetails = new UserDetails(uid,name,email,contact,password,usertype);
//                    GetToken.retrieveFCMToken(new GetToken.TokenCallback() {
//                        @Override
//                        public void onTokenReceived(String token) {
//                            writeUserDetails.setToken(token);
//                        }
//                    });
//                    DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Register User");
//                    databaseReference.child(firebaseUser.getUid()).setValue(writeUserDetails).addOnCompleteListener(new OnCompleteListener<Void>() {
//                        @Override
//                        public void onComplete(@NonNull Task<Void> task) {
//
//                            if(task.isSuccessful()){
//                                firebaseUser.sendEmailVerification();
//                                Toast.makeText(CustomerSignupPage.this, "User Register Successfully .Please verify   your email", Toast.LENGTH_SHORT).show();
//                                Intent i = new Intent(CustomerSignupPage.this,SigninPage.class);
//                                startActivity(i);
//                            }else {
//                                Toast.makeText(CustomerSignupPage.this, "User registered failed . please try again", Toast.LENGTH_SHORT).show();
//                            }
//
//                        }
//                    });
//
//                }else{
//                    try{
//                        throw task.getException();
//                    }catch (FirebaseAuthWeakPasswordException e){
//                        edtpassword.setError("your password too week");
//                        edtpassword.requestFocus();
//                    }catch (FirebaseAuthInvalidCredentialsException e){
//                        edtemail.setError("Your email is invalid or already  in use kindly re-enter. ");
//                        edtemail.requestFocus();
//                    }catch (FirebaseAuthUserCollisionException e){
//                        edtemail.setError("User is already registered with this email . use another email ");
//                        edtemail.requestFocus();
//                    }catch (Exception e){
//                        Log.e("register",e.getMessage());
//                        Toast.makeText(CustomerSignupPage.this, e.getMessage(), Toast.LENGTH_SHORT).show();
//                    }
//                }
//            }
//        });
//    }
}