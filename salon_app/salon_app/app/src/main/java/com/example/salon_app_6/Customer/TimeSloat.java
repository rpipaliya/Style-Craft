package com.example.salon_app_6.Customer;

import java.io.Serializable;

public class TimeSloat implements Serializable
{
    String time;
    public TimeSloat(String time) {
        this.time = time;
    }
    public String getTime() {
        return time;
    }
    public void setTime(String time) {
        this.time = time;
    }
}