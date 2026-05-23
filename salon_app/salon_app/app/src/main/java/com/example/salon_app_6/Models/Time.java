package com.example.salon_app_6.Models;

public class Time {
    private int hours;
    private int minutes;
    private String amPm;

    public Time(int hours, int minutes, String amPm) {
        this.hours = hours;
        this.minutes = minutes;
        this.amPm = amPm;
    }

    public int getHours() {
        return hours;
    }

    public int getMinutes() {
        return minutes;
    }

    public String getAmPm() {
        return amPm;
    }
}

