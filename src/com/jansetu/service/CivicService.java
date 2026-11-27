package com.jansetu.service;

import com.jansetu.model.*;
import com.jansetu.repository.InMemoryFeedbackRepository;
import com.jansetu.util.*;
import java.util.*;

public class CivicService {

    private InMemoryFeedbackRepository feedbackRepo;
    private static ArrayList<WorkOrder> orders = new ArrayList<WorkOrder>();

    public CivicService(InMemoryFeedbackRepository repo) {
        feedbackRepo = repo;
    }

    public void addFeedback(String complaint, String citizen, int rating, String comment) throws Exception {
        InputValidator.rating(rating);
        feedbackRepo.save(new Feedback(complaint, citizen, rating, comment));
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

    public synchronized void createWorkOrder(String complaint, String officer, String task) {
        orders.add(new WorkOrder(IDGenerator.nextWork(), complaint, officer, task));
    }

    public void listWorkOrders() {
        for (WorkOrder w : orders) {
            System.out.println(w);
        }
    }
}
