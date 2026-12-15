package com.jansetu.repository;

import com.jansetu.model.*;
import com.jansetu.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/* Feedback and work order tables. */
public class JdbcRecordRepository {

    public void insertFeedback(Feedback f) throws SQLException {
        String sql = "INSERT INTO feedback (complaint_id, citizen_id, rating, remarks) VALUES (?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, f.getComplaintId());
            ps.setString(2, f.getCitizenId());
            ps.setInt(3, f.getRating());
            ps.setString(4, f.getComment());
            ps.executeUpdate();
        }
    }

    public List<Feedback> findFeedback() throws SQLException {
        List<Feedback> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM feedback");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Feedback(rs.getString("complaint_id"), rs.getString("citizen_id"),
                        rs.getInt("rating"), rs.getString("remarks")));
            }
        }
        return list;
    }

    public void insertWorkOrder(WorkOrder w) throws SQLException {
        String sql = "INSERT INTO work_orders (id, complaint_id, officer_id, task, created_at) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, w.getId());
            ps.setString(2, w.getComplaintId());
            ps.setString(3, w.getOfficerId());
            ps.setString(4, w.getTask());
            ps.setTimestamp(5, Timestamp.valueOf(w.getCreatedAt()));
            ps.executeUpdate();
        }
    }

    public List<WorkOrder> findWorkOrders() throws SQLException {
        List<WorkOrder> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM work_orders ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new WorkOrder(rs.getString("id"), rs.getString("complaint_id"),
                        rs.getString("officer_id"), rs.getString("task"),
                        rs.getTimestamp("created_at").toLocalDateTime()));
            }
        }
        return list;
    }
}
