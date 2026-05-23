package com.example.salon_app_6.Owner;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.example.salon_app_6.R;
import com.example.salon_app_6.SigninPage;
import com.google.firebase.auth.FirebaseAuth;

public class SettingsActivity extends Fragment {

    private FirebaseAuth auth;
    private TextView gotoprofile, gototime, gotologout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.settings_activity, container, false);

        auth = FirebaseAuth.getInstance();  // Initialize FirebaseAuth

        gotologout = view.findViewById(R.id.gotologout);
        gotoprofile = view.findViewById(R.id.gotoprofile);
        gototime = view.findViewById(R.id.gototime);


        gotoprofile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent Prof = new Intent(requireActivity(), ownerProfile.class);
                startActivity(Prof);
            }
        });

        gototime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent Time = new Intent(requireActivity(), TimeSchedule.class);
                startActivity(Time);
            }
        });

        // Set onClickListener for logout button
        gotologout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    showLogoutConfirmationDialog();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

//        if (((AppCompatActivity) requireActivity()).getSupportActionBar() != null) {
//            ((AppCompatActivity) requireActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);
//            ((AppCompatActivity) requireActivity()).getSupportActionBar().setDisplayShowHomeEnabled(true);
//
//            // Set the click listener for the back button in the toolbar
//            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    Intent set = new Intent(requireActivity(), ownerMainscreen.class);
//                    startActivity(set);
//                    requireActivity().finish();
//                }
//            });
//        }

        return view;
    }

    private void showLogoutConfirmationDialog() {
        if (getActivity() == null || getActivity().isFinishing()) {
            return; // Activity is not available or already finishing, no need to show dialog
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Logout");
        builder.setMessage("Are you sure you want to logout?");
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                auth.signOut();
                SharedPreferences pref = requireContext().getSharedPreferences("login", requireContext().MODE_PRIVATE);
                SharedPreferences.Editor editor = pref.edit();
                editor.clear();
                editor.apply();

                Intent i = new Intent(requireActivity(), SigninPage.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                requireActivity().finish();
            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

}
