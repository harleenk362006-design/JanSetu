package com.jansetu.main;

import com.jansetu.model.*;
import com.jansetu.enums.*;
import com.jansetu.service.*;
import com.jansetu.repository.*;
import com.jansetu.util.*;
import com.jansetu.exception.*;
import com.jansetu.thread.*;
import java.util.*;

public class Main {

    private static InMemoryUserRepository users = new InMemoryUserRepository();
    private static InMemoryComplaintRepository complaints = new InMemoryComplaintRepository();
    private static InMemoryDepartmentRepository departments = new InMemoryDepartmentRepository();
    private static InMemoryFeedbackRepository feedbacks = new InMemoryFeedbackRepository();
    private static DepartmentService ds = new DepartmentService(departments);
    private static UserService us = new UserService(users);
    private static ComplaintService cs = new ComplaintService(complaints, ds, us);
    private static CivicService civic = new CivicService(feedbacks);
    private static NotificationService ns = new NotificationService();
    private static EscalationService es = new EscalationService();
    public static void main(String[] args) throws Exception {
        ds.seed();
        seedAdmin();
        seedOfficer();
        DeadlineMonitorThread monitor = new DeadlineMonitorThread(complaints, es);
        monitor.start();
        System.out.println("\n == = JANSETU - SMART CIVIC ISSUE RESOLUTION SYSTEM == =");
        while (true) {
            System.out.println("\n1. Citizen Login\n2. Citizen Register\n3. Officer Login\n4. Admin Login\n5. Exit");
            int ch = ConsoleUtil.intInput("Choice: ");
            try {
                if (ch == 1) {
                    citizenLogin();
                }
                else if (ch == 2) {
                    register();
                }
                else if (ch == 3) {
                    officerLogin();
                }
                else if (ch == 4) {
                    adminLogin();
                }
                else if (ch == 5) {
                    monitor.interrupt();
                    ns.stopService();
                    System.out.println("Thank you for using JanSetu.");
                    break;
                } else System.out.println("Invalid choice");
            }
            catch (Exception e) {
                System.out.println("Error: "+e.getMessage());
            }
        }
    }

    private static void seedAdmin() throws Exception {
        if (users.findByEmail("admin@jansetu.com") == null) {
            users.save(new Admin("A001", "System Admin", "admin@jansetu.com", "9999999999", "admin123"));
        }
    }

    private static void seedOfficer() throws Exception {
        if (users.findByEmail("officer@jansetu.com") == null) {
            users.save(new Officer("O001", "Road Officer", "officer@jansetu.com", "8888888888", "officer123", "D01"));
        }
    }

    private static void register() throws Exception {
        String n = ConsoleUtil.text("Name: "), e = ConsoleUtil.text("Email: "), p = ConsoleUtil.text("Phone: "), pw = ConsoleUtil.text("Password: ");
        InputValidator.required(n, "Name");
        InputValidator.email(e);
        InputValidator.phone(p);
        Citizen c = new Citizen(IDGenerator.nextUser(), n, e, p, pw.trim());
        us.register(c);
        System.out.println("Registered. Your ID: "+c.getId());
    }

    private static void citizenLogin() {
        String e = ConsoleUtil.text("Email: "), p = ConsoleUtil.text("Password: ");
        User u = us.login(e, p);
        if (!(u instanceof Citizen)) {
            System.out.println("Invalid login");
            return;
        }
        citizenMenu((Citizen)u);
    }

    private static void citizenMenu(Citizen c) {
        while (true) {
            System.out.println("\n--- CITIZEN MENU ---\n1. Raise Complaint\n2. My Complaints\n3. Track Complaint\n4. Feedback\n5. Logout");
            int ch = ConsoleUtil.intInput("Choice: ");
            try {
                if (ch == 1) {
                    raise(c);
                }
                else if (ch == 2) {
                    List<Complaint> list = cs.citizen(c.getId());
                    for (Complaint x : list) {
                        System.out.println(x);
                    }
                } else if (ch == 3) {
                    Complaint x = cs.get(ConsoleUtil.text("Complaint ID: "));
                    System.out.println(x);
                    for (ComplaintHistory h : x.getHistory()) {
                        System.out.println(h);
                    }
                } else if (ch == 4) {
                    String id = ConsoleUtil.text("Complaint ID: ");
                    civic.addFeedback(id, c.getId(), ConsoleUtil.intInput("Rating 1-5: "), ConsoleUtil.text("Comment: "));
                    System.out.println("Feedback saved");
                } else if (ch == 5)break;
            }
            catch (Exception e) {
                System.out.println("Error: "+e.getMessage());
            }
        }
    }

