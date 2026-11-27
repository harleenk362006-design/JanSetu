package com.jansetu.service;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class NotificationService extends Thread {

    private BlockingQueue<String> queue = new LinkedBlockingQueue<String>();
    private volatile boolean running = true;

    public NotificationService() {
        setName("NotificationWorker");
        setDaemon(true);
        start();
    }

    public void send(String user, String msg) {
        queue.offer("[To " + user + "] " + msg);
    }

    public void run() {
        while (running) {
            try {
                String n = queue.take();
                System.out.println("[NOTIFICATION] " + n);
            }
            catch (InterruptedException e) {
                if (!running) {
                    break;
                }
            }
        }
    }

    public void stopService() {
        running = false;
        interrupt();
    }
}
