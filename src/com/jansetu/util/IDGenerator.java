package com.jansetu.util;
public class IDGenerator {

    private static int user = 100, complaint = 1000, work = 500, escalation = 800;
    public static synchronized String nextUser() {
        return "U"+(++user);
    }

    public static synchronized String nextComplaint() {
        return "C"+(++complaint);
    }

    public static synchronized String nextWork() {
        return "W"+(++work);
    }

    public static synchronized String nextEscalation() {
        return "E"+(++escalation);
    }
}
