package com.example.salon_app_6;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.viewpager.widget.ViewPager;

import java.util.Objects;

public class mainIntroScreen extends AppCompatActivity {

    private static final String PREFS_NAME = "IntroPrefs";
    private static final String PREF_KEY_FIRST_LAUNCH = "first_launch";

    private ViewPager viewPager;
    private ImageButton btnPrevious, btnNext;
    private LinearLayout dotsLayout;
    private TextView skipTextView;
    private IntroPagerAdapter introPagerAdapter;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences pref = getSharedPreferences("intro", MODE_PRIVATE);
        boolean intro = pref.getBoolean("intro_skipped", false);
        if (intro) {
            Intent i = new Intent(mainIntroScreen.this, SigninPage.class);
            startActivity(i);
            finish();
        }

        setContentView(R.layout.activity_main_intro_screen);
        viewPager = findViewById(R.id.viewPager);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);
        skipTextView = findViewById(R.id.skip);
        dotsLayout = findViewById(R.id.dotsLayout);
        introPagerAdapter = new IntroPagerAdapter(getSupportFragmentManager());
        viewPager.setAdapter(introPagerAdapter);

        // Add dots for each page
        addDots();

        // Set up listeners for buttons
        btnPrevious.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                viewPager.setCurrentItem(viewPager.getCurrentItem() - 1, true);
            }
        });

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int currentPosition = viewPager.getCurrentItem();
                if (currentPosition == introPagerAdapter.getCount() - 1) {
                    saveIntroPreference();
                    startActivity(new Intent(mainIntroScreen.this, SigninPage.class));
                    finish();
                } else {
                    viewPager.setCurrentItem(currentPosition + 1, true);
                }
            }
        });

        skipTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveIntroPreference();
                startActivity(new Intent(mainIntroScreen.this, SigninPage.class));
                finish();
            }
        });

        // Set up ViewPager listener to handle button visibility and dot updates
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                // Not needed for this example
            }

            @Override
            public void onPageSelected(int position) {
                // Show/hide buttons based on the current page
                if (position == 0) {
                    btnPrevious.setVisibility(View.GONE);
                } else {
                    btnPrevious.setVisibility(View.VISIBLE);
                }

                if (position == introPagerAdapter.getCount() - 1) {
                    btnNext.setImageResource(R.drawable.baseline_check_24);
                } else {
                    btnNext.setImageResource(R.drawable.baseline_chevron_right_24);
                }

                // Update dots based on the current page
                updateDots(position);
            }

            @Override
            public void onPageScrollStateChanged(int state) {
                // Not needed for this example
            }
        });

        for (int i = 0; i < dotsLayout.getChildCount(); i++) {
            final int dotPosition = i;
            dotsLayout.getChildAt(i).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    viewPager.setCurrentItem(dotPosition);
                }
            });
        }
    }

    // Method to add dots for each page
    private void addDots() {
        for (int i = 0; i < introPagerAdapter.getCount(); i++) {
            ImageView dot = new ImageView(this);
            dot.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.dot_inactive)); // Use your dot drawable
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 0, 8, 0); // Adjust margin as needed
            dot.setLayoutParams(params);
            dotsLayout.addView(dot);
        }
    }

    // Method to update dots based on the current page
    private void updateDots(int currentPage) {
        for (int i = 0; i < dotsLayout.getChildCount(); i++) {
            ImageView dot = (ImageView) dotsLayout.getChildAt(i);
            if (i == currentPage) {
                dot.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.dot_active)); // Use your active dot drawable
            } else {
                dot.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.dot_inactive)); // Use your inactive dot drawable
            }
        }
    }

    // Method to save the user's preference in SharedPreferences
    private void saveIntroPreference() {
        SharedPreferences pref = getSharedPreferences("intro", MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putBoolean("intro_skipped", true);
        editor.apply();
    }

}
