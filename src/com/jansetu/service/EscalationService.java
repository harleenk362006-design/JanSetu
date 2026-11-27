package com.jansetu.service;

import com.jansetu.model.*;
import com.jansetu.util.*;
import java.util.*;

public class EscalationService {

    private LinkedHashSet<String> complaintIds = new LinkedHashSet<String>();
    private ArrayList<Escalation> data = new ArrayList<Escalation>();
    public synchronized void escalate(Complaint c, String reason) {
        if (complaintIds.add(c.getId())) {
            c.setStatus(com.jansetu.enums.ComplaintStatus.ESCALATED, reason);
            data.add(new Escalation(c.getId(), reason));
        }
    }

    public void list() {
        for (Escalation e : data) {
            System.out.println(e);
        }
    }
}
