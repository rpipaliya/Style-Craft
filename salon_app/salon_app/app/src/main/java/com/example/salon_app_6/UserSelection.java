package com.example.salon_app_6;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class UserSelection extends AppCompatActivity {

    Button btnowner,btncust;
    LinearLayout tosignin;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_selection);

        btnowner = findViewById(R.id.roalOwner);
        btncust = findViewById(R.id.roalCust);
        tosignin = findViewById(R.id.roalSignin);

        tosignin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent to = new Intent(UserSelection.this,SigninPage.class);
                startActivity(to);
            }
        });

        btnowner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(UserSelection.this, OwnerSignupPage.class);
                startActivity(i);
            }
        });

        btncust.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i =new Intent(UserSelection.this, CustomerSignupPage.class);
                startActivity(i);
            }
        });

    }
}