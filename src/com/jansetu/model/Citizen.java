package com.jansetu.model;
public class Citizen extends User {

    public Citizen(String id, String name, String email, String phone, String password) {
        super(id, name, email, phone, password);
    }

    public String getRole() {
        return "CITIZEN";
    }
}
