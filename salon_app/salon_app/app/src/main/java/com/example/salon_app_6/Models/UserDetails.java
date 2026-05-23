package com.example.salon_app_6.Models;

import java.io.Serializable;
import java.util.ArrayList;

public class UserDetails implements Serializable {

    public String uid, name, contact, email, password;
    public String oid;

    public String getShopabout() {
        return shopabout;
    }
    public void setShopabout(String shopabout) {
        this.shopabout = shopabout;
    }

    float averageRating;
    public String shopname;
    public String username;
    public String useremail;
    public String shopaddress;
    public String usercontact;
    public String userpassword;
    public String shopabout;
    public String profileImageUrl;
    public String shopImageUrl;
    public String key, beutician;
    public int usertype;
    public ArrayList<String> imageUrls;
    public String oneImg;
    public String token;
    public String registerDate;
    private String latitude; // Add latitude field
    private String longitude;
    double distance;
    float rating;
    public void setBeutician(String beutician) {
        this.beutician = beutician;
    }

    public void setOneImg(String oneImg) {
        this.oneImg = oneImg;
    }




    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getBeutician() {
        return beutician;
    }

    public UserDetails(String shopname, String shopaddress, String usercontact, String shopabout, String beutician) {
        this.shopname = shopname;
        this.shopaddress = shopaddress;
        this.usercontact = usercontact;
        this.shopabout = shopabout;
        this.beutician = beutician;
    }

    public String getShopImageUrl() {
        return shopImageUrl;
    }

    public void setShopImageUrl(String shopImageUrl) {
        this.shopImageUrl = shopImageUrl;
    }

    public ArrayList<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(ArrayList<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public void setOneImage(String oneImage) {
        this.oneImg = oneImage;
    }

    public String getOneImg() {
        return oneImg;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public UserDetails() {

    }

    public UserDetails(String uid, String name, String email, String contact, String password, int usertype) {
        this.name = name;
        this.contact = contact;
        this.email = email;
        this.password = password;
        this.usertype = usertype;
    }

    public UserDetails(String oid, String username, String useremail, String userpassword, int usertype) {
        this.oid = oid;
        this.username = username;
        this.useremail = useremail;
        this.userpassword = userpassword;
        this.usertype = usertype;
    }

    public String getUid() {
        return uid;
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getOid() {
        return oid;
    }

    public String getShopname() {
        return shopname;
    }

    public String getUsername() {
        return username;
    }

    public String getUseremail() {
        return useremail;
    }

    public String getShopaddress() {
        return shopaddress;
    }

    public String getUsercontact() {
        return usercontact;
    }

    public String getUserpassword() {
        return userpassword;
    }

    public int getUsertype() {
        return usertype;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setOid(String oid) {
        this.oid = oid;
    }

    public void setShopname(String shopname) {
        this.shopname = shopname;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setUseremail(String useremail) {
        this.useremail = useremail;
    }

    public String getRegisterDate() {
        return registerDate;
    }

    public void setRegisterDate(String registerDate) {
        this.registerDate = registerDate;
    }

    public void setShopaddress(String shopaddress) {
        this.shopaddress = shopaddress;
    }

    public void setUsercontact(String usercontact) {
        this.usercontact = usercontact;
    }

    public void setUserpassword(String userpassword) {
        this.userpassword = userpassword;
    }

    public void setUsertype(int usertype) {
        this.usertype = usertype;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    // Setter for longitude
    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getLatitude() {
        return latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public float getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(float averageRating) {
        this.averageRating = averageRating;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }
    public double getDistance() {
        return distance;
    }

}
