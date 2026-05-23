package com.example.salon_app_6.Owner;

import java.io.Serializable;

public class AllBooking implements Serializable
{
    String bid,bookDate,startTime,nameAll,priceAll,custName,custContact,serviceNameAll,servicePriceAll;
    String key;
    AllBooking(){}

    public AllBooking(String bid, String bookDate, String startTime, String nameAll, String priceAll, String custName) {
        this.bid = bid;
        this.bookDate = bookDate;
        this.startTime = startTime;
        this.nameAll = nameAll;
        this.priceAll = priceAll;
        this.custName = custName;
    }
    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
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

    public String getCustName() {
        return custName;
    }

    public void setCustName(String custName) {
        this.custName = custName;
    }

    public String getCustContact() {
        return custContact;
    }

    public void setCustContact(String custContact) {
        this.custContact = custContact;
    }

    public String getServiceNameAll() {
        return serviceNameAll;
    }

    public void setServiceNameAll(String serviceNameAll) {
        this.serviceNameAll = serviceNameAll;
    }

    public String getServicePriceAll() {
        return servicePriceAll;
    }

    public void setServicePriceAll(String servicePriceAll) {
        this.servicePriceAll = servicePriceAll;
    }
}
