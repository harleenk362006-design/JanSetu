package com.jansetu.model;
public class Address {

    private String house, area, city, state, pincode;
    public Address(String house, String area, String city, String state, String pincode) {
        this.house = house;
        this.area = area;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
    }

    public String getArea() {
        return area;
    }

    public String getCity() {
        return city;
    }

    public String toString() {
        return house+", "+area+", "+city+", "+state+" - "+pincode;
    }

    public String getHouse() {
        return house;
    }

    public String getState() {
        return state;
    }

    public String getPincode() {
        return pincode;
    }
}
