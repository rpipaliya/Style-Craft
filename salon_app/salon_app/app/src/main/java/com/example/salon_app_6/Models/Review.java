package com.example.salon_app_6.Models;

import java.io.Serializable;

public class Review implements Serializable {
    private String userId;
    private String review;

    public Review(String userId, String review) {
        this.userId = userId;
        this.review = review;
    }

    public String getUserId() {
        return userId;
    }

    public String getReview() {
        return review;
    }
}
