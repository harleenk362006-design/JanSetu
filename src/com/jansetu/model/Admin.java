package com.jansetu.model;
public class Admin extends User {

    public Admin(String id, String name, String email, String phone, String password) {
        super(id, name, email, phone, password);
    }

    public String getRole() {
        return "ADMIN";
    }
}
