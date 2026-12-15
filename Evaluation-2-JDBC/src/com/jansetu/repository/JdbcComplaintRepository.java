package com.jansetu.repository;

import com.jansetu.model.*;
import com.jansetu.enums.*;
import com.jansetu.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/* Complete CRUD for complaints: insert, find, update, delete. */
public class JdbcComplaintRepository {

    /* CREATE: complaint and history are one transaction. */
    public void insert(Complaint c) throws SQLException {
        String sql = "INSERT INTO complaints (id, citizen_id, officer_id, department_id, title, description, "
                + "category, status, priority, house, area, city, state_name, pincode, created_at, deadline) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                Address a = c.getAddress();
                ps.setString(1, c.getId());
                ps.setString(2, c.getCitizenId());
                ps.setString(3, c.getOfficerId());
                ps.setString(4, c.getDepartmentId());
                ps.setString(5, c.getTitle());
                ps.setString(6, c.getDescription());
                ps.setString(7, c.getCategory().name());
                ps.setString(8, c.getStatus().name());
                ps.setString(9, c.getPriority().name());
                ps.setString(10, a.getHouse());
                ps.setString(11, a.getArea());
                ps.setString(12, a.getCity());
                ps.setString(13, a.getState());
                ps.setString(14, a.getPincode());
                ps.setTimestamp(15, Timestamp.valueOf(c.getCreatedAt()));
                ps.setTimestamp(16, Timestamp.valueOf(c.getDeadline()));
                ps.executeUpdate();
                saveHistory(con, c);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /* UPDATE: the changeable columns and the history, in one transaction. */
    public synchronized void update(Complaint c) throws SQLException {
        String sql = "UPDATE complaints SET officer_id = ?, status = ?, priority = ?, deadline = ? WHERE id = ?";
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, c.getOfficerId());
                ps.setString(2, c.getStatus().name());
                ps.setString(3, c.getPriority().name());
                ps.setTimestamp(4, Timestamp.valueOf(c.getDeadline()));
                ps.setString(5, c.getId());
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Complaint " + c.getId() + " is not in the database");
                }
                saveHistory(con, c);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /* DELETE: history, feedback and work orders are removed by ON DELETE CASCADE. */
    public boolean delete(String id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM complaints WHERE id = ?")) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /* READ one row. Returns null if the ID is not found. */
    public Complaint findById(String id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM complaints WHERE id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? toComplaint(con, rs) : null;
            }
        }
    }

    /* READ all rows. */
    public List<Complaint> findAll() throws SQLException {
        List<Complaint> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM complaints ORDER BY created_at");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(toComplaint(con, rs));
            }
        }
        return list;
    }

    /* SQL aggregate query: GROUP BY and COUNT. */
    public void printDepartmentReport() throws SQLException {
        String sql = "SELECT department_id, COUNT(*) AS total FROM complaints "
                + "GROUP BY department_id ORDER BY total DESC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.println(rs.getString("department_id") + " : " + rs.getInt("total") + " complaint(s)");
            }
        }
    }

    // Java object mapping: one ResultSet row becomes one Complaint object.
    private Complaint toComplaint(Connection con, ResultSet rs) throws SQLException {
        Address address = new Address(rs.getString("house"), rs.getString("area"), rs.getString("city"),
                rs.getString("state_name"), rs.getString("pincode"));
        Complaint c = new Complaint(rs.getString("id"), rs.getString("citizen_id"), rs.getString("title"),
                rs.getString("description"), ComplaintCategory.valueOf(rs.getString("category")), address);
        c.setDepartmentId(rs.getString("department_id"));
        c.setOfficerId(rs.getString("officer_id"));
        c.setPriority(Priority.valueOf(rs.getString("priority")));
        c.restore(ComplaintStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("deadline").toLocalDateTime(),
                findHistory(con, c.getId()));
        return c;
    }

    private List<ComplaintHistory> findHistory(Connection con, String id) throws SQLException {
        List<ComplaintHistory> history = new ArrayList<>();
        String sql = "SELECT * FROM complaint_history WHERE complaint_id = ? ORDER BY seq";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    history.add(new ComplaintHistory(rs.getTimestamp("changed_at").toLocalDateTime(),
                            rs.getString("status"), rs.getString("note")));
                }
            }
        }
        return history;
    }

    private void saveHistory(Connection con, Complaint c) throws SQLException {
        try (PreparedStatement delete = con.prepareStatement(
                "DELETE FROM complaint_history WHERE complaint_id = ?")) {
            delete.setString(1, c.getId());
            delete.executeUpdate();
        }
        String sql = "INSERT INTO complaint_history (complaint_id, seq, changed_at, status, note) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            int seq = 0;
            for (ComplaintHistory h : c.getHistory()) {
                ps.setString(1, c.getId());
                ps.setInt(2, seq++);
                ps.setTimestamp(3, Timestamp.valueOf(h.getTime()));
                ps.setString(4, h.getStatus());
                ps.setString(5, h.getNote());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
