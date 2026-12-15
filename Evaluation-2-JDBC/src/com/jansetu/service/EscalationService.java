package com.jansetu.service;

import com.jansetu.model.*;
import com.jansetu.enums.ComplaintStatus;
import com.jansetu.repository.JdbcComplaintRepository;
import java.sql.SQLException;
import java.util.List;

public class EscalationService {

    private JdbcComplaintRepository db;

    public EscalationService(JdbcComplaintRepository db) {
        this.db = db;
    }

    public void escalate(Complaint c, String reason) {
        synchronized (c) {
            if (c.getStatus() == ComplaintStatus.RESOLVED || c.wasEscalated()) {
                return;
            }
            c.setStatus(ComplaintStatus.ESCALATED, reason);
        }
        // Database work is done outside the lock, so other threads are not kept waiting.
        try {
            db.update(c);
        } catch (SQLException e) {
            System.out.println("[DB] Escalation not saved: " + e.getMessage());
        }
    }

    public void list(List<Complaint> complaints) {
        complaints.stream().filter(Complaint::wasEscalated).forEach(System.out::println);
    }
}
