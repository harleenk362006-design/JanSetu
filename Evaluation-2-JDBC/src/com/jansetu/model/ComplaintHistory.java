package com.jansetu.model;

import java.time.LocalDateTime;

public class ComplaintHistory {

    private LocalDateTime time;
    private String status, note;
    public ComplaintHistory(String status, String note) {
        this.time = LocalDateTime.now();
        this.status = status;
        this.note = note;
    }

    public String toString() {
        return time+" | "+status+" | "+note;
    }

    // Used when history is loaded from the database.
    public ComplaintHistory(LocalDateTime time, String status, String note) {
        this.time = time;
        this.status = status;
        this.note = note;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public String getStatus() {
        return status;
    }

    public String getNote() {
        return note;
    }
}
