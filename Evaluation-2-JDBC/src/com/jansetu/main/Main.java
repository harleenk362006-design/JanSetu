package com.jansetu.main;

import com.jansetu.model.*;
import com.jansetu.enums.*;
import com.jansetu.service.*;
import com.jansetu.repository.*;
import com.jansetu.util.*;
import com.jansetu.exception.*;
import com.jansetu.thread.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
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
    private static JdbcUserRepository userDb = new JdbcUserRepository();
    private static JdbcComplaintRepository complaintDb = new JdbcComplaintRepository();
    private static JdbcRecordRepository recordDb = new JdbcRecordRepository();
    private static EscalationService es = new EscalationService(complaintDb);
    private static FileService files = new FileService("complaints.csv");
    public static void main(String[] args) throws Exception {
        ds.seed();
        try {
            DatabaseConnection.createTables();
            loadFromDatabase();
            seedAdmin();
            seedOfficer();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            System.out.println("Start MySQL, set JANSETU_DB_PASSWORD and add the Connector/J jar (see README).");
            return;
        }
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
                    monitor.join();
                    ns.join();
                    System.out.println("Thank you for using JanSetu.");
                    break;
                } else System.out.println("Invalid choice");
            }
            catch (Exception e) {
                System.out.println("Error: "+e.getMessage());
            }
        }
    }

    // Database rows are loaded into the collections once, at startup.
    private static void loadFromDatabase() throws Exception {
        for (User u : userDb.findAll()) {
            users.save(u);
            IDGenerator.sync(u.getId());
            if (u instanceof Officer) {
                ds.get(((Officer) u).getDepartmentId()).addOfficer(u.getId());
            }
        }
        for (Complaint c : complaintDb.findAll()) {
            complaints.save(c);
            IDGenerator.sync(c.getId());
        }
        for (Feedback f : recordDb.findFeedback()) {
            feedbacks.save(f);
        }
        for (WorkOrder w : recordDb.findWorkOrders()) {
            civic.addSavedOrder(w);
            IDGenerator.sync(w.getId());
        }
    }

    private static void seedAdmin() throws Exception {
        if (users.findByEmail("admin@jansetu.com") == null) {
            Admin admin = new Admin("A001", "System Admin", "admin@jansetu.com", "9999999999",
                    UserService.hash("admin123"));
            userDb.insert(admin);
            users.save(admin);
        }
    }

    private static void seedOfficer() throws Exception {
        if (users.findByEmail("officer@jansetu.com") == null) {
            Officer officer = new Officer("O001", "Road Officer", "officer@jansetu.com", "8888888888",
                    UserService.hash("officer123"), "D01");
            userDb.insert(officer);
            users.save(officer);
            ds.get("D01").addOfficer("O001");
        }
    }

    private static void register() throws Exception {
        String n = ConsoleUtil.text("Name: "), e = ConsoleUtil.text("Email: "), p = ConsoleUtil.text("Phone: "), pw = ConsoleUtil.text("Password: ");
        checkUser(n, e, p, pw);
        Citizen c = new Citizen(IDGenerator.nextUser(), n, e, p, UserService.hash(pw));
        us.register(c);
        userDb.insert(c);
        System.out.println("Registered. Your ID: "+c.getId());
    }

    private static void checkUser(String name, String email, String phone, String password)
            throws InvalidInputException {
        InputValidator.maxLength(name, 100, "Name");
        InputValidator.email(email);
        InputValidator.phone(phone);
        if (password.length() < 4) {
            throw new InvalidInputException("Password needs at least 4 characters");
        }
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
                    Complaint x = cs.getOwn(ConsoleUtil.text("Complaint ID: "), c.getId());
                    System.out.println(x);
                    for (ComplaintHistory h : x.getHistory()) {
                        System.out.println(h);
                    }
                } else if (ch == 4) {
                    Complaint x = cs.getOwn(ConsoleUtil.text("Complaint ID: "), c.getId());
                    if (x.getStatus() != ComplaintStatus.RESOLVED) {
                        throw new InvalidInputException("Feedback is allowed only after resolution");
                    }
                    recordDb.insertFeedback(civic.addFeedback(x.getId(), c.getId(),
                            ConsoleUtil.intInput("Rating 1-5: "), ConsoleUtil.text("Comment: ")));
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
        String house = ConsoleUtil.text("House/Flat: "), area = ConsoleUtil.text("Area: ");
        String city = ConsoleUtil.text("City: "), state = ConsoleUtil.text("State: ");
        String pin = ConsoleUtil.text("Pincode: ");
        InputValidator.maxLength(house, 100, "House/Flat");
        InputValidator.maxLength(area, 100, "Area");
        InputValidator.maxLength(city, 100, "City");
        InputValidator.maxLength(state, 100, "State");
        if (!pin.matches("\\d{6}")) {
            throw new InvalidInputException("Pincode must have 6 digits");
        }
        Complaint cp = cs.create(c.getId(), title, desc, cat, new Address(house, area, city, state, pin));
        boolean assigned = cs.autoAssign(cp);
        complaintDb.insert(cp);
        System.out.println("Complaint created: " + cp);
        if (assigned) {
            ns.send(c.getId(), "Complaint " + cp.getId() + " assigned.");
        } else {
            System.out.println("No officer in this department yet. It will be assigned when one is added.");
        }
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
                    complaintDb.update(item);
                    recordDb.insertWorkOrder(civic.createWorkOrder(item.getId(), o.getId(), "Resolve civic issue"));
                    System.out.println("Work started");
                } else if (ch == 3) {
                    Complaint item = cs.get(ConsoleUtil.text("Complaint ID: "));
                    cs.update(item, ComplaintStatus.RESOLVED, o.getId());
                    complaintDb.update(item);
                    ns.send(item.getCitizenId(), "Complaint "+item.getId()+" resolved.");
                    System.out.println("Resolved");
                } else if (ch == 4)civic.listWorkOrders(o.getId());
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
            System.out.println("\n--- ADMIN MENU ---\n1. All complaints (pages)\n2. Departments\n3. Escalations"
                    + "\n4. Report\n5. Feedback report\n6. Register officer\n7. Logout"
                    + "\n8. Search complaint in database\n9. Delete complaint\n10. Database department report"
                    + "\n11. Export complaints to CSV\n12. Import complaints from CSV\n13. Backup CSV file"
                    + "\n14. Count words in CSV\n15. Demo: make a complaint overdue");
            int ch = ConsoleUtil.intInput("Choice: ");
            try {
                if (ch == 1) showPages();
                else if (ch == 2) ds.list();
                else if (ch == 3) es.list(cs.all());
                else if (ch == 4) cs.report();
                else if (ch == 5) civic.feedbackReport();
                else if (ch == 6) registerOfficer();
                else if (ch == 7) break;
                else if (ch == 8) searchDatabase();
                else if (ch == 9) deleteComplaint();
                else if (ch == 10) complaintDb.printDepartmentReport();
                else if (ch == 11) {
                    files.exportCsv(cs.all());
                    System.out.println("Exported to complaints.csv");
                } else if (ch == 12) importComplaints();
                else if (ch == 13) {
                    files.backup();
                    System.out.println("Backup saved as complaints.csv.bak");
                } else if (ch == 14) System.out.println("Words: " + files.countWords());
                else if (ch == 15) makeOverdue();
                else System.out.println("Invalid choice");
            }
            catch (SQLException | IOException e) {   // multi-catch
                System.out.println("Database/file error: " + e.getMessage());
            }
            catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void showPages() {
        List<Complaint> sorted = cs.all();
        Collections.sort(sorted);
        for (int number = 0; ; number++) {
            Page<Complaint> page = Page.of(sorted, number, 5);
            if (page.isEmpty()) {
                System.out.println("No more complaints.");
                return;
            }
            System.out.println("--- Page " + (number + 1) + " ---");
            page.getItems().forEach(System.out::println);
            if (!ConsoleUtil.text("N = next page, any other key = back: ").equalsIgnoreCase("N")) {
                return;
            }
        }
    }

    private static void registerOfficer() throws Exception {
        String n = ConsoleUtil.text("Name: "), e = ConsoleUtil.text("Email: ");
        String p = ConsoleUtil.text("Phone: "), pw = ConsoleUtil.text("Password: ");
        ds.list();
        String d = ConsoleUtil.text("Department ID: ").toUpperCase();
        checkUser(n, e, p, pw);
        Department department = ds.get(d);   // throws an exception for a wrong ID
        Officer officer = new Officer(IDGenerator.nextUser(), n, e, p, UserService.hash(pw), d);
        us.registerOfficer(officer);
        userDb.insert(officer);
        department.addOfficer(officer.getId());
        System.out.println("Officer registered: " + officer.getId());
        // Give waiting complaints of this department to an officer.
        for (Complaint c : cs.all()) {
            if (c.getOfficerId() == null && d.equals(c.getDepartmentId()) && cs.autoAssign(c)) {
                complaintDb.update(c);
            }
        }
    }

    private static void searchDatabase() throws SQLException {
        Complaint c = complaintDb.findById(ConsoleUtil.text("Complaint ID: ").toUpperCase());
        if (c == null) {
            System.out.println("Not found in database");
            return;
        }
        System.out.println(c + "\nAddress: " + c.getAddress());
        c.getHistory().forEach(System.out::println);
    }

    private static void deleteComplaint() throws Exception {
        String id = cs.get(ConsoleUtil.text("Complaint ID: ").toUpperCase()).getId();
        complaintDb.delete(id);
        complaints.delete(id);
        civic.removeFor(id);
        System.out.println("Deleted " + id);
    }

    private static void importComplaints() throws Exception {
        int added = 0;
        for (Complaint c : files.importCsv()) {
            if (complaints.findById(c.getId()) != null) {
                continue;   // existing data is never overwritten
            }
            c.setDepartmentId(ds.departmentFor(c.getCategory()));
            cs.autoAssign(c);
            try {
                complaintDb.insert(c);
                complaints.save(c);
                IDGenerator.sync(c.getId());
                added++;
            } catch (SQLException e) {
                System.out.println("Could not import " + c.getId() + ": " + e.getMessage());
            }
        }
        System.out.println("Imported " + added + " complaint(s)");
    }

    private static void makeOverdue() throws Exception {
        Complaint c = cs.get(ConsoleUtil.text("Complaint ID: ").toUpperCase());
        c.setDeadline(LocalDateTime.now().minusMinutes(1));
        complaintDb.update(c);
        System.out.println("Deadline is now in the past. The monitor checks every second.");
    }
}
