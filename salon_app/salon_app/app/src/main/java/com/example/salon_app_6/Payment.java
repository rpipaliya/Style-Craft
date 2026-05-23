package com.example.salon_app_6;

import java.io.Serializable;

public class Payment implements Serializable
{
    String paymentId,bookId, uid, saloonId, saloonAmount, adminAmount, paymentDate;
    public Payment(String paymentId, String bookId, String uid, String saloonId, String saloonAmount, String adminAmount, String paymentDate) {
        this.paymentId = paymentId;
        this.bookId = bookId;
        this.uid = uid;
        this.saloonId = saloonId;
        this.saloonAmount = saloonAmount;
        this.adminAmount = adminAmount;
        this.paymentDate = paymentDate;
    }
    public String getPaymentId() {
        return paymentId;
    }
    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }
    public String getBookId() {
        return bookId;
    }
    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getSaloonId() {
        return saloonId;
    }

    public void setSaloonId(String saloonId) {
        this.saloonId = saloonId;
    }
    public String getSaloonAmount() {
        return saloonAmount;
    }

    public void setSaloonAmount(String saloonAmount) {
        this.saloonAmount = saloonAmount;
    }

    public String getAdminAmount() {
        return adminAmount;
    }

    public void setAdminAmount(String adminAmount) {
        this.adminAmount = adminAmount;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }
}
