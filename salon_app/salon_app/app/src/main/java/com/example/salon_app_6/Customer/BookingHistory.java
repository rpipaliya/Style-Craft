package com.example.salon_app_6.Customer;

import java.io.Serializable;

public class BookingHistory implements Serializable
{
    String bid,bookDate,startTime,nameAll,priceAll,saloonId;

    public BookingHistory(String bid, String bookDate, String startTime, String nameAll, String priceAll, String saloonId) {
        this.bid = bid;
        this.bookDate = bookDate;
        this.startTime = startTime;
        this.nameAll = nameAll;
        this.priceAll = priceAll;
        this.saloonId = saloonId;
    }

    public String getBid() {
        return bid;
    }

    public void setBid(String bid) {
        this.bid = bid;
    }

    public String getBookDate() {
        return bookDate;
    }

    public void setBookDate(String bookDate) {
        this.bookDate = bookDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getNameAll() {
        return nameAll;
    }

    public void setNameAll(String nameAll) {
        this.nameAll = nameAll;
    }

    public String getPriceAll() {
        return priceAll;
    }

    public void setPriceAll(String priceAll) {
        this.priceAll = priceAll;
    }

    public String getSaloonId() {
        return saloonId;
    }

    public void setSaloonId(String saloonId) {
        this.saloonId = saloonId;
    }
}
