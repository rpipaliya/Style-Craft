package com.example.salon_app_6.Customer;


import android.content.Context;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

public class adepterDetails extends FragmentPagerAdapter {

    private Context myContext;
    int totalTabs;

    public adepterDetails(Context context, FragmentManager fm, int totalTabs) {
        super(fm);
        myContext = context;
        this.totalTabs = totalTabs;
    }

    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                aboutFragment aboutFragment = new aboutFragment();
                return aboutFragment;
            case 1:
                reviewsFragment reviewsFragment = new reviewsFragment();
                return reviewsFragment;
            case 2:
                photosFragment photosFragment = new photosFragment();
                return photosFragment;
            default:
                return null;
        }
    }
    // this counts total number of tabs
    @Override
    public int getCount() {
        return totalTabs;
}
}