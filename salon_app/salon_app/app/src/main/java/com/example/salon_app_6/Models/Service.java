package com.example.salon_app_6.Models;
import java.io.Serializable;

public class Service implements Serializable {
    String Uid,Category,Name,Price,Time,Description,Image,ServiceKey;

    public Service()
    {


    }
    public Service(String uid, String category, String name, String price, String time, String description, String image) {
        Uid = uid;
        Category = category;
        Name = name;
        Price = price;
        Time = time;
        Description = description;
        Image = image;
    }

    public String getUid() {
        return Uid;
    }
    public void setUid(String uid) {
        Uid = uid;
    }

    public String getCategory() {
        return Category;
    }

    public void setCategory(String category) {
        Category = category;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }
    public String getPrice() {
        return Price;
    }
    public void setPrice(String price) {
        Price = price;
    }

    public String getTime() {
        return Time;
    }

    public void setTime(String time) {
        Time = time;
    }
    public String getDescription() {
        return Description;
    }
    public void setDescription(String description) {
        Description = description;
    }

    public String getImage() {
        return Image;
    }

    public void setImage(String image) {
        Image = image;
    }
    public String getServiceKey() {
        return ServiceKey;
    }
    public void setServiceKey(String serviceKey) {
        ServiceKey = serviceKey;
    }
}