package com.jansetu.model;

import com.jansetu.enums.DepartmentType;
import java.util.ArrayList;

public class Department {

    private String id, name;
    private DepartmentType type;
    private ArrayList<String> officerIds = new ArrayList<String>();
    public Department(String id, String name, DepartmentType type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public DepartmentType getType() {
        return type;
    }

    public ArrayList<String> getOfficerIds() {
        return officerIds;
    }

    public void addOfficer(String id) {
        if (!officerIds.contains(id)) {
            officerIds.add(id);
        }
    }

    public String toString() {
        return id+" | "+name+" | "+type+" | Officers = "+officerIds.size();
    }
}
