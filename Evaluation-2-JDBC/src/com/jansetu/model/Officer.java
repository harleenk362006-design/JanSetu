package com.jansetu.model;
public class Officer extends User {

    private String departmentId;
    public Officer(String id, String name, String email, String phone, String password, String departmentId) {
        super(id, name, email, phone, password);
        this.departmentId = departmentId;
    }

    public String getRole() {
        return "OFFICER";
    }

    public String getDepartmentId() {
        return departmentId;
    }
}
