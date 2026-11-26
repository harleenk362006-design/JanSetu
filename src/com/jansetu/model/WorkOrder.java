package com.jansetu.model;

import java.time.LocalDateTime;

public class WorkOrder {

    private String id, complaintId, officerId, task;
    private LocalDateTime createdAt;
    public WorkOrder(String id, String complaintId, String officerId, String task) {
        this.id = id;
        this.complaintId = complaintId;
        this.officerId = officerId;
        this.task = task;
        createdAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getComplaintId() {
        return complaintId;
    }

    public String toString() {
        return id+" | Complaint = "+complaintId+" | Officer = "+officerId+" | "+task+" | "+createdAt;
    }
}
