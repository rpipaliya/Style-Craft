package com.example.salon_app_6.Customer;

import java.io.Serializable;

public class Booking implements Serializable {
    String uid, bid, startTime, endTime, bookDate, nameAll, priceAll, saloonId, read, paymentId, paymentAmount;
    String key;
    String reason;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Booking() {
    }
    public Booking(String uid, String bid, String startTime, String endTime, String bookDate, String nameAll, String priceAll, String saloonId, String read, String paymentId, String paymentAmount) {
        this.uid = uid;
        this.bid = bid;
        this.startTime = startTime;
        this.endTime = endTime;
        this.bookDate = bookDate;
        this.nameAll = nameAll;
        this.priceAll = priceAll;
        this.saloonId = saloonId;
        this.read = read;
        this.paymentId = paymentId;
        this.paymentAmount = paymentAmount;
    }

    public String getRead() {
        return read;
    }

    public void setRead(String read) {
        this.read = read;
    }
    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getBid() {
        return bid;
    }

    public void setBid(String bid) {
        this.bid = bid;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getBookDate() {
        return bookDate;
    }

    public void setBookDate(String bookDate) {
        this.bookDate = bookDate;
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

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getPaymentAmount() {
        return paymentAmount;
    }

    public void setPaymentAmount(String paymentAmount) {
        this.paymentAmount = paymentAmount;
    }
}
