import com.jansetu.enums.*;
import com.jansetu.model.*;
import com.jansetu.repository.*;
import com.jansetu.service.UserService;
import com.jansetu.util.*;
import java.sql.*;
import java.util.Arrays;

/* Simple tests without any library. The last part needs MySQL. */
public class TestRunner {

    private static int passed = 0, failed = 0;

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (ok) passed++;
        else failed++;
    }

    public static void main(String[] args) throws Exception {
        boolean rejected = false;
        try {
            InputValidator.email("abc@");
        } catch (Exception e) {
            rejected = true;
        }
        check("invalid email rejected", rejected);
        check("password hash is not plain text", !UserService.hash("secret").equals("secret"));
        check("generic page 2 of 5 items", Page.of(Arrays.asList(1, 2, 3, 4, 5), 1, 2)
                .getItems().equals(Arrays.asList(3, 4)));

        try {
            testJdbc();
        } catch (SQLException e) {
            System.out.println("SKIP  JDBC tests: " + e.getMessage());
        }
        System.out.println("\nPassed: " + passed + ", Failed: " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void testJdbc() throws SQLException {
        DatabaseConnection.createTables();
        JdbcUserRepository users = new JdbcUserRepository();
        JdbcComplaintRepository complaints = new JdbcComplaintRepository();
        cleanUp();
        try {
            users.insert(new Citizen("TEST-U", "Test", "test@test.invalid", "9999999999", "x"));
            Complaint c = new Complaint("TEST-C", "TEST-U", "Title's test", "Desc",
                    ComplaintCategory.ROAD, new Address("1", "A", "C", "S", "123456"));
            complaints.insert(c);
            Complaint saved = complaints.findById("TEST-C");
            check("CREATE and READ (quote in text is safe)", saved.getTitle().equals("Title's test"));

            saved.setStatus(ComplaintStatus.RESOLVED, "test");
            complaints.update(saved);
            Complaint updated = complaints.findById("TEST-C");
            check("UPDATE status and history", updated.getStatus() == ComplaintStatus.RESOLVED
                    && updated.getHistory().size() == 2);

            boolean duplicate = false;
            try {
                complaints.insert(c);
            } catch (SQLException e) {
                duplicate = true;
            }
            check("duplicate primary key rejected", duplicate);
            check("DELETE", complaints.delete("TEST-C") && complaints.findById("TEST-C") == null);
        } finally {
            cleanUp();
        }
    }

    private static void cleanUp() throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement()) {
            st.executeUpdate("DELETE FROM complaints WHERE id = 'TEST-C'");
            st.executeUpdate("DELETE FROM users WHERE id = 'TEST-U'");
        }
    }
}
