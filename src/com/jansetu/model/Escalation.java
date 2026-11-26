package com.jansetu.model;

import java.time.LocalDateTime;

public class Escalation {

    private String complaintId, reason;
    private LocalDateTime time;
    public Escalation(String complaintId, String reason) {
        this.complaintId = complaintId;
        this.reason = reason;
        time = LocalDateTime.now();
    }

    public String getComplaintId() {
        return complaintId;
    }

    public String toString() {
        return time+" | "+complaintId+" | "+reason;
    }
}
