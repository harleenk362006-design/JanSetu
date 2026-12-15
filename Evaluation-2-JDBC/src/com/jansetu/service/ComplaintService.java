package com.jansetu.service;

import com.jansetu.model.*;
import com.jansetu.enums.*;
import com.jansetu.repository.InMemoryComplaintRepository;
import com.jansetu.util.*;
import com.jansetu.exception.*;
import java.util.*;
import java.time.*;
import java.util.stream.Collectors;

public class ComplaintService {

    private InMemoryComplaintRepository repo;
    private DepartmentService ds;
    private UserService us;

    public ComplaintService(InMemoryComplaintRepository r, DepartmentService d, UserService u) {
        repo = r;
        ds = d;
        us = u;
    }

    public synchronized Complaint create(String citizen, String title, String desc, ComplaintCategory cat, Address a) throws Exception {
        InputValidator.maxLength(title, 150, "Title");
        InputValidator.maxLength(desc, 500, "Description");
        Complaint c = new Complaint(IDGenerator.nextComplaint(), citizen, title, desc, cat, a);
        c.setDepartmentId(ds.departmentFor(cat));
        setPriority(c);
        repo.save(c);
        return c;
    }

    private void setPriority(Complaint c) {
        String text = (c.getTitle()+" "+c.getDescription()).toLowerCase();
        if (text.contains("danger") || text.contains("accident") || text.contains("fire")) {
            c.setPriority(Priority.CRITICAL);
        }
        else if (text.contains("urgent") || text.contains("major")) {
            c.setPriority(Priority.HIGH);
        }
        else c.setPriority(Priority.MEDIUM);
    }

    public Complaint get(String id) throws ComplaintNotFoundException {
        Complaint c = repo.findById(id);
        if (c == null) {
            throw new ComplaintNotFoundException("Complaint "+id+" not found");
        }
        return c;
    }

    public void update(Complaint c, ComplaintStatus s, String officer) throws Exception {
        if (!officer.equals(c.getOfficerId())) {
            throw new UnauthorizedException("Officer not assigned to complaint");
        }
        // Critical section: checking and changing the status must happen together.
        synchronized (c) {
            ComplaintStatus now = c.getStatus();
            boolean start = s == ComplaintStatus.IN_PROGRESS
                    && (now == ComplaintStatus.ASSIGNED || now == ComplaintStatus.ESCALATED);
            boolean resolve = s == ComplaintStatus.RESOLVED
                    && (now == ComplaintStatus.IN_PROGRESS || now == ComplaintStatus.ESCALATED);
            if (!start && !resolve) {
                throw new InvalidStatusTransitionException("Cannot change " + now + " to " + s);
            }
            c.setStatus(s, s.name() + " by officer " + officer);
        }
    }

    // A citizen can see only his or her own complaint.
    public Complaint getOwn(String id, String citizenId) throws Exception {
        Complaint c = get(id);
        if (!c.getCitizenId().equals(citizenId)) {
            throw new UnauthorizedException("This complaint does not belong to you");
        }
        return c;
    }

    public List<Complaint> all() {
        return repo.findAll();
    }

    public List<Complaint> citizen(String id) {
        return repo.findAll().stream()
                .filter(c -> c.getCitizenId().equals(id))
                .sorted()
                .collect(Collectors.toList());
    }

    // Gives the complaint to the department officer who has the least open work.
    public synchronized boolean autoAssign(Complaint c) {
        Optional<Officer> best = us.officers(c.getDepartmentId()).stream()
                .min(Comparator.comparingLong((Officer o) -> openCount(o.getId())));
        if (!best.isPresent()) {
            return false;
        }
        c.setOfficerId(best.get().getId());
        c.setStatus(ComplaintStatus.ASSIGNED, "Assigned to " + best.get().getId());
        return true;
    }

    private long openCount(String officerId) {
        return repo.findAll().stream()
                .filter(c -> officerId.equals(c.getOfficerId()))
                .filter(c -> c.getStatus() != ComplaintStatus.RESOLVED)
                .count();
    }

    public void report() {
        System.out.println("Complaint titles (first 5, A-Z):");
        repo.findAll().stream()
                .map(Complaint::getTitle)      // method reference
                .distinct()
                .sorted()
                .limit(5)
                .forEach(System.out::println);

        HashMap<ComplaintStatus, Integer> counts = new HashMap<ComplaintStatus, Integer>();
        for (Complaint c : repo.findAll()) {
            Integer n = counts.get(c.getStatus());
            counts.put(c.getStatus(), n == null ? 1 : n + 1);
        }
        for (ComplaintStatus s : counts.keySet()) {
            System.out.println(s + " = " + counts.get(s));
        }

        TreeMap<ComplaintCategory, Integer> byCategory = new TreeMap<ComplaintCategory, Integer>();
        for (Complaint c : repo.findAll()) {
            Integer n = byCategory.get(c.getCategory());
            byCategory.put(c.getCategory(), n == null ? 1 : n + 1);
        }
        PriorityQueue<Complaint> queue = new PriorityQueue<Complaint>(repo.findAll());
        System.out.println("Top priority complaints:");
        int count = 0;
        while (!queue.isEmpty() && count < 5) {
            System.out.println(queue.poll());
            count++;
        }

        // 2D array: rows = category, columns = status.
        int[][] matrix = new int[ComplaintCategory.values().length][ComplaintStatus.values().length];
        for (Complaint c : repo.findAll()) {
            matrix[c.getCategory().ordinal()][c.getStatus().ordinal()]++;
        }
        System.out.println("Category-status matrix " + Arrays.toString(ComplaintStatus.values()));
        for (ComplaintCategory category : ComplaintCategory.values()) {
            System.out.println(category + " " + Arrays.toString(matrix[category.ordinal()]));
        }
    }
}
