package com.jansetu.thread;

import com.jansetu.repository.InMemoryComplaintRepository;
import com.jansetu.model.*;
import com.jansetu.service.*;
import java.time.*;

public class DeadlineMonitorThread extends Thread {

    private InMemoryComplaintRepository repo;
    private EscalationService es;
    private volatile boolean running = true;
    public DeadlineMonitorThread(InMemoryComplaintRepository r, EscalationService e) {
        repo = r;
        es = e;
        setName("DeadlineMonitor");
        setDaemon(true);
    }

    public void run() {
        while (running) {
            for (Complaint c : repo.findAll()) {
                if (c.getStatus() != com.jansetu.enums.ComplaintStatus.RESOLVED && LocalDateTime.now().isAfter(c.getDeadline())) {
                    es.escalate(c, "Deadline exceeded");
                }
            }
            try {
                Thread.sleep(1000);
            }
            catch (InterruptedException e) {
                running = false;
            }
        }
    }
}
