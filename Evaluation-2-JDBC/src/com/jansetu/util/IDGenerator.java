package com.jansetu.util;
public class IDGenerator {

    private static int user = 100, complaint = 1000, work = 500;
    public static synchronized String nextUser() {
        return "U"+(++user);
    }

    public static synchronized String nextComplaint() {
        return "C"+(++complaint);
    }

    public static synchronized String nextWork() {
        return "W"+(++work);
    }

    // After loading saved data, continue from the biggest ID so that no ID repeats.
    public static synchronized void sync(String id) {
        if (!id.matches("[UCW]\\d+")) {
            return;
        }
        int number = Integer.parseInt(id.substring(1));
        if (id.startsWith("U")) user = Math.max(user, number);
        if (id.startsWith("C")) complaint = Math.max(complaint, number);
        if (id.startsWith("W")) work = Math.max(work, number);
    }
}
