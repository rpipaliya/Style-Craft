package com.example.salon_app_6.Models;

import java.io.Serializable;

public class DayOfTime implements Serializable
{
    String open,close;
    public DayOfTime(){}
    public DayOfTime(String open, String close) {
        this.open = open;
        this.close = close;
    }

    public String getOpen() {
        return open;
    }

    public void setOpen(String open) {
        this.open = open;
    }

    public String getClose() {
        return close;
    }

    public void setClose(String close) {
        this.close = close;
    }
}
