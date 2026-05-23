package com.example.salon_app_6.View;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.salon_app_6.Owner.BusinessDetails;
import com.example.salon_app_6.Owner.PersonalDetails;
import com.example.salon_app_6.Owner.ownerPassword;
import com.example.salon_app_6.R;

public class tabAdepter extends FragmentStateAdapter {

    public tabAdepter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return PersonalDetails.newInstance();
            case 1:
                return ownerPassword.newInstance();
            case 2:
                return BusinessDetails.newInstance();
            default:
                // Return a default fragment or handle the case as needed
                return PersonalDetails.newInstance();
        }
    }

    @Override
    public int getItemCount() {
        // Return the number of tabs
        return 3;
    }

    public View createTabView(ViewGroup container, int position) {
        LayoutInflater inflater = LayoutInflater.from(container.getContext());
        View view = inflater.inflate(R.layout.custom_tab_layout, container, false);

        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView tabText = view.findViewById(R.id.txttab);
        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) ImageView tabIcon = view.findViewById(R.id.icon);

        switch (position) {
            case 0:
                tabText.setText("Personal");
                tabIcon.setImageResource(R.drawable.profile_icon);
                break;
            case 1:
                tabText.setText("Password");
                tabIcon.setImageResource(R.drawable.baseline_password_24);
                break;
            case 2:
                tabText.setText("Business");
                tabIcon.setImageResource(R.drawable.business_icon);
                break;
            default:
                // Handle other cases if needed
                break;
        }

        return view;
    }
}