package com.jansetu.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import com.jansetu.enums.*;

public class Complaint implements Comparable<Complaint> {

    private String id, citizenId, title, description, departmentId, officerId;
    private ComplaintCategory category;
    private ComplaintStatus status;
    private Priority priority;
    private Address address;
    private LocalDateTime createdAt, deadline;
    private ArrayList<ComplaintHistory> history = new ArrayList<ComplaintHistory>();
    public Complaint(String id, String citizenId, String title, String description, ComplaintCategory category, Address address) {
        this.id = id;
        this.citizenId = citizenId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.address = address;
        this.status = ComplaintStatus.REGISTERED;
        this.priority = Priority.MEDIUM;
        this.createdAt = LocalDateTime.now();
        this.deadline = createdAt.plusHours(24);
        history.add(new ComplaintHistory("REGISTERED", "Complaint created"));
    }

    public String getId() {
        return id;
    }

    public String getCitizenId() {
        return citizenId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ComplaintCategory getCategory() {
        return category;
    }

    public synchronized ComplaintStatus getStatus() {
        return status;
    }

    public Priority getPriority() {
        return priority;
    }

    public Address getAddress() {
        return address;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public String getOfficerId() {
        return officerId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    // Returns a copy, because the monitor thread may add history at the same time.
    public synchronized ArrayList<ComplaintHistory> getHistory() {
        return new ArrayList<ComplaintHistory>(history);
    }

    public synchronized void setStatus(ComplaintStatus s, String note) {
        status = s;
        history.add(new ComplaintHistory(s.name(), note));
    }

    public void setPriority(Priority p) {
        priority = p;
    }

    public void setDepartmentId(String d) {
        departmentId = d;
    }

    public void setOfficerId(String o) {
        officerId = o;
    }

    public void setDeadline(LocalDateTime d) {
        deadline = d;
    }

    public int compareTo(Complaint other) {
        int p = other.priority.getLevel()-priority.getLevel();
        if (p != 0) {
            return p;
        }
        return createdAt.compareTo(other.createdAt);
    }

    public String toString() {
        return id+" | "+category+" | "+priority+" | "+status+" | "+title+" | Dept = "+departmentId+" | Officer = "+officerId;
    }

    public synchronized boolean wasEscalated() {
        for (ComplaintHistory h : history) {
            if (h.getStatus().equals("ESCALATED")) {
                return true;
            }
        }
        return false;
    }

    // Used when a saved complaint is loaded from the database or a CSV file.
    public synchronized void restore(ComplaintStatus savedStatus, LocalDateTime created,
            LocalDateTime due, java.util.List<ComplaintHistory> savedHistory) {
        status = savedStatus;
        createdAt = created;
        deadline = due;
        history = new ArrayList<ComplaintHistory>(savedHistory);
    }
}
