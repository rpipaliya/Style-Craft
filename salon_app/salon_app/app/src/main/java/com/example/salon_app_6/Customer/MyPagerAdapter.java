package com.example.salon_app_6.Customer;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

public class MyPagerAdapter extends FragmentPagerAdapter {

    public MyPagerAdapter(FragmentManager fm) {
        super(fm);
    }

    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                return new RemainingBookingFragment();
            case 1:
                return new CompletedBookingFragment();
            case 2:
                return new DeletedBookingFragment();
            default:
                return null;
        }
    }

    @Override
    public int getCount() {
        return 3;
    }

    @Override
    public CharSequence getPageTitle(int position) {
        switch (position) {
            case 0:
                return "Remaining";
            case 1:
                return "Completed";
            case 2:
                return "Cancelled";
            default:
                return null;
        }
    }
}
