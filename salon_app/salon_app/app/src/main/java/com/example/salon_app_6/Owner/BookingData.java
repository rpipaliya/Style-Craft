package com.example.salon_app_6.Owner;

import java.io.Serializable;

public class BookingData implements Serializable
{
    private int day;
    private int count;

    public BookingData(int day, int count) {
        this.day = day;
        this.count = count;
    }

    public int getDay() {
        return day;
    }

    public int getCount() {
        return count;
    }
}
