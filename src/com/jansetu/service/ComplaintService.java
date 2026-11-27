package com.jansetu.service;

import com.jansetu.model.*;
import com.jansetu.enums.*;
import com.jansetu.repository.InMemoryComplaintRepository;
import com.jansetu.util.*;
import com.jansetu.exception.*;
import java.util.*;
import java.time.*;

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
        InputValidator.required(title, "Title");
        InputValidator.required(desc, "Description");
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
        if (c.getOfficerId() != null && !c.getOfficerId().equals(officer)) {
            throw new UnauthorizedException("Officer not assigned to complaint");
        }
        if (s == ComplaintStatus.IN_PROGRESS && c.getStatus() != ComplaintStatus.ASSIGNED) {
            throw new InvalidStatusTransitionException("Complaint must be assigned first");
        }
        c.setStatus(s, s.name()+" by officer "+officer);
        if (s == ComplaintStatus.RESOLVED) {
            c.setDeadline(LocalDateTime.now());
        }
    }

    public List<Complaint> all() {
        return repo.findAll();
    }

    public List<Complaint> citizen(String id) {
        ArrayList<Complaint> out = new ArrayList<Complaint>();
        for (Complaint c : repo.findAll()) {
            if (c.getCitizenId().equals(id))out.add(c);
        }
        return out;
    }

    public synchronized boolean autoAssign(Complaint c) throws Exception {
        Officer o = us.findAvailable(c.getDepartmentId());
        if (o == null) {
            return false;
        }
        c.setOfficerId(o.getId());
        c.setStatus(ComplaintStatus.ASSIGNED, "Assigned to " + o.getId());
        o.setAvailable(false);
        return true;
    }

    public void report() {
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

        int[][] matrix = new int[4][5];
        for (Complaint c : repo.findAll()) {
            int row = c.getCategory().ordinal();
            matrix[row][0]++;
        }
        System.out.println("Department-category matrix:");
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 5; j++) {
                System.out.print(matrix[i][j] + " ");
            }
            System.out.println();
        }
    }
}
