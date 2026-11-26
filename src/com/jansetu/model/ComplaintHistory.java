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
}
