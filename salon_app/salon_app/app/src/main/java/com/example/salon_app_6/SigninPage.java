package com.example.salon_app_6;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.salon_app_6.Models.UserDetails;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

public class SigninPage extends AppCompatActivity {

    private static final int RC_SIGN_IN = 123;
    private static final String PREF_LOGIN = "login";
    private static final String PREF_UID = "uid";
    private static final String PREF_LOGIN_SET = "loginset";

    private TextInputEditText edtemail, edtpassword;
    private Button btnlogin;
    private FirebaseAuth auth;

    private TextView forgot;
    private FirebaseDatabase firebaseDatabase;
    private LinearLayout tosignup;
    private ImageView btngoogle;
    private GoogleSignInClient mgoogleSignInClient;
    private ProgressBar progressBar;

    private int usertype;
    private GoogleSignInAccount account;

    private SharedPreferences preferences;
    private FirebaseUser user;
    private String utype, utypec;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signin_page);

        firebaseDatabase = FirebaseDatabase.getInstance();
        FirebaseApp.initializeApp(this);
        auth = FirebaseAuth.getInstance();

        SharedPreferences pref = getSharedPreferences(PREF_LOGIN, MODE_PRIVATE);
        boolean loginset = pref.getBoolean(PREF_LOGIN_SET, false);
        utype = pref.getString("cust", "null");
        utypec = pref.getString("owner", "null");

        if (loginset) {
            if (Objects.equals(utype, "cust")) {
                Intent i = new Intent(SigninPage.this, com.example.salon_app_6.Customer.customerMainscreen.class);
                startActivity(i);
                finish();
            }
            if (Objects.equals(utypec, "owner")) {
                Intent i = new Intent(SigninPage.this, com.example.salon_app_6.Owner.ownerMainscreen.class);
                startActivity(i);
                finish();
            }
        }

        edtemail = findViewById(R.id.edtloginemail);
        edtpassword = findViewById(R.id.edtloginpassword);
        btnlogin = findViewById(R.id.btnloginpage);
        tosignup = findViewById(R.id.roalSignup);
        btngoogle = findViewById(R.id.btngoogle);
        progressBar = findViewById(R.id.progressBar);

        forgot = findViewById(R.id.btnforgot);

        forgot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent forg = new Intent(SigninPage.this,forgotPassword.class);
                startActivity(forg);
            }
        });

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken("867737509692-g0fqp40inou8ebsq0obn0ifkbbdqq2tb.apps.googleusercontent.com")
                .requestEmail()
                .build();
        mgoogleSignInClient = GoogleSignIn.getClient(this, gso);

        btngoogle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                googlesignin();
            }
        });

        btnlogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = edtemail.getText().toString().trim();
                String password = edtpassword.getText().toString().trim();

                if (TextUtils.isEmpty(email)) {
                    showError("Please Enter your email");
                } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    showError("Please enter a valid email address");
                } else if (TextUtils.isEmpty(password)) {
                    showError("Please Enter your password");
                } else {
                    showProgressBar(true);
                    loginUser(email, password);
                }
            }
        });

        tosignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent to = new Intent(SigninPage.this, UserSelection.class);
                startActivity(to);
            }
        });
    }

    private void googlesignin() {
        Intent intent = mgoogleSignInClient.getSignInIntent();
        startActivityForResult(intent, RC_SIGN_IN);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN && resultCode == RESULT_OK) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                account = task.getResult(ApiException.class);

                // Show user type selection dialog after Google Sign-In
                showUserTypeSelectionDialog();

            } catch (ApiException e) {
                Toast.makeText(SigninPage.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showUserTypeSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(SigninPage.this);
        builder.setTitle("Choose your role");

        View dialogView = getLayoutInflater().inflate(R.layout.useroption, null);
        builder.setView(dialogView);

        RadioGroup radioGroup = dialogView.findViewById(R.id.radioGroupUserType);
        RadioButton radioCustomer = dialogView.findViewById(R.id.radioCustomer);
        RadioButton radioOwner = dialogView.findViewById(R.id.radioOwner);

        builder.setPositiveButton("Continue", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                int selectedId = radioGroup.getCheckedRadioButtonId();
                if (selectedId == radioCustomer.getId()) {
                    // User selected Customer
                    saveUserTypeAndProceed(0);
                } else if (selectedId == radioOwner.getId()) {
                    // User selected Owner
                    saveUserTypeAndProceed(1);
                } else {
                    // No option selected, handle accordingly
                }
            }
        });

        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    private void saveUserTypeAndProceed(int userType) {
        showProgressBar(true);
        usertype = userType;
        firebaseAuth(account.getIdToken());
    }

    private void loginUser(String email, String password) {
        // Hash the password using SHA-256
        String hashedPassword = hashPassword(password);

        if (hashedPassword == null) {
            // Handle hashing failure
            showError("Failed to hash password");
            return;
        }

        // Sign in with email and hashed password
        auth.signInWithEmailAndPassword(email, hashedPassword)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser firebaseUser = auth.getCurrentUser();
                            String uid = task.getResult().getUser().getUid();
                            FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
                            firebaseDatabase.getReference().child("users").child(uid).child("usertype").addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot snapshot) {
                                    Integer usertype = snapshot.getValue(Integer.class);
                                    if (usertype == 0) {
                                        if (firebaseUser.isEmailVerified()) {
                                            // Customer logged in
                                            Toast.makeText(SigninPage.this, "You are logged in now", Toast.LENGTH_SHORT).show();
                                            showProgressBar(false);

                                            // Save login state
                                            saveLoginState(uid, "cust");

                                            // Redirect to customer main screen
                                            Intent i = new Intent(SigninPage.this, com.example.salon_app_6.Customer.customerMainscreen.class);
                                            startActivity(i);
                                        } else {
                                            // Email not verified for customer
                                            firebaseUser.sendEmailVerification();
                                            auth.signOut();
                                            showAlertDialog();
                                        }
                                    } else {
                                        if (firebaseUser.isEmailVerified()) {
                                            // Owner logged in
                                            showProgressBar(false);
                                            Toast.makeText(SigninPage.this, "Owner logged in now", Toast.LENGTH_SHORT).show();

                                            // Save login state
                                            saveLoginState(uid, "owner");

                                            // Redirect to owner main screen
                                            Intent i = new Intent(SigninPage.this, com.example.salon_app_6.Owner.ownerMainscreen.class);
                                            startActivity(i);
                                        } else {
                                            // Email not verified for owner
                                            firebaseUser.sendEmailVerification();
                                            auth.signOut();
                                            showAlertDialog();
                                        }
                                    }
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {
                                    showError("Database Error: " + error.getMessage());
                                    showProgressBar(false);
                                }
                            });
                        } else {
                            // Handle authentication failure
                            handleAuthException(task.getException());
                        }
                    }
                });
    }

    private void saveLoginState(String uid, String userType) {
        SharedPreferences pref = getSharedPreferences(PREF_LOGIN, MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putString(PREF_UID, uid);
        if ("cust".equals(userType)) {
            editor.putString("cust", "cust");
        } else if ("owner".equals(userType)) {
            editor.putString("owner", "owner");
        }
        editor.putBoolean(PREF_LOGIN_SET, true);
        editor.apply();
    }

    private String hashPassword(String password) {
        try {
            // Get instance of MessageDigest for SHA-256
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            // Apply SHA-256 hashing
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            // Convert byte array to hexadecimal string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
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


    private void handleAuthException(Exception exception) {
        if (exception instanceof FirebaseAuthInvalidUserException) {
            edtemail.setError("User does not exist or is no longer valid. Please register again");
            edtemail.requestFocus();
        } else if (exception instanceof FirebaseAuthInvalidCredentialsException) {
            edtemail.setError("Invalid credentials. Kindly check and re-enter.");
            edtemail.requestFocus();
        } else {
            Toast.makeText(SigninPage.this, exception.getMessage(), Toast.LENGTH_SHORT).show();
        }
        showProgressBar(false);
    }

    private void firebaseAuth(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        auth.signInWithCredential(credential).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    FirebaseUser user = auth.getCurrentUser();
                    String uid = user.getUid();

                    DatabaseReference userRef = firebaseDatabase.getReference().child("Register User").child(uid);

                    userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (!snapshot.exists()) {
                                // User is not registered, save the details
                                UserDetails writeUserDetails = new UserDetails();
                                writeUserDetails.setUid(user.getUid());
                                writeUserDetails.setEmail(user.getEmail());
                                writeUserDetails.setUsertype(usertype);
                                writeUserDetails.setName(user.getDisplayName());


                                userRef.setValue(writeUserDetails);

                                showProgressBar(false);
                                Intent intent = new Intent(SigninPage.this, com.example.salon_app_6.Customer.customerMainscreen.class);
                                startActivity(intent);
                            } else {
                                // User is already registered, proceed accordingly
                                showProgressBar(false);
                                Intent intent = new Intent(SigninPage.this, com.example.salon_app_6.Customer.customerMainscreen.class);
                                startActivity(intent);
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(SigninPage.this, "Database Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    Toast.makeText(SigninPage.this, "Something went wrong", Toast.LENGTH_SHORT).show();
                    showProgressBar(false);
                }
            }
        });
    }

    private void showAlertDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(SigninPage.this);
        builder.setTitle("Email Not Verified");
        builder.setMessage("Please verify your email now. You can log in without email verification.");
        builder.setPositiveButton("Continue", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_APP_EMAIL);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        });
        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    private void showProgressBar(boolean show) {
        if (show) {
            progressBar.setVisibility(View.VISIBLE);
        } else {
            progressBar.setVisibility(View.GONE);
        }
    }

    private void showError(String error) {
        Toast.makeText(SigninPage.this, error, Toast.LENGTH_SHORT).show();
    }
}
