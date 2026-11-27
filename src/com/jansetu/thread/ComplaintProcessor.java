package com.jansetu.thread;

import com.jansetu.model.Complaint;
import java.util.concurrent.BlockingQueue;

public class ComplaintProcessor implements Runnable {

    private BlockingQueue<Complaint> queue;
    public ComplaintProcessor(BlockingQueue<Complaint> q) {
        queue = q;
    }

    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Complaint c = queue.take();
                System.out.println("Processing priority complaint: "+c.getId());
                Thread.sleep(100);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
