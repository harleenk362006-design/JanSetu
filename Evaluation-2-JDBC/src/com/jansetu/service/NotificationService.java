package com.jansetu.service;

import java.util.LinkedList;
import java.util.Queue;

/* Producer-consumer: menu thread adds messages, this thread prints them. */
public class NotificationService extends Thread {

    private Queue<String> queue = new LinkedList<String>();
    private boolean running = true;   // guarded by "this"

    public NotificationService() {
        setName("NotificationWorker");
        setDaemon(true);
        start();
    }

    public synchronized void send(String user, String msg) {
        queue.offer("[To " + user + "] " + msg);
        notifyAll();                  // wake up the waiting worker
    }

    public void run() {
        while (true) {
            String message;
            synchronized (this) {
                while (queue.isEmpty() && running) {   // guarded block
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        return;
                    }
                }
                if (queue.isEmpty()) {
                    return;           // stopped and nothing left to print
                }
                message = queue.poll();
            }
            System.out.println("[NOTIFICATION] " + message);
        }
    }

    public synchronized void stopService() {
        running = false;
        notifyAll();
    }
}
