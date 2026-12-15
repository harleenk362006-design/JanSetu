package com.jansetu.model;
public class Feedback {

    private String complaintId, citizenId, comment;
    private int rating;
    public Feedback(String complaintId, String citizenId, int rating, String comment) {
        this.complaintId = complaintId;
        this.citizenId = citizenId;
        this.rating = rating;
        this.comment = comment;
    }

    public int getRating() {
        return rating;
    }

    public String getComplaintId() {
        return complaintId;
    }

    public String toString() {
        return complaintId+" | Rating = "+rating+" | "+comment;
    }

    public String getCitizenId() {
        return citizenId;
    }

    public String getComment() {
        return comment;
    }
}
