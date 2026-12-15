package com.jansetu.repository;

import com.jansetu.model.*;
import com.jansetu.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/* Users table: Create and Read. */
public class JdbcUserRepository {

    public void insert(User u) throws SQLException {
        String sql = "INSERT INTO users (id, role, name, email, phone, password_hash, department_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getId());
            ps.setString(2, u.getRole());
            ps.setString(3, u.getName());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getPhone());
            ps.setString(6, u.getPassword());
            ps.setString(7, u instanceof Officer ? ((Officer) u).getDepartmentId() : null);
            ps.executeUpdate();
        }
    }

    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM users ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(toUser(rs));
            }
        }
        return users;
    }

    // Maps one row to the correct subclass (polymorphism).
    private User toUser(ResultSet rs) throws SQLException {
        String id = rs.getString("id"), name = rs.getString("name"), email = rs.getString("email");
        String phone = rs.getString("phone"), password = rs.getString("password_hash");
        switch (rs.getString("role")) {
            case "ADMIN":
                return new Admin(id, name, email, phone, password);
            case "OFFICER":
                return new Officer(id, name, email, phone, password, rs.getString("department_id"));
            default:
                return new Citizen(id, name, email, phone, password);
        }
    }
}