    private static void raise(Citizen c) throws Exception {
        System.out.println("1. ROAD  2. WATER  3. DRAINAGE  4. WASTE  5. STREET_LIGHT");
        int x = ConsoleUtil.intInput("Category: ");
        if (x<1 || x>5) {
            throw new InvalidInputException("Invalid category");
        }
        ComplaintCategory cat = ComplaintCategory.values()[x-1];
        String title = ConsoleUtil.text("Title: "), desc = ConsoleUtil.text("Description: ");
        Address a = new Address(ConsoleUtil.text("House/Flat: "), ConsoleUtil.text("Area: "), ConsoleUtil.text("City: "), ConsoleUtil.text("State: "), ConsoleUtil.text("Pincode: "));
        Complaint cp = cs.create(c.getId(), title, desc, cat, a);
        System.out.println("Complaint created: "+cp);
        if (cs.autoAssign(cp)) {
            System.out.println("Officer auto-assigned: "+cp.getOfficerId());
            ns.send(c.getId(), "Complaint "+cp.getId()+" assigned.");
        } else System.out.println("No officer available; admin can assign later.");
    }

    private static void officerLogin() {
        String e = ConsoleUtil.text("Email: "), p = ConsoleUtil.text("Password: ");
        User u = us.login(e, p);
        if (!(u instanceof Officer)) {
            System.out.println("Invalid login");
            return;
        }
        officerMenu((Officer)u);
    }

    private static void officerMenu(Officer o) {
        while (true) {
            System.out.println("\n--- OFFICER MENU ---\n1. Assigned complaints\n2. Start work\n3. Resolve complaint\n4. Work orders\n5. Logout");
            int ch = ConsoleUtil.intInput("Choice: ");
            try {
                if (ch == 1) {
                    for (Complaint item : cs.all()) {
                        if (o.getId().equals(item.getOfficerId()))System.out.println(item);
                    }
                } else if (ch == 2) {
                    Complaint item = cs.get(ConsoleUtil.text("Complaint ID: "));
                    cs.update(item, ComplaintStatus.IN_PROGRESS, o.getId());
                    civic.createWorkOrder(item.getId(), o.getId(), "Resolve civic issue");
                    System.out.println("Work started");
                } else if (ch == 3) {
                    Complaint item = cs.get(ConsoleUtil.text("Complaint ID: "));
                    cs.update(item, ComplaintStatus.RESOLVED, o.getId());
                    o.setAvailable(true);
                    ns.send(item.getCitizenId(), "Complaint "+item.getId()+" resolved.");
                    System.out.println("Resolved");
                } else if (ch == 4)civic.listWorkOrders();
                else if (ch == 5) {
                    break;
                }
            }
            catch (Exception e) {
                System.out.println("Error: "+e.getMessage());
            }
        }
    }

    private static void adminLogin() {
        String e = ConsoleUtil.text("Email: "), p = ConsoleUtil.text("Password: ");
        User u = us.login(e, p);
        if (!(u instanceof Admin)) {
            System.out.println("Invalid login");
            return;
        }
        adminMenu();
    }

    private static void adminMenu() {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---\n1. All complaints\n2. Departments\n3. Escalations\n4. Report\n5. Feedback report\n6. Register officer\n7. Logout");
            int ch = ConsoleUtil.intInput("Choice: ");
            try {
                if (ch == 1) {
                    for (Complaint c : cs.all()) {
                        System.out.println(c);
                    }
                } else if (ch == 2)ds.list();
                else if (ch == 3) {
                    es.list();
                }
                else if (ch == 4) {
                    cs.report();
                }
                else if (ch == 5) {
                    civic.feedbackReport();
                }
                else if (ch == 6) {
                    String n = ConsoleUtil.text("Name: "), e = ConsoleUtil.text("Email: "), p = ConsoleUtil.text("Phone: "), pw = ConsoleUtil.text("Password: "), d = ConsoleUtil.text("Department ID: ");
                    us.registerOfficer(new Officer(IDGenerator.nextUser(), n, e, p, pw, d));
                    System.out.println("Officer registered");
                } else if (ch == 7)break;
            }
            catch (Exception e) {
                System.out.println("Error: "+e.getMessage());
            }
        }
    }
}
