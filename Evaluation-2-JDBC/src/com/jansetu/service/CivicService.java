package com.jansetu.service;

import com.jansetu.model.*;
import com.jansetu.repository.InMemoryFeedbackRepository;
import com.jansetu.util.*;
import com.jansetu.exception.InvalidInputException;
import java.util.*;

public class CivicService {

    private InMemoryFeedbackRepository feedbackRepo;
    private ArrayList<WorkOrder> orders = new ArrayList<WorkOrder>();

    public CivicService(InMemoryFeedbackRepository repo) {
        feedbackRepo = repo;
    }

    public Feedback addFeedback(String complaint, String citizen, int rating, String comment) throws Exception {
        InputValidator.rating(rating);
        InputValidator.maxLength(comment, 500, "Comment");
        if (feedbackRepo.findById(complaint) != null) {
            throw new InvalidInputException("Feedback already given");
        }
        Feedback feedback = new Feedback(complaint, citizen, rating, comment);
        feedbackRepo.save(feedback);
        return feedback;
    }

    public void feedbackReport() {
        List<Feedback> all = feedbackRepo.findAll();
        if (all.size() == 0) {
            System.out.println("No feedback");
            return;
        }
        int sum = 0;
        for (Feedback f : all) {
            sum += f.getRating();
            System.out.println(f);
        }
        System.out.println("Average rating = " + (sum / (double) all.size()));
    }

    public synchronized WorkOrder createWorkOrder(String complaint, String officer, String task) {
        WorkOrder order = new WorkOrder(IDGenerator.nextWork(), complaint, officer, task);
        orders.add(order);
        return order;
    }

    public void listWorkOrders(String officerId) {
        orders.stream()
                .filter(w -> w.getOfficerId().equals(officerId))
                .forEach(System.out::println);
    }

    public synchronized void addSavedOrder(WorkOrder order) {
        orders.add(order);
    }

    // Called when a complaint is deleted.
    public synchronized void removeFor(String complaintId) throws Exception {
        orders.removeIf(w -> w.getComplaintId().equals(complaintId));
        feedbackRepo.delete(complaintId);
    }
}
