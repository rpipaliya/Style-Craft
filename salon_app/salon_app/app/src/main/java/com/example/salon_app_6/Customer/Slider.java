package com.example.salon_app_6.Customer;

import java.io.Serializable;

public class Slider implements Serializable
{
    String image,name;


    public Slider(String image, String name) {
        this.image = image;
        this.name = name;
    }
}
