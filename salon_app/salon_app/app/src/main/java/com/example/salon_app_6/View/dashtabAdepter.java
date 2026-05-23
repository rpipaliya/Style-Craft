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
import com.example.salon_app_6.Owner.DailyReport;
import com.example.salon_app_6.Owner.MonthlyReport;

import com.example.salon_app_6.Owner.WeeklyReport;

import com.example.salon_app_6.R;

public class dashtabAdepter extends FragmentStateAdapter {
    public dashtabAdepter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return DailyReport.newInstance();
            case 1:
                return WeeklyReport.newInstance();
            case 2:
                return MonthlyReport.newInstance();
            default:
                return DailyReport.newInstance();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }

    public View createTabView(ViewGroup container, int position) {
        LayoutInflater inflater = LayoutInflater.from(container.getContext());
        View view = inflater.inflate(R.layout.custom_dash_tab, container, false);

        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView tabText = view.findViewById(R.id.txttab);
        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) ImageView tabIcon = view.findViewById(R.id.icon);

        switch (position) {
            case 0:
                tabText.setText("Daily");
                break;
            case 1:
                tabText.setText("Summarize");
                break;
            case 2:
                tabText.setText("Strategic");
                break;
            default:
                break;
        }

        return view;
    }
}
